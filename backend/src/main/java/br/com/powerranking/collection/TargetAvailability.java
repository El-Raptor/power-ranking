package br.com.powerranking.collection;

enum TargetAvailability {
    AVAILABLE,
    /** A fonte está desligada ou sem chave. */
    SOURCE_DISABLED,
    /** O plano contratado na fonte não inclui a temporada. */
    SEASON_NOT_COVERED
}
