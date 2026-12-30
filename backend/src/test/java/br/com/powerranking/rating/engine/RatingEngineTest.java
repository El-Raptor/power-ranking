package br.com.powerranking.rating.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import br.com.powerranking.player.Position;
import br.com.powerranking.rating.engine.FormulaParameters.PositionWeights;
import br.com.powerranking.statistics.StatLine;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class RatingEngineTest {

    private static final int FULL_SAMPLE = 1800;

    private final RatingEngine engine = new RatingEngine();

    @Test
    void combinesComponentsWithTheConfiguredWeights() {
        // Percentis entre dois jogadores: 75 para o melhor e 25 para o pior.
        var results = engine.calculate(parameters(0.5, 0.4, 0.1), List.of(
                player(1, StatLines.of(FULL_SAMPLE, 0, 40, 8.0), 0.6),
                player(2, StatLines.of(FULL_SAMPLE, 0, 20, 7.0), 0.4)));

        assertThat(results).extracting(RatingResult::rating)
                .containsExactly(0.5 * 75 + 0.4 * 75 + 0.1 * 60, 0.5 * 25 + 0.4 * 25 + 0.1 * 40);
    }

    @Test
    void explainsTheRatingThroughItsComponents() {
        var result = engine.calculate(parameters(0.5, 0.4, 0.1), List.of(
                player(1, StatLines.of(FULL_SAMPLE, 0, 40, 8.0), 0.6),
                player(2, StatLines.of(FULL_SAMPLE, 0, 20, 7.0), 0.4))).getFirst();

        var components = result.breakdown().children();
        double total = components.stream().mapToDouble(node -> node.contributionAmong(components)).sum();
        assertThat(components).extracting(ScoreNode::name).containsExactly("ATTRIBUTE", "PERFORMANCE", "CONTEXT");
        assertThat(total).isCloseTo(result.rating(), within(0.01));
    }

    @Test
    void reducesPerformanceOfSmallSamples() {
        var results = engine.calculate(parameters(0, 1, 0), List.of(
                player(1, StatLines.of(FULL_SAMPLE / 2, 0, 1, 7.0), null),
                player(2, StatLines.of(FULL_SAMPLE, 0, 1, 7.0), null)));

        assertThat(results).extracting(RatingResult::rating).containsExactly(25.0, 50.0);
    }

    @Test
    void redistributesTheWeightOfMissingStatistics() {
        var results = engine.calculate(parameters(0.5, 0.5, 0), List.of(
                player(1, StatLines.of(FULL_SAMPLE, 0, null, 8.0), null),
                player(2, StatLines.of(FULL_SAMPLE, 0, 20, 7.0), null)));

        // Sem desarmes informados não há atributo: vale só o desempenho, e não uma média com zero.
        assertThat(results.getFirst().rating()).isEqualTo(75);
        assertThat(results.getFirst().breakdown().children())
                .extracting(ScoreNode::name)
                .containsExactly("PERFORMANCE");
    }

    @Test
    void separatesIneligibleAndProvisionalPlayers() {
        var results = engine.calculate(parameters(0.5, 0.5, 0), List.of(
                player(1, StatLines.of(89, 0, 1, 7.0), null),
                player(2, StatLines.of(899, 0, 1, 7.0), null),
                player(3, StatLines.of(900, 0, 1, 7.0), null)));

        assertThat(results).extracting(result -> result.input().playerId()).containsExactly(2L, 3L);
        assertThat(results).extracting(RatingResult::provisional).containsExactly(true, false);
    }

    @Test
    void provisionalPlayersDoNotAffectTheOthers() {
        var regulars = List.of(
                player(1, StatLines.of(FULL_SAMPLE, 0, 40, 8.0), null),
                player(2, StatLines.of(FULL_SAMPLE, 0, 20, 7.0), null));
        var withProvisional = List.of(
                regulars.get(0), regulars.get(1), player(3, StatLines.of(100, 9, 90, 10.0), null));

        var expected = engine.calculate(parameters(0.5, 0.5, 0), regulars);
        assertThat(engine.calculate(parameters(0.5, 0.5, 0), withProvisional)).startsWith(
                expected.toArray(RatingResult[]::new));
    }

    @Test
    void neverRatesAPlayerOnContextAlone() {
        var results = engine.calculate(parameters(0.5, 0.4, 0.1), List.of(
                player(1, StatLines.of(FULL_SAMPLE, null, null, null), 0.9)));

        assertThat(results).isEmpty();
    }

    @Test
    void discountsTheRatingInWeakerCompetitions() {
        var stats = StatLines.of(FULL_SAMPLE, 0, 40, 8.0);
        var results = engine.calculate(parameters(0.5, 0.5, 0), List.of(
                new RatingInput(1, 1, Position.DEFENDER, List.of(stats), null, 1),
                new RatingInput(2, 2, Position.DEFENDER, List.of(stats), null, 0.7)));

        assertThat(results).extracting(RatingResult::rating).containsExactly(50.0, 35.0);
    }

    @Test
    void isDeterministic() {
        var inputs = List.of(
                player(1, StatLines.of(1700, 3, 33, 7.1), 0.51),
                player(2, StatLines.of(1201, 1, 21, 6.9), 0.37),
                player(3, StatLines.of(950, 7, 8, 7.7), 0.66));

        assertThat(engine.calculate(parameters(0.5, 0.4, 0.1), inputs))
                .isEqualTo(engine.calculate(parameters(0.5, 0.4, 0.1), inputs));
    }

    @Test
    void invertsStatisticsWhereLessIsBetter() {
        var goalkeepers = List.of(
                new RatingInput(1, 1, Position.GOALKEEPER, List.of(StatLines.goalkeeper(1800, 50, 10)), null, 1),
                new RatingInput(2, 1, Position.GOALKEEPER, List.of(StatLines.goalkeeper(1800, 50, 30)), null, 1));

        var normalizer = new StatisticNormalizer(goalkeepers);

        assertThat(normalizer.normalize(Position.GOALKEEPER, Statistic.GOALS_CONCEDED_PER_90, 0.5)).hasValue(75);
        assertThat(normalizer.normalize(Position.GOALKEEPER, Statistic.GOALS_CONCEDED_PER_90, 1.5)).hasValue(25);
    }

    private static RatingInput player(long id, StatLine stats, Double teamPointsShare) {
        return new RatingInput(id, 1, Position.DEFENDER, List.of(stats), teamPointsShare, 1);
    }

    private static FormulaParameters parameters(double attribute, double performance, double context) {
        var positions = new EnumMap<Position, PositionWeights>(Position.class);
        for (var position : Position.values()) {
            positions.put(position, new PositionWeights(
                    Map.of("DEFENDING", 1.0), Map.of(Statistic.MATCH_RATING, 1.0)));
        }
        return new FormulaParameters(
                100, 90, 900, FULL_SAMPLE,
                Map.of(ComponentType.ATTRIBUTE, attribute,
                        ComponentType.PERFORMANCE, performance,
                        ComponentType.CONTEXT, context),
                Map.of("DEFENDING", Map.of(Statistic.TACKLES_PER_90, 1.0)),
                positions,
                List.of());
    }
}
