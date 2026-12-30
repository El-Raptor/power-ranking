package br.com.powerranking.provider.apifootball;

import br.com.powerranking.provider.DataSource;
import br.com.powerranking.provider.FootballDataProvider;
import br.com.powerranking.provider.ProviderException;
import br.com.powerranking.provider.SeasonKey;
import br.com.powerranking.provider.apifootball.ApiFootballDtos.Envelope;
import br.com.powerranking.provider.apifootball.ApiFootballDtos.FixtureItem;
import br.com.powerranking.provider.apifootball.ApiFootballDtos.FixturePlayersItem;
import br.com.powerranking.provider.apifootball.ApiFootballDtos.LeagueItem;
import br.com.powerranking.provider.apifootball.ApiFootballDtos.PlayerItem;
import br.com.powerranking.provider.apifootball.ApiFootballDtos.TeamItem;
import br.com.powerranking.provider.model.CompetitionData;
import br.com.powerranking.provider.model.MatchData;
import br.com.powerranking.provider.model.PlayerMatchData;
import br.com.powerranking.provider.model.PlayerSeasonData;
import br.com.powerranking.provider.model.TeamData;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;

class ApiFootballProvider implements FootballDataProvider {

    private static final Logger log = LoggerFactory.getLogger(ApiFootballProvider.class);

    private static final ParameterizedTypeReference<Envelope<LeagueItem>> LEAGUES = new ParameterizedTypeReference<>() {
    };
    private static final ParameterizedTypeReference<Envelope<TeamItem>> TEAMS = new ParameterizedTypeReference<>() {
    };
    private static final ParameterizedTypeReference<Envelope<FixtureItem>> FIXTURES =
            new ParameterizedTypeReference<>() {
            };
    private static final ParameterizedTypeReference<Envelope<PlayerItem>> PLAYERS = new ParameterizedTypeReference<>() {
    };
    private static final ParameterizedTypeReference<Envelope<FixturePlayersItem>> FIXTURE_PLAYERS =
            new ParameterizedTypeReference<>() {
            };

    private final ApiFootballClient client;
    private final ApiFootballMapper mapper;

    ApiFootballProvider(ApiFootballClient client, ApiFootballMapper mapper) {
        this.client = client;
        this.mapper = mapper;
    }

    @Override
    public DataSource source() {
        return DataSource.API_FOOTBALL;
    }

    @Override
    public boolean covers(SeasonKey season) {
        return client.plan().covers(season.year());
    }

    @Override
    public CompetitionData fetchCompetition(SeasonKey season) {
        return client.get("/leagues", Map.of("id", season.competitionExternalId()), LEAGUES).response().stream()
                .findFirst()
                .map(item -> mapper.toCompetition(item, season.year()))
                .orElseThrow(() -> new ProviderException("Competição inexistente na API-Football: " + season));
    }

    @Override
    public List<TeamData> fetchTeams(SeasonKey season) {
        return client.get("/teams", seasonParameters(season), TEAMS).response().stream()
                .map(mapper::toTeam)
                .toList();
    }

    @Override
    public List<MatchData> fetchMatches(SeasonKey season) {
        return client.get("/fixtures", seasonParameters(season), FIXTURES).response().stream()
                .map(mapper::toMatch)
                .toList();
    }

    /** Consulta por time porque o plano gratuito limita o número de páginas de cada consulta. */
    @Override
    public List<PlayerSeasonData> fetchPlayers(SeasonKey season, long teamExternalId) {
        var players = new ArrayList<PlayerSeasonData>();
        int totalPages = 1;
        for (int page = 1; page <= Math.min(totalPages, client.plan().maxPage()); page++) {
            var envelope = client.get("/players", Map.of(
                    "league", season.competitionExternalId(),
                    "season", season.year(),
                    "team", teamExternalId,
                    "page", page), PLAYERS);
            totalPages = envelope.totalPages();
            envelope.response().stream()
                    .map(item -> mapper.toPlayerSeason(item, teamExternalId))
                    .flatMap(Optional::stream)
                    .forEach(players::add);
        }
        if (totalPages > client.plan().maxPage()) {
            log.warn("Resumo incompleto do time {}: {} páginas, mas o plano permite {}. "
                            + "As partidas detalhadas completam os jogadores faltantes.",
                    teamExternalId, totalPages, client.plan().maxPage());
        }
        return players;
    }

    @Override
    public List<PlayerMatchData> fetchMatchStatistics(long matchExternalId) {
        return client.get("/fixtures/players", Map.of("fixture", matchExternalId), FIXTURE_PLAYERS).response().stream()
                .flatMap(mapper::toPlayerMatches)
                .toList();
    }

    private static Map<String, Object> seasonParameters(SeasonKey season) {
        return Map.of("league", season.competitionExternalId(), "season", season.year());
    }
}
