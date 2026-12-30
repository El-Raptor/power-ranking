package br.com.powerranking.collection;

import br.com.powerranking.competition.Competition;
import br.com.powerranking.competition.CompetitionRepository;
import br.com.powerranking.infrastructure.error.ResourceNotFoundException;
import br.com.powerranking.match.FootballMatch;
import br.com.powerranking.match.FootballMatchRepository;
import br.com.powerranking.player.Player;
import br.com.powerranking.player.PlayerRepository;
import br.com.powerranking.provider.DataSource;
import br.com.powerranking.provider.SeasonKey;
import br.com.powerranking.provider.model.CompetitionData;
import br.com.powerranking.provider.model.MatchData;
import br.com.powerranking.provider.model.PlayerData;
import br.com.powerranking.provider.model.PlayerMatchData;
import br.com.powerranking.provider.model.PlayerSeasonData;
import br.com.powerranking.provider.model.TeamData;
import br.com.powerranking.season.Season;
import br.com.powerranking.season.SeasonRepository;
import br.com.powerranking.statistics.PlayerMatchStatistics;
import br.com.powerranking.statistics.PlayerMatchStatisticsRepository;
import br.com.powerranking.statistics.PlayerSeasonStatistics;
import br.com.powerranking.statistics.PlayerSeasonStatisticsRepository;
import br.com.powerranking.team.Team;
import br.com.powerranking.team.TeamRepository;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Grava os dados coletados. Cada método é uma transação e pode ser repetido sem duplicar registros. */
@Service
class SeasonDataWriter {

    private static final Logger log = LoggerFactory.getLogger(SeasonDataWriter.class);

    private final CompetitionRepository competitions;
    private final SeasonRepository seasons;
    private final TeamRepository teams;
    private final PlayerRepository players;
    private final FootballMatchRepository matches;
    private final PlayerSeasonStatisticsRepository seasonStatistics;
    private final PlayerMatchStatisticsRepository matchStatistics;
    private final Clock clock;

    SeasonDataWriter(
            CompetitionRepository competitions,
            SeasonRepository seasons,
            TeamRepository teams,
            PlayerRepository players,
            FootballMatchRepository matches,
            PlayerSeasonStatisticsRepository seasonStatistics,
            PlayerMatchStatisticsRepository matchStatistics,
            Clock clock) {
        this.competitions = competitions;
        this.seasons = seasons;
        this.teams = teams;
        this.players = players;
        this.matches = matches;
        this.seasonStatistics = seasonStatistics;
        this.matchStatistics = matchStatistics;
        this.clock = clock;
    }

    @Transactional
    public void storeCompetition(DataSource source, SeasonKey key, CompetitionData data) {
        var competition = competitions.findBySourceAndExternalId(source, key.competitionExternalId())
                .orElseGet(() -> new Competition(source, key.competitionExternalId()));
        competition.update(data);
        competitions.save(competition);

        var season = findSeason(source, key).orElseGet(() -> new Season(competition, key.year()));
        season.update(data.season());
        seasons.save(season);
    }

    @Transactional
    public void storeTeams(DataSource source, SeasonKey key, List<TeamData> data) {
        var participants = new ArrayList<Team>();
        for (var item : data) {
            var team = teams.findBySourceAndExternalId(source, item.externalId())
                    .orElseGet(() -> new Team(source, item.externalId()));
            team.update(item);
            participants.add(teams.save(team));
        }
        requireSeason(source, key).registerTeams(participants);
    }

    @Transactional
    public void storeMatches(DataSource source, SeasonKey key, List<MatchData> data) {
        var season = requireSeason(source, key);
        var teamsById = teamsByExternalId(season);
        for (var item : data) {
            var home = teamsById.get(item.homeTeamExternalId());
            var away = teamsById.get(item.awayTeamExternalId());
            if (home == null || away == null) {
                log.warn("Partida {} ignorada: time fora da temporada {}", item.externalId(), key);
                continue;
            }
            var match = matches.findBySourceAndExternalId(source, item.externalId())
                    .orElseGet(() -> new FootballMatch(source, item.externalId(), season));
            match.update(item, home, away);
            matches.save(match);
        }
    }

    @Transactional
    public void storePlayers(DataSource source, SeasonKey key, long teamExternalId, List<PlayerSeasonData> data) {
        var season = requireSeason(source, key);
        var team = teams.findBySourceAndExternalId(source, teamExternalId)
                .orElseThrow(() -> ResourceNotFoundException.of("Time", teamExternalId));
        var playersById = playersByExternalId(source, data.stream().map(item -> item.player().externalId()).toList());
        Map<Long, PlayerSeasonStatistics> rows = seasonStatistics
                .findBySeasonIdAndTeamId(season.getId(), team.getId()).stream()
                .collect(Collectors.toMap(row -> row.getPlayer().getExternalId(), Function.identity()));

        for (var item : data) {
            long playerId = item.player().externalId();
            var player = playersById.computeIfAbsent(playerId, id -> new Player(source, id));
            player.update(item.player());
            players.save(player);
            var row = rows.computeIfAbsent(playerId, id -> new PlayerSeasonStatistics(season, team, player));
            row.update(item.player().position(), item.appearances(), item.stats());
            seasonStatistics.save(row);
        }
    }

    @Transactional
    public void storeMatchStatistics(DataSource source, long matchExternalId, List<PlayerMatchData> data) {
        var match = matches.findBySourceAndExternalId(source, matchExternalId)
                .orElseThrow(() -> ResourceNotFoundException.of("Partida", matchExternalId));
        var teamsById = teamsByExternalId(match.getSeason());
        var playersById = playersByExternalId(source, data.stream().map(item -> item.player().externalId()).toList());

        matchStatistics.deleteByMatch(match.getId());
        for (var item : data) {
            var team = teamsById.get(item.teamExternalId());
            if (team == null) {
                log.warn("Time {} da partida {} ignorado: fora da temporada", item.teamExternalId(), matchExternalId);
                continue;
            }
            var player = playersById.computeIfAbsent(
                    item.player().externalId(), id -> createPlayer(source, item.player()));
            matchStatistics.save(new PlayerMatchStatistics(
                    match, team, player, item.player().position(), item.stats()));
        }
    }

    @Transactional
    public void markStatisticsUpdated(Long seasonId) {
        seasons.findById(seasonId)
                .orElseThrow(() -> ResourceNotFoundException.of("Temporada", seasonId))
                .markStatisticsUpdated(clock.instant());
    }

    private Player createPlayer(DataSource source, PlayerData data) {
        var player = new Player(source, data.externalId());
        player.update(data);
        return players.save(player);
    }

    private Optional<Season> findSeason(DataSource source, SeasonKey key) {
        return seasons.findByCompetitionSourceAndCompetitionExternalIdAndYear(
                source, key.competitionExternalId(), key.year());
    }

    private Season requireSeason(DataSource source, SeasonKey key) {
        return findSeason(source, key).orElseThrow(() -> ResourceNotFoundException.of("Temporada", key));
    }

    private static Map<Long, Team> teamsByExternalId(Season season) {
        return season.getTeams().stream().collect(Collectors.toMap(Team::getExternalId, Function.identity()));
    }

    private Map<Long, Player> playersByExternalId(DataSource source, Collection<Long> externalIds) {
        var result = new HashMap<Long, Player>();
        players.findBySourceAndExternalIdIn(source, externalIds)
                .forEach(player -> result.put(player.getExternalId(), player));
        return result;
    }
}
