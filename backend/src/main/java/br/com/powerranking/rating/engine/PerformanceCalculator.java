package br.com.powerranking.rating.engine;

import java.util.Optional;

/**
 * PerformanceScore = média ponderada das estatísticas × SampleFactor. O fator cresce com os minutos
 * jogados e impede que uma amostra pequena gere nota alta. O valor sem o fator fica em rawValue.
 */
class PerformanceCalculator implements ComponentCalculator {

    @Override
    public Optional<ScoreNode> calculate(RatingInput input, RatingContext context) {
        var statistics = context.score(input, context.weightsFor(input).performance());
        var score = ScoreNode.weightedMean(statistics);
        if (score.isEmpty()) {
            return Optional.empty();
        }
        double sampleFactor = Math.min(
                1, (double) input.minutes() / context.parameters().fullSampleMinutes());
        return Optional.of(new ScoreNode(
                ComponentType.PERFORMANCE.name(),
                score.getAsDouble(),
                score.getAsDouble() * sampleFactor,
                context.weightOf(ComponentType.PERFORMANCE),
                statistics));
    }
}
