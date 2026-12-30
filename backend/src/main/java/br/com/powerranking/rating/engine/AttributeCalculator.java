package br.com.powerranking.rating.engine;

import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;

/** AttributeScore = Σ(atributoᵢ × pesoᵢ) / Σ(pesosᵢ), com os atributos da posição do jogador. */
class AttributeCalculator implements ComponentCalculator {

    @Override
    public Optional<ScoreNode> calculate(RatingInput input, RatingContext context) {
        var attributes = new ArrayList<ScoreNode>();
        var definitions = context.parameters().attributes();
        // Ordem alfabética: o resultado não pode depender da ordem das chaves do JSON.
        context.weightsFor(input).attributes().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    var statistics = context.score(input, definitions.get(entry.getKey()));
                    ScoreNode.weightedMean(statistics).ifPresent(score -> attributes.add(
                            new ScoreNode(entry.getKey(), null, score, entry.getValue(), statistics)));
                });

        var score = ScoreNode.weightedMean(attributes);
        return score.isEmpty()
                ? Optional.empty()
                : Optional.of(new ScoreNode(
                        ComponentType.ATTRIBUTE.name(),
                        null,
                        score.getAsDouble(),
                        context.weightOf(ComponentType.ATTRIBUTE),
                        attributes));
    }
}
