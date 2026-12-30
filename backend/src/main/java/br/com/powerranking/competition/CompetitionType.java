package br.com.powerranking.competition;

public enum CompetitionType {
    /** Longa o bastante para ter ranking próprio. */
    LEAGUE,
    /** Poucas partidas por time: conta apenas no ranking geral. */
    CUP,
    /** Ranking geral do ano, que soma as demais competições da mesma fonte. */
    COMBINED
}
