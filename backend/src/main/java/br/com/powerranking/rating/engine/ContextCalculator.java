package br.com.powerranking.rating.engine;

import java.util.List;
import java.util.Optional;

/** ContextScore = aproveitamento de pontos do time do jogador na temporada. */
class ContextCalculator implements ComponentCalculator {

    @Override
    public Optional<ScoreNode> calculate(RatingInput input, RatingContext context) {
        return Optional.ofNullable(input.teamPointsShare())
                .map(share -> new ScoreNode(
                        ComponentType.CONTEXT.name(),
                        share,
                        share * 100,
                        context.weightOf(ComponentType.CONTEXT),
                        List.of()));
    }
}
