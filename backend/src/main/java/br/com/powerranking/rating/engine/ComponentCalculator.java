package br.com.powerranking.rating.engine;

import java.util.Optional;

/** Calcula um componente do rating. Novos componentes entram como novas implementações. */
interface ComponentCalculator {

    /** Vazio quando não há dados suficientes; o peso é então redistribuído entre os demais. */
    Optional<ScoreNode> calculate(RatingInput input, RatingContext context);
}
