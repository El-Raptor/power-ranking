package br.com.powerranking.collection;

import br.com.powerranking.infrastructure.error.ResourceNotFoundException;
import br.com.powerranking.match.FootballMatchRepository;
import br.com.powerranking.match.MatchStatus;
import br.com.powerranking.player.Position;
import br.com.powerranking.season.Season;
import br.com.powerranking.season.SeasonRepository;
import br.com.powerranking.statistics.PlayerMatchStatistics;
import br.com.powerranking.statistics.PlayerMatchStatisticsRepository;
import br.com.powerranking.statistics.PlayerSeasonStatistics;
import br.com.powerranking.statistics.PlayerSeasonStatisticsRepository;
import br.com.powerranking.statistics.StatLine;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Refaz os totais da temporada a partir das partidas, a origem mais precisa, e avisa quem depende deles. */
@Service
class SeasonConsolidator {

    private static final Logger log = LoggerFactory.getLogger(SeasonConsolidator.class);

    /** Com mais partidas sem dados do que isto, o resumo da fonte continua sendo a melhor origem. */
    private static final double MINIMUM_COVERAGE = 0.95;

    private record Membership(Long teamId, Long playerId) {
    }

    private final SeasonRepository seasons;
    private final FootballMatchRepository matches;
    private final PlayerMatchStatisticsRepository matchStatistics;
    private final PlayerSeasonStatisticsRepository seasonStatistics;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    SeasonConsolidator(
            SeasonRepository seasons,
            FootballMatchRepository matches,
            PlayerMatchStatisticsRepository matchStatistics,
            PlayerSeasonStatisticsRepository seasonStatistics,
            ApplicationEventPublisher events,
            Clock clock) {
        this.seasons = seasons;
        this.matches = matches;
        this.matchStatistics = matchStatistics;
        this.seasonStatistics = seasonStatistics;
        this.events = events;
        this.clock = clock;
    }

    @Transactional
    public void consolidate(Long seasonId) {
        var season = seasons.findById(seasonId)
                .orElseThrow(() -> ResourceNotFoundException.of("Temporada", seasonId));
        double coverage = coverageOf(seasonId);
        if (coverage < MINIMUM_COVERAGE) {
            log.info("Temporada {} mantém o resumo da fonte: só {}% das partidas têm dados dos jogadores",
                    seasonId, Math.round(coverage * 100));
            return;
        }
        var linesByMembership = matchStatistics.findBySeason(seasonId).stream()
                .collect(Collectors.groupingBy(
                        line -> new Membership(line.getTeam().getId(), line.getPlayer().getId()),
                        LinkedHashMap::new,
                        Collectors.toList()));

        seasonStatistics.deleteBySeason(seasonId);
        seasonStatistics.saveAll(linesByMembership.values().stream().map(lines -> toTotal(season, lines)).toList());
        season.markConsolidated(clock.instant());
        log.info("Temporada {} consolidada: {} vínculos entre jogador e time", seasonId, linesByMembership.size());
        events.publishEvent(new SeasonStatisticsCollected(seasonId));
    }

    private double coverageOf(Long seasonId) {
        long finished = matches.countBySeasonIdAndStatus(seasonId, MatchStatus.FINISHED);
        return finished == 0 ? 0 : (double) matchStatistics.countMatchesWithStatistics(seasonId) / finished;
    }

    private static PlayerSeasonStatistics toTotal(Season season, List<PlayerMatchStatistics> lines) {
        var first = lines.getFirst();
        var total = new PlayerSeasonStatistics(season, first.getTeam(), first.getPlayer());
        total.update(
                mainPositionOf(lines),
                lines.size(),
                lines.stream().map(PlayerMatchStatistics::getStats).reduce(StatLine::plus).orElseThrow());
        return total;
    }

    /** Posição com mais minutos; sem essa informação nas partidas, vale a do cadastro do jogador. */
    private static Position mainPositionOf(List<PlayerMatchStatistics> lines) {
        return lines.stream()
                .filter(line -> line.getPosition() != null)
                .collect(Collectors.groupingBy(
                        PlayerMatchStatistics::getPosition,
                        Collectors.summingInt(line -> line.getStats().minutes())))
                .entrySet().stream()
                .max(Map.Entry.<Position, Integer>comparingByValue().thenComparing(Map.Entry.comparingByKey()))
                .map(Map.Entry::getKey)
                .orElseGet(() -> lines.getFirst().getPlayer().getPosition());
    }
}
