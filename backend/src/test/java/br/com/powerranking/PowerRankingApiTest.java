package br.com.powerranking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.powerranking.collection.CollectionService;
import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Percorre coleta (dados demo) → PostgreSQL → cálculo → REST. Nunca acessa a API externa. */
@SpringBootTest(properties = {"providers.api-football.api-key=", "collection.run-on-startup=false"})
@AutoConfigureMockMvc
@Testcontainers
class PowerRankingApiTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private MockMvc mvc;

    @Autowired
    private CollectionService collection;

    @Autowired
    private JdbcTemplate jdbc;

    private int seasonId;

    @BeforeEach
    void collectDemoSeason() throws Exception {
        collection.collectAll();
        int competitionId = read("/api/competitions", "$[0].id");
        seasonId = read("/api/competitions/%d/seasons".formatted(competitionId), "$[0].id");
    }

    @Test
    void expandsCompetitionIntoTeamsPlayersAndMatches() throws Exception {
        int teamId = read("/api/seasons/%d/teams".formatted(seasonId), "$[0].id");

        mvc.perform(get("/api/seasons/{id}/teams", seasonId)).andExpect(jsonPath("$", hasSize(12)));
        mvc.perform(get("/api/seasons/{id}/matches", seasonId)).andExpect(jsonPath("$.totalItems").value(132));
        List<Integer> squad = read("/api/teams/%d/players?seasonId=%d".formatted(teamId, seasonId), "$[*].id");
        assertThat(squad).hasSizeBetween(15, 19);
    }

    @Test
    void collectingAgainDoesNotDuplicateAnything() {
        var before = List.of(count("player_season_statistics"), count("player_match_statistics"), count("rating_run"));

        collection.collectAll();

        assertThat(List.of(count("player_season_statistics"), count("player_match_statistics"), count("rating_run")))
                .isEqualTo(before);
    }

    @Test
    void consolidatesTheSeasonFromItsMatches() throws Exception {
        assertThat(count("player_season_statistics where minutes <> (select sum(m.minutes) from "
                + "player_match_statistics m where m.player_id = player_season_statistics.player_id)")).isZero();
        mvc.perform(get("/api/rankings").param("seasonId", "" + seasonId))
                .andExpect(jsonPath("$.run.consolidatedData").value(true));
    }

    @Test
    void ranksPlayersFromBestToWorst() throws Exception {
        List<Double> ratings = read("/api/rankings?seasonId=%d&size=50".formatted(seasonId), "$.page.items[*].rating");

        assertThat(ratings).hasSize(50).isSortedAccordingTo(Comparator.reverseOrder());
        assertThat(ratings).allSatisfy(rating -> assertThat(rating).isBetween(0.0, 100.0));
    }

    @Test
    void filtersByPositionAndKeepsTheRealRankWhenSearchingByName() throws Exception {
        var url = "/api/rankings?seasonId=%d&position=FORWARD".formatted(seasonId);
        List<String> positions = read(url, "$.page.items[*].position");
        assertThat(positions).isNotEmpty().containsOnly("FORWARD");

        int id = read(url, "$.page.items[4].player.id");
        String name = read(url, "$.page.items[4].player.name");
        List<Integer> rank = read(url + "&name=" + name, "$.page.items[?(@.player.id == %d)].rank".formatted(id));
        assertThat(rank).containsExactly(5);
    }

    @Test
    void treatsLikeWildcardsAsText() throws Exception {
        mvc.perform(get("/api/rankings").param("seasonId", "" + seasonId).param("name", "%"))
                .andExpect(jsonPath("$.page.totalItems").value(0));
    }

    @Test
    void ranksTeams() throws Exception {
        List<Double> ratings = read("/api/rankings/teams?seasonId=" + seasonId, "$.items[*].rating");

        assertThat(ratings).hasSize(12).isSortedAccordingTo(Comparator.reverseOrder());
    }

    @Test
    void explainsThePlayerRating() throws Exception {
        int playerId = read("/api/rankings?seasonId=" + seasonId, "$.page.items[0].player.id");
        double rating = read("/api/players/%d/rating".formatted(playerId), "$.rating");
        List<Double> contributions =
                read("/api/players/%d/rating".formatted(playerId), "$.components[*].contribution");

        assertThat(contributions).hasSize(3);
        assertThat(contributions.stream().mapToDouble(Double::doubleValue).sum())
                .isCloseTo(rating, within(0.01));
        mvc.perform(get("/api/players/{id}/attributes", playerId)).andExpect(status().isOk());
        mvc.perform(get("/api/players/{id}/matches", playerId).param("seasonId", "" + seasonId))
                .andExpect(jsonPath("$[0].stats.minutes").isNumber());
    }

    @Test
    void newFormulaVersionsKeepPreviousRatings() throws Exception {
        int playerId = read("/api/rankings?seasonId=" + seasonId, "$.page.items[0].player.id");
        double original = read("/api/players/%d/rating".formatted(playerId), "$.rating");
        String parameters = jdbc.queryForObject(
                "select parameters_json::text from rating_formula where version = '0.3.0'", String.class);
        var newVersion = parameters.replace("\"scale\": 100", "\"scale\": 10");

        try {
            registerFormula("9.9.9", newVersion).andExpect(status().isCreated());
            registerFormula("9.9.9", newVersion).andExpect(status().isConflict());
            mvc.perform(post("/api/seasons/{id}/ratings", seasonId)).andExpect(status().isOk());

            mvc.perform(get("/api/players/{id}/rating", playerId))
                    .andExpect(jsonPath("$.run.formulaVersion").value("9.9.9"))
                    .andExpect(jsonPath("$.rating").value(closeTo(original / 10, 0.01)));
            mvc.perform(get("/api/players/{id}/rating/history", playerId)).andExpect(jsonPath("$", hasSize(3)));
            mvc.perform(get("/api/rankings").param("seasonId", "" + seasonId).param("formulaVersion", "0.3.0"))
                    .andExpect(jsonPath("$.page.items[0].rating").value(original));
        } finally {
            restoreOriginalFormula();
        }
    }

    @Test
    void rejectsInvalidRequests() throws Exception {
        mvc.perform(get("/api/players/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/rankings").param("seasonId", "999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/seasons/999999/teams")).andExpect(status().isNotFound());
        mvc.perform(get("/api/rankings").param("seasonId", "" + seasonId).param("size", "1000"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/rankings").param("seasonId", "" + seasonId).param("position", "ALA"))
                .andExpect(status().isBadRequest());
        registerFormula("1.0.0", "{\"scale\": 0}").andExpect(status().isBadRequest());
        registerFormula("versao", "{\"scale\": 0}").andExpect(status().isBadRequest());
    }

    @Test
    void reportsCollectionProgress() throws Exception {
        mvc.perform(get("/api/collections"))
                .andExpect(jsonPath("$.running").value(false))
                .andExpect(jsonPath("$.targets[?(@.source == 'DEMO')].resources[?(@.resource == 'PLAYERS')].collected").value(12))
                .andExpect(jsonPath("$.targets[?(@.source == 'DEMO')].teams").value(12))
                .andExpect(jsonPath("$.targets[0].availability").value("SOURCE_DISABLED"));
    }

    private ResultActions registerFormula(String version, String parameters)
            throws Exception {
        return mvc.perform(post("/api/formulas").contentType(MediaType.APPLICATION_JSON).content("""
                {"version": "%s", "name": "Teste", "provisional": false, "parameters": %s}
                """.formatted(version, parameters)));
    }

    private void restoreOriginalFormula() {
        var runs = "select r.id from rating_run r join rating_formula f on f.id = r.formula_id where f.version = '9.9.9'";
        jdbc.update("delete from player_rating_component where rating_id in "
                + "(select id from player_power_rating where run_id in (" + runs + "))");
        jdbc.update("delete from player_power_rating where run_id in (" + runs + ")");
        jdbc.update("delete from rating_run_season where run_id in (" + runs + ")");
        jdbc.update("delete from rating_run where id in (" + runs + ")");
        jdbc.update("delete from rating_formula where version = '9.9.9'");
        jdbc.update("update rating_formula set active = true where version = '0.3.0'");
    }

    private Integer count(String table) {
        return jdbc.queryForObject("select count(*) from " + table, Integer.class);
    }

    private <T> T read(String url, String path) throws Exception {
        var response = mvc.perform(get(url)).andExpect(status().isOk()).andReturn().getResponse();
        return JsonPath.read(response.getContentAsString(StandardCharsets.UTF_8), path);
    }
}
