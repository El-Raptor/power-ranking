package br.com.powerranking.rating.engine;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Calcula Power Ratings. É uma função pura: a mesma fórmula e as mesmas entradas sempre produzem o
 * mesmo resultado, sem acesso a banco, relógio ou rede.
 */
public class RatingEngine {

    static final String ROOT = "POWER_RATING";

    private final List<ComponentCalculator> calculators =
            List.of(new AttributeCalculator(), new PerformanceCalculator(), new ContextCalculator());

    public List<RatingResult> calculate(FormulaParameters parameters, Collection<RatingInput> inputs) {
        var eligible = inputs.stream()
                .filter(input -> input.position() != null)
                .filter(input -> input.minutes() >= parameters.eligibleMinutes())
                .toList();
        var context = new RatingContext(parameters, new StatisticNormalizer(eligible));
        return inputs.stream()
                .filter(input -> input.position() != null)
                .filter(input -> input.minutes() >= parameters.minimumMinutes())
                .map(input -> rate(input, context))
                .flatMap(Optional::stream)
                .toList();
    }

    private Optional<RatingResult> rate(RatingInput input, RatingContext context) {
        var components = calculators.stream()
                .map(calculator -> calculator.calculate(input, context))
                .flatMap(Optional::stream)
                .toList();
        // Contexto sozinho descreve o time, não o jogador.
        boolean hasPlayerData = components.stream()
                .anyMatch(node -> !node.name().equals(ComponentType.CONTEXT.name()));
        var score = ScoreNode.weightedMean(components);
        if (!hasPlayerData || score.isEmpty()) {
            return Optional.empty();
        }
        double rating =
                round(score.getAsDouble() * context.parameters().scale() / 100 * input.competitionFactor());
        boolean provisional = input.minutes() < context.parameters().eligibleMinutes();
        var breakdown = new ScoreNode(ROOT, null, score.getAsDouble(), 1, components);
        return Optional.of(new RatingResult(input, rating, provisional, breakdown));
    }

    private static double round(double value) {
        return Math.round(value * 100) / 100.0;
    }
}
