package br.com.powerranking.rating.engine;

import br.com.powerranking.statistics.StatLine;

/** Estatísticas de exemplo para testes. */
final class StatLines {

    private StatLines() {
    }

    static StatLine of(int minutes, Integer goals, Integer tackles, Double sourceRating) {
        return new StatLine(minutes, goals, null, null, null, null, null, tackles, null, null, null, null, null,
                null, null, null, null, null, null, null, sourceRating);
    }

    static StatLine goalkeeper(int minutes, Integer saves, Integer conceded) {
        return new StatLine(minutes, null, null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, saves, conceded, null);
    }
}
