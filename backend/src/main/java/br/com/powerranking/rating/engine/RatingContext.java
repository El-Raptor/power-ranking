package br.com.powerranking.rating.engine;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Parâmetros e população de referência compartilhados por um cálculo. */
record RatingContext(FormulaParameters parameters, StatisticNormalizer normalizer) {

    FormulaParameters.PositionWeights weightsFor(RatingInput input) {
        return parameters.positions().get(input.position());
    }

    double weightOf(ComponentType type) {
        return parameters.componentWeights().getOrDefault(type, 0.0);
    }

    /** Pontua as estatísticas informadas pela fonte e ignora as ausentes. */
    List<ScoreNode> score(RatingInput input, Map<Statistic, Double> weights) {
        return weights.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> score(input, entry.getKey(), entry.getValue()))
                .flatMap(Optional::stream)
                .toList();
    }

    private Optional<ScoreNode> score(RatingInput input, Statistic statistic, double weight) {
        var raw = statistic.extract(input.lines());
        if (raw.isEmpty()) {
            return Optional.empty();
        }
        var normalized = normalizer.normalize(input.position(), statistic, raw.getAsDouble());
        return normalized.isEmpty()
                ? Optional.empty()
                : Optional.of(new ScoreNode(
                        statistic.name(), raw.getAsDouble(), normalized.getAsDouble(), weight, List.of()));
    }
}
