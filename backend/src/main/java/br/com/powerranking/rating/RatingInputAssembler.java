package br.com.powerranking.rating;

import br.com.powerranking.match.FootballMatchRepository;
import br.com.powerranking.match.MatchStatus;
import br.com.powerranking.rating.engine.RatingInput;
import br.com.powerranking.statistics.PlayerSeasonStatistics;
import br.com.powerranking.statistics.PlayerSeasonStatisticsRepository;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/** Reúne, a partir do banco, as entradas do motor de cálculo para uma ou mais temporadas. */
@Component
class RatingInputAssembler {

    private static final double REPETITION_TOLERANCE = 0.05;

    private final PlayerSeasonStatisticsRepository statistics;
    private final FootballMatchRepository matches;

    RatingInputAssembler(PlayerSeasonStatisticsRepository statistics, FootballMatchRepository matches) {
        this.statistics = statistics;
        this.matches = matches;
    }

    List<RatingInput> assemble(List<CountedSeason> countedSeasons) {
        var strengths = countedSeasons.stream()
                .collect(Collectors.toMap(counted -> counted.season().getId(), CountedSeason::strength));
        var form = new TeamForm(matches.findBySeasonIdInAndStatus(strengths.keySet(), MatchStatus.FINISHED));
        return groupBy(statistics.findBySeasonIdInOrderById(strengths.keySet()), row -> row.getPlayer().getId())
                .values().stream()
                .map(RatingInputAssembler::reliableRows)
                .map(rows -> toInput(rows, strengths, form))
                .toList();
    }

    /** A repetição só ocorre dentro de uma competição, nunca entre competições diferentes. */
    private static List<PlayerSeasonStatistics> reliableRows(List<PlayerSeasonStatistics> rows) {
        return groupBy(rows, row -> row.getSeason().getId()).values().stream()
                .map(seasonRows -> seasonRows.getFirst().getSeason().isConsolidated()
                        ? seasonRows
                        : withoutRepetitions(seasonRows))
                .flatMap(List::stream)
                .toList();
    }

    /**
     * O resumo da API-Football repete, no time novo, a temporada inteira de alguns jogadores
     * transferidos, com pequenas diferenças. Linhas de minutagem quase igual são tratadas como a mesma.
     */
    private static List<PlayerSeasonStatistics> withoutRepetitions(List<PlayerSeasonStatistics> rows) {
        var distinct = new ArrayList<PlayerSeasonStatistics>();
        rows.stream().sorted(Comparator.comparingInt(RatingInputAssembler::minutesOf).reversed()).forEach(row -> {
            if (distinct.stream().noneMatch(kept -> isRepetition(kept, row))) {
                distinct.add(row);
            }
        });
        return distinct;
    }

    private static boolean isRepetition(PlayerSeasonStatistics longer, PlayerSeasonStatistics shorter) {
        return minutesOf(shorter) >= minutesOf(longer) * (1 - REPETITION_TOLERANCE);
    }

    /** O jogador fica no time e na posição em que mais jogou, somadas todas as competições. */
    private static RatingInput toInput(
            List<PlayerSeasonStatistics> rows, Map<Long, Double> strengths, TeamForm form) {
        var teamId = mostPlayed(rows, row -> row.getTeam().getId());
        return new RatingInput(
                rows.getFirst().getPlayer().getId(),
                teamId,
                mostPlayed(rows, PlayerSeasonStatistics::getPosition),
                rows.stream().map(PlayerSeasonStatistics::getStats).toList(),
                form.pointsShareOf(teamId),
                averageStrength(rows, strengths));
    }

    /** Valor em que o jogador acumulou mais minutos, ou nulo se nenhuma linha o informar. */
    private static <T> T mostPlayed(List<PlayerSeasonStatistics> rows, Function<PlayerSeasonStatistics, T> value) {
        return groupBy(rows.stream().filter(row -> value.apply(row) != null).toList(), value)
                .entrySet().stream()
                .max(Comparator.comparingInt(entry -> totalMinutes(entry.getValue())))
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    private static double averageStrength(List<PlayerSeasonStatistics> rows, Map<Long, Double> strengths) {
        double weighted = rows.stream()
                .mapToDouble(row -> strengths.get(row.getSeason().getId()) * minutesOf(row))
                .sum();
        int minutes = totalMinutes(rows);
        return minutes == 0 ? 1 : weighted / minutes;
    }

    private static int totalMinutes(Collection<PlayerSeasonStatistics> rows) {
        return rows.stream().mapToInt(RatingInputAssembler::minutesOf).sum();
    }

    private static int minutesOf(PlayerSeasonStatistics row) {
        return row.getStats().minutes();
    }

    private static <K> Map<K, List<PlayerSeasonStatistics>> groupBy(
            List<PlayerSeasonStatistics> rows, Function<PlayerSeasonStatistics, K> key) {
        return rows.stream().collect(Collectors.groupingBy(key, LinkedHashMap::new, Collectors.toList()));
    }
}
