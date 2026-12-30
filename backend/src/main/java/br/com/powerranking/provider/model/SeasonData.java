package br.com.powerranking.provider.model;

import java.time.LocalDate;

/** @param matchStatisticsAvailable se a fonte tem o desempenho dos jogadores em cada partida */
public record SeasonData(String name, LocalDate startDate, LocalDate endDate, boolean matchStatisticsAvailable) {
}
