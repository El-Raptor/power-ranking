package br.com.powerranking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.powerranking.collection.CollectionService;
import br.com.powerranking.competition.CompetitionType;
import br.com.powerranking.match.MatchStatus;
import br.com.powerranking.player.Position;
import br.com.powerranking.provider.DataSource;
import br.com.powerranking.provider.FootballDataProvider;
import br.com.powerranking.provider.ProviderException;
import br.com.powerranking.provider.ProviderQuotaExceededException;
import br.com.powerranking.provider.SeasonKey;
import br.com.powerranking.provider.model.CompetitionData;
import br.com.powerranking.provider.model.MatchData;
import br.com.powerranking.provider.model.PlayerData;
import br.com.powerranking.provider.model.PlayerMatchData;
import br.com.powerranking.provider.model.PlayerSeasonData;
import br.com.powerranking.provider.model.SeasonData;
import br.com.powerranking.provider.model.TeamData;
import br.com.powerranking.statistics.StatLine;
import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.LongStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Ranking geral de ponta a ponta, com uma fonte simulada: Brasil (força 1,0) e Venezuela (0,7) têm
 * elencos idênticos, a Libertadores reúne um time de cada e um convidado, e as demais
 * competições falham na coleta.
 */
@SpringBootTest(properties = {
    "providers.api-football.api-key=",
    "providers.demo.enabled=false",
    "collection.run-on-startup=false"
})
@AutoConfigureMockMvc
@Testcontainers
class CombinedRankingTest {

    private static final long BRAZIL = 71;
    private static final long VENEZUELA = 299;
    private static final long LIBERTADORES = 13;

    private static final long GUEST_TEAM = 90;
    private static final Map<Long, List<Long>> TEAMS = Map.of(
            BRAZIL, List.of(1L, 2L), VENEZUELA, List.of(3L, 4L), LIBERTADORES, List.of(1L, 3L, GUEST_TEAM));

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    @TestConfiguration
    static class Source {

        @Bean
        FootballDataProvider simulatedProvider() {
            return new SimulatedProvider();
        }
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private CollectionService collection;

    @Autowired
    private JdbcTemplate jdbc;

    private int combinedCompetition;
    private int combinedSeason;

    @BeforeEach
    void collect() throws Exception {
        collection.collectAll();
        List<Integer> combined = read("/api/competitions", "$[?(@.type == 'COMBINED')].id");
        assertThat(combined).hasSize(1);
        combinedCompetition = combined.getFirst();
        List<Integer> seasons = read(seasonsUrl(), "$[?(@.year == 2024)].id");
        combinedSeason = seasons.getFirst();
    }

    @Test
    void addsTheMinutesOfEveryCompetition() throws Exception {
        // 1000 minutos na liga e 300 na Libertadores para quem joga no time 1; só a liga para o time 2.
        assertThat(minutesOf("Jogador 101")).containsExactly(1300);
        assertThat(minutesOf("Jogador 201")).containsExactly(1000);
    }

    @Test
    void keepsEachYearApart() throws Exception {
        List<Integer> years = read(seasonsUrl(), "$[*].year");
        assertThat(years).containsExactly(2025, 2024);

        List<Integer> recent = read(seasonsUrl(), "$[?(@.year == 2025)].id");
        mvc.perform(get("/api/rankings").param("seasonId", "" + recent.getFirst()).param("name", "Jogador 101"))
                .andExpect(jsonPath("$.page.items[0].minutes").value(1300));
        assertThat(minutesOf("Jogador 101")).containsExactly(1300);
    }

    @Test
    void favoursTheStrongerCompetitionForTheSameNumbers() throws Exception {
        assertThat(ratingOf("Jogador 201")).isGreaterThan(ratingOf("Jogador 401"));
        assertThat(ratingOf("Jogador 401") / ratingOf("Jogador 201")).isBetween(0.69, 0.71);
    }

    @Test
    void ranksOnlyTeamsOfTheCountedLeagues() throws Exception {
        mvc.perform(get("/api/rankings/teams").param("seasonId", "" + combinedSeason))
                .andExpect(jsonPath("$.items[*].team.name",
                        containsInAnyOrder("Time 1", "Time 2", "Time 3", "Time 4")));
    }

    @Test
    void showsWhichCompetitionsCountAndWhichAreMissing() throws Exception {
        mvc.perform(get("/api/rankings/competitions").param("seasonId", "" + combinedSeason))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(18)))
                .andExpect(jsonPath("$[?(@.counted == true)].name", containsInAnyOrder(
                        "Brasil: Série A", "Venezuela: Liga FUTVE", "CONMEBOL: Libertadores")));
    }

    @Test
    void separatesTheNumbersOfThePlayerByCompetition() throws Exception {
        int player = read(rankingUrl("Jogador 101"), "$.page.items[0].player.id");

        mvc.perform(get("/api/players/{id}/statistics", player).param("seasonId", "" + combinedSeason))
                .andExpect(jsonPath("$[*].competition", contains("Competição 71", "Competição 13")));
        mvc.perform(get("/api/players/{id}/rating", player).param("seasonId", "" + combinedSeason))
                .andExpect(jsonPath("$.competitionFactor").value(1.0));
    }

    @Test
    void neverRanksACupOnItsOwn() {
        assertThat(count("rating_run r join season s on s.id = r.season_id join competition c "
                + "on c.id = s.competition_id where c.type = 'CUP'")).isZero();
    }

    @Test
    void doesNotAskForMatchesTheSourceDoesNotCover() {
        assertThat(count("collection_state where resource = 'MATCH_STATISTICS'")).isZero();
    }

    @Test
    void recalculatesOnlyWhenSomethingChanged() {
        int before = count("rating_run");

        collection.collectAll();

        assertThat(count("rating_run")).isEqualTo(before);
    }

    private String seasonsUrl() {
        return "/api/competitions/%d/seasons".formatted(combinedCompetition);
    }

    private List<Integer> minutesOf(String player) throws Exception {
        return read(rankingUrl(player), "$.page.items[*].minutes");
    }

    private double ratingOf(String player) throws Exception {
        return read(rankingUrl(player), "$.page.items[0].rating");
    }

    private String rankingUrl(String player) {
        return "/api/rankings?seasonId=%d&name=%s".formatted(combinedSeason, player);
    }

    private Integer count(String table) {
        return jdbc.queryForObject("select count(*) from " + table, Integer.class);
    }

    private <T> T read(String url, String path) throws Exception {
        var response = mvc.perform(get(url)).andExpect(status().isOk()).andReturn().getResponse();
        return JsonPath.read(response.getContentAsString(StandardCharsets.UTF_8), path);
    }

    /** Todo time tem cinco atacantes; o final do código do jogador define o quanto ele produz. */
    private static class SimulatedProvider implements FootballDataProvider {

        private static final int PLAYERS_PER_TEAM = 5;

        @Override
        public DataSource source() {
            return DataSource.API_FOOTBALL;
        }

        @Override
        public boolean covers(SeasonKey season) {
            return season.year() <= 2025;
        }

        @Override
        public CompetitionData fetchCompetition(SeasonKey season) {
            long id = season.competitionExternalId();
            if (!TEAMS.containsKey(id)) {
                throw new ProviderException("Competição fora da simulação");
            }
            int year = season.year();
            var dates = new SeasonData("" + year, LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31), false);
            var type = id == LIBERTADORES ? CompetitionType.CUP : CompetitionType.LEAGUE;
            return new CompetitionData("Competição " + id, type, null, null, dates);
        }

        @Override
        public List<TeamData> fetchTeams(SeasonKey season) {
            return TEAMS.get(season.competitionExternalId()).stream()
                    .map(id -> new TeamData(id, "Time " + id, null, null))
                    .toList();
        }

        @Override
        public List<MatchData> fetchMatches(SeasonKey season) {
            var teams = TEAMS.get(season.competitionExternalId());
            return List.of(new MatchData(
                    season.year() * 1000L + season.competitionExternalId(), "1", Instant.EPOCH, MatchStatus.FINISHED,
                    teams.get(0), teams.get(1), 1, 1));
        }

        @Override
        public List<PlayerSeasonData> fetchPlayers(SeasonKey season, long team) {
            int minutes = season.competitionExternalId() == LIBERTADORES ? 300 : 1000;
            return LongStream.rangeClosed(1, PLAYERS_PER_TEAM)
                    .mapToObj(number -> new PlayerSeasonData(
                            player(team * 100 + number), 10, stats(minutes, (int) number)))
                    .toList();
        }

        @Override
        public List<PlayerMatchData> fetchMatchStatistics(long match) {
            throw new ProviderQuotaExceededException("nenhuma partida deveria ser consultada");
        }

        private static PlayerData player(long id) {
            return new PlayerData(id, "Jogador " + id, Position.FORWARD, null, null, null, null);
        }

        private static StatLine stats(int minutes, int number) {
            int scale = minutes / 100;
            return new StatLine(minutes, number * scale, scale, number * scale, scale, scale, scale, scale, scale,
                    scale, scale, scale, scale, scale, scale, scale, 0, 0, null, null, 7.0);
        }
    }
}
