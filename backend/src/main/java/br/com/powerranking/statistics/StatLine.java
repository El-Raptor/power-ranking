package br.com.powerranking.statistics;

import jakarta.persistence.Embeddable;
import java.util.function.BinaryOperator;

/**
 * Estatísticas de um jogador em um recorte (partida ou temporada).
 *
 * <p>Valor nulo significa "não informado pela fonte" e nunca é tratado como zero no cálculo.
 */
@Embeddable
public record StatLine(
        int minutes,
        Integer goals,
        Integer assists,
        Integer shots,
        Integer shotsOnTarget,
        Integer passes,
        Integer keyPasses,
        Integer tackles,
        Integer blocks,
        Integer interceptions,
        Integer duels,
        Integer duelsWon,
        Integer dribbles,
        Integer dribblesCompleted,
        Integer foulsDrawn,
        Integer foulsCommitted,
        Integer yellowCards,
        Integer redCards,
        Integer saves,
        Integer goalsConceded,
        Double sourceRating) {

    /** Soma dois recortes; a nota da fonte vira média ponderada pelos minutos. */
    public StatLine plus(StatLine other) {
        return new StatLine(
                minutes + other.minutes,
                sum(goals, other.goals),
                sum(assists, other.assists),
                sum(shots, other.shots),
                sum(shotsOnTarget, other.shotsOnTarget),
                sum(passes, other.passes),
                sum(keyPasses, other.keyPasses),
                sum(tackles, other.tackles),
                sum(blocks, other.blocks),
                sum(interceptions, other.interceptions),
                sum(duels, other.duels),
                sum(duelsWon, other.duelsWon),
                sum(dribbles, other.dribbles),
                sum(dribblesCompleted, other.dribblesCompleted),
                sum(foulsDrawn, other.foulsDrawn),
                sum(foulsCommitted, other.foulsCommitted),
                sum(yellowCards, other.yellowCards),
                sum(redCards, other.redCards),
                sum(saves, other.saves),
                sum(goalsConceded, other.goalsConceded),
                averageRating(other));
    }

    private Double averageRating(StatLine other) {
        BinaryOperator<Double> weighted = (mine, theirs) ->
                (mine * minutes + theirs * other.minutes) / (minutes + other.minutes);
        if (minutes + other.minutes == 0) {
            return sourceRating == null ? other.sourceRating : sourceRating;
        }
        return combine(sourceRating, other.sourceRating, weighted);
    }

    private static Integer sum(Integer first, Integer second) {
        return combine(first, second, Integer::sum);
    }

    private static <T> T combine(T first, T second, BinaryOperator<T> operator) {
        if (first == null) {
            return second;
        }
        return second == null ? first : operator.apply(first, second);
    }
}
