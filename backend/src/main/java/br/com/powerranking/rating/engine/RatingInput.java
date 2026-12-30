package br.com.powerranking.rating.engine;

import br.com.powerranking.player.Position;
import br.com.powerranking.statistics.StatLine;
import java.util.List;

/**
 * Tudo o que o motor precisa saber de um jogador.
 *
 * @param lines números do jogador em cada time e competição, separados porque a cobertura da fonte varia
 * @param teamPointsShare aproveitamento do time (0 a 1), ou nulo quando desconhecido
 * @param competitionFactor força média (0 a 1) das competições disputadas, ponderada pelos minutos
 */
public record RatingInput(
        long playerId,
        long teamId,
        Position position,
        List<StatLine> lines,
        Double teamPointsShare,
        double competitionFactor) {

    public int minutes() {
        return lines.stream().mapToInt(StatLine::minutes).sum();
    }
}
