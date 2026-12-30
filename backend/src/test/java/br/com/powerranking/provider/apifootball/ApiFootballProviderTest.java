package br.com.powerranking.provider.apifootball;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.powerranking.competition.CompetitionType;
import br.com.powerranking.match.MatchStatus;
import br.com.powerranking.player.Position;
import br.com.powerranking.provider.ProviderException;
import br.com.powerranking.provider.ProviderQuotaExceededException;
import br.com.powerranking.provider.SeasonKey;
import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

class ApiFootballProviderTest {

    private static final SeasonKey SEASON = new SeasonKey(71, 2024);

    private final List<URI> requests = new ArrayList<>();

    @Test
    void readsTheTypeAndTheCoverageOfACompetition() {
        var competition = providerAnswering(ok("""
                {"errors": [], "paging": {"current": 1, "total": 1}, "response": [{
                  "league": {"id": 541, "name": "CONMEBOL Recopa", "type": "Cup", "logo": null},
                  "country": {"name": "World"},
                  "seasons": [{"year": 2024, "start": "2024-02-21", "end": "2024-02-28",
                    "coverage": {"fixtures": {"events": true, "statistics_players": false}, "players": true}}]
                }]}
                """)).fetchCompetition(new SeasonKey(541, 2024));

        assertThat(competition.type()).isEqualTo(CompetitionType.CUP);
        assertThat(competition.season().matchStatisticsAvailable()).isFalse();
    }

    @Test
    void replacesImpossibleSeasonDatesWithTheWholeYear() {
        var competition = providerAnswering(ok("""
                {"errors": [], "paging": {"current": 1, "total": 1}, "response": [{
                  "league": {"id": 11, "name": "CONMEBOL Sudamericana", "type": "Cup", "logo": null},
                  "country": {"name": "World"},
                  "seasons": [{"year": 2026, "start": "2286-11-20", "end": "1970-01-01",
                    "coverage": {"fixtures": {"events": true, "statistics_players": true}, "players": true}}]
                }]}
                """)).fetchCompetition(new SeasonKey(11, 2026));

        assertThat(competition.season().startDate()).isEqualTo("2026-01-01");
        assertThat(competition.season().endDate()).isEqualTo("2026-12-31");
    }

    @Test
    void readsEveryPageOfATeam() {
        var provider = providerAnswering(ok(playersPage(1, 2, 10)), ok(playersPage(2, 2, 11)));

        var players = provider.fetchPlayers(SEASON, 118);

        assertThat(players).extracting(item -> item.player().externalId()).containsExactly(10L, 11L);
        assertThat(requests).extracting(URI::getQuery).allSatisfy(query -> assertThat(query).contains("team=118"));
    }

    @Test
    void neverAsksForPagesBeyondThePlanLimit() {
        var provider = providerAnswering(
                ok(playersPage(1, 5, 10)), ok(playersPage(2, 5, 11)), ok(playersPage(3, 5, 12)));

        assertThat(provider.fetchPlayers(SEASON, 118)).hasSize(3);
        assertThat(requests).hasSize(3);
    }

    @Test
    void readsOmittedCountsAsZeroOnlyWhenThePlayerWasCovered() {
        var player = providerAnswering(ok(playersPage(1, 1, 10))).fetchPlayers(SEASON, 118).getFirst();

        assertThat(player.player().position()).isEqualTo(Position.DEFENDER);
        assertThat(player.player().heightCm()).isEqualTo(181);
        assertThat(player.stats().goals()).isZero();
        assertThat(player.stats().saves()).as("defesas não se aplicam a jogador de linha").isNull();
        assertThat(player.stats().sourceRating()).isEqualTo(7.07826);

        var uncovered = playersPage(1, 1, 10).replace("\"total\":1056", "\"total\":null")
                .replace("\"total\":167", "\"total\":null");
        assertThat(providerAnswering(ok(uncovered)).fetchPlayers(SEASON, 118).getFirst().stats().goals()).isNull();
    }

    @Test
    void ignoresPlayersWhoDidNotPlay() {
        var bench = playersPage(1, 1, 10).replace("\"minutes\":1884", "\"minutes\":null");

        assertThat(providerAnswering(ok(bench)).fetchPlayers(SEASON, 118)).isEmpty();
    }

    @Test
    void ignoresStatisticsFromAnotherTeam() {
        var otherTeam = playersPage(1, 1, 10).replace("\"team\":{\"id\":118}", "\"team\":{\"id\":999}");

        assertThat(providerAnswering(ok(otherTeam)).fetchPlayers(SEASON, 118)).isEmpty();
    }

    @Test
    void readsMatches() {
        var match = providerAnswering(ok("""
                {"errors":[],"paging":{"current":1,"total":1},"response":[{
                  "fixture":{"id":9,"date":"2024-04-13T21:30:00+00:00","status":{"long":"Match Finished","short":"FT"}},
                  "league":{"id":71,"round":"Regular Season - 1"},
                  "teams":{"home":{"id":119,"name":"Internacional"},"away":{"id":118,"name":"Bahia"}},
                  "goals":{"home":2,"away":1}}]}""")).fetchMatches(SEASON).getFirst();

        assertThat(match.status()).isEqualTo(MatchStatus.FINISHED);
        assertThat(match.homeScore()).isEqualTo(2);
        assertThat(match.awayTeamExternalId()).isEqualTo(118);
    }

    @Test
    void retriesRecoverableFailures() {
        var provider = providerAnswering(
                status(HttpStatus.TOO_MANY_REQUESTS),
                ok("{\"errors\":{\"rateLimit\":\"Too many requests\"},\"response\":[]}"),
                ok(playersPage(1, 1, 10)));

        assertThat(provider.fetchPlayers(SEASON, 118)).hasSize(1);
        assertThat(requests).hasSize(3);
    }

    @Test
    void knowsWhichSeasonsThePlanIncludes() {
        assertThat(providerAnswering().covers(new SeasonKey(71, 2024))).isTrue();
        assertThat(providerAnswering().covers(new SeasonKey(71, 2025))).isFalse();
        assertThat(ApiFootballPlan.PAID.covers(2026)).isTrue();
    }

    @Test
    void doesNotInsistWhenAccessIsDenied() {
        var provider = providerAnswering(status(HttpStatus.FORBIDDEN));

        assertThatThrownBy(() -> provider.fetchTeams(SEASON))
                .isInstanceOf(ProviderException.class)
                .hasMessageContaining("403");
        assertThat(requests).hasSize(1);
    }

    @Test
    void reportsErrorsSentInsideSuccessfulResponses() {
        var provider = providerAnswering(
                ok("{\"errors\":{\"plan\":\"Free plans do not have access to this season\"},\"response\":[]}"));

        assertThatThrownBy(() -> provider.fetchTeams(SEASON)).hasMessageContaining("Free plans");
    }

    @Test
    void stopsBeforeConsumingTheDailyReserve() {
        var provider = providerAnswering(ClientResponse.create(HttpStatus.OK)
                .header("Content-Type", "application/json")
                .header("x-ratelimit-requests-remaining", "5")
                .body("{\"errors\":[],\"response\":[]}")
                .build());

        provider.fetchTeams(SEASON);

        assertThatThrownBy(() -> provider.fetchTeams(SEASON)).isInstanceOf(ProviderQuotaExceededException.class);
        assertThat(requests).hasSize(1);
    }

    private ApiFootballProvider providerAnswering(ClientResponse... responses) {
        Queue<ClientResponse> queue = new ArrayDeque<>(Arrays.asList(responses));
        var webClient = WebClient.builder()
                .baseUrl("https://api.test")
                .exchangeFunction(request -> {
                    requests.add(request.url());
                    return Mono.just(queue.remove());
                })
                .build();
        var properties = new ApiFootballProperties(
                URI.create("https://api.test"), "chave", Duration.ZERO, Duration.ZERO, ApiFootballPlan.FREE, 5, 3,
                Duration.ofMillis(1));
        var client = new ApiFootballClient(
                webClient, new RequestThrottle(Duration.ZERO), new DailyQuota(5, Clock.systemUTC()), properties);
        return new ApiFootballProvider(client, new ApiFootballMapper());
    }

    private static ClientResponse ok(String body) {
        return ClientResponse.create(HttpStatus.OK).header("Content-Type", "application/json").body(body).build();
    }

    private static ClientResponse status(HttpStatus status) {
        return ClientResponse.create(status).build();
    }

    private static String playersPage(int page, int totalPages, long playerId) {
        return """
                {"errors":[],"paging":{"current":%d,"total":%d},"response":[{
                  "player":{"id":%d,"name":"Jogador","birth":{"date":"1992-01-13"},"nationality":"Brazil",
                    "height":"181 cm","photo":null},
                  "statistics":[{
                    "team":{"id":118},
                    "games":{"appearences":23,"minutes":1884,"position":"Defender","rating":"7.078260"},
                    "shots":{"total":7,"on":2},
                    "goals":{"total":null,"conceded":0,"assists":1,"saves":null},
                    "passes":{"total":1056,"key":28,"accuracy":null},
                    "tackles":{"total":43,"blocks":6,"interceptions":23},
                    "duels":{"total":167,"won":91},
                    "dribbles":{"attempts":15,"success":6,"past":null},
                    "fouls":{"drawn":25,"committed":26},
                    "cards":{"yellow":2,"yellowred":null,"red":1}}]}]}""".formatted(page, totalPages, playerId);
    }
}
