package br.com.powerranking.rating.engine;

import br.com.powerranking.statistics.StatLine;
import java.util.Collection;
import java.util.OptionalDouble;
import java.util.function.Function;

/**
 * Métricas que uma fórmula pode ponderar. Cada uma sabe se extrair das estatísticas e devolve
 * vazio quando a fonte não informou os dados necessários.
 */
public enum Statistic {
    GOALS_PER_90(perNinety(StatLine::goals)),
    ASSISTS_PER_90(perNinety(StatLine::assists)),
    SHOTS_PER_90(perNinety(StatLine::shots)),
    SHOTS_ON_TARGET_PER_90(perNinety(StatLine::shotsOnTarget)),
    SHOT_ACCURACY(ratio(StatLine::shotsOnTarget, StatLine::shots)),
    PASSES_PER_90(perNinety(StatLine::passes)),
    KEY_PASSES_PER_90(perNinety(StatLine::keyPasses)),
    TACKLES_PER_90(perNinety(StatLine::tackles)),
    BLOCKS_PER_90(perNinety(StatLine::blocks)),
    INTERCEPTIONS_PER_90(perNinety(StatLine::interceptions)),
    DUELS_WON_PER_90(perNinety(StatLine::duelsWon)),
    DUEL_SUCCESS(ratio(StatLine::duelsWon, StatLine::duels)),
    DRIBBLES_COMPLETED_PER_90(perNinety(StatLine::dribblesCompleted)),
    DRIBBLE_SUCCESS(ratio(StatLine::dribblesCompleted, StatLine::dribbles)),
    FOULS_DRAWN_PER_90(perNinety(StatLine::foulsDrawn)),
    FOULS_COMMITTED_PER_90(perNinety(StatLine::foulsCommitted), Direction.LOWER_IS_BETTER),
    CARDS_PER_90(perNinety(Statistic::cards), Direction.LOWER_IS_BETTER),
    SAVES_PER_90(perNinety(StatLine::saves)),
    SAVE_RATE(ratio(StatLine::saves, Statistic::shotsFaced)),
    GOALS_CONCEDED_PER_90(perNinety(StatLine::goalsConceded), Direction.LOWER_IS_BETTER),
    MATCH_RATING(StatLine::sourceRating);

    private static final double FULL_MATCH_MINUTES = 90;

    private final Function<StatLine, Double> extractor;
    private final Direction direction;

    Statistic(Function<StatLine, Double> extractor) {
        this(extractor, Direction.HIGHER_IS_BETTER);
    }

    Statistic(Function<StatLine, Double> extractor, Direction direction) {
        this.extractor = extractor;
        this.direction = direction;
    }

    public OptionalDouble extract(StatLine stats) {
        var value = extractor.apply(stats);
        return value == null ? OptionalDouble.empty() : OptionalDouble.of(value);
    }

    /**
     * Valor sobre vários recortes. Os que não informam a estatística saem por inteiro, com seus minutos:
     * do contrário, jogar em uma competição sem cobertura derrubaria as médias por 90 minutos.
     */
    public OptionalDouble extract(Collection<StatLine> lines) {
        return lines.stream()
                .filter(line -> extract(line).isPresent())
                .reduce(StatLine::plus)
                .map(this::extract)
                .orElseGet(OptionalDouble::empty);
    }

    public boolean lowerIsBetter() {
        return direction == Direction.LOWER_IS_BETTER;
    }

    private static Function<StatLine, Double> perNinety(Function<StatLine, Integer> count) {
        return stats -> {
            var value = count.apply(stats);
            return value == null || stats.minutes() == 0 ? null : value * FULL_MATCH_MINUTES / stats.minutes();
        };
    }

    /** Sem tentativas não há aproveitamento a medir: o resultado é ausente, não zero. */
    private static Function<StatLine, Double> ratio(
            Function<StatLine, Integer> successes, Function<StatLine, Integer> attempts) {
        return stats -> {
            var won = successes.apply(stats);
            var total = attempts.apply(stats);
            return won == null || total == null || total == 0 ? null : (double) won / total;
        };
    }

    private static Integer cards(StatLine stats) {
        return addOrNull(stats.yellowCards(), stats.redCards());
    }

    private static Integer shotsFaced(StatLine stats) {
        return addOrNull(stats.saves(), stats.goalsConceded());
    }

    private static Integer addOrNull(Integer first, Integer second) {
        return first == null || second == null ? null : Integer.valueOf(first + second);
    }

    private enum Direction {
        HIGHER_IS_BETTER,
        LOWER_IS_BETTER
    }
}
