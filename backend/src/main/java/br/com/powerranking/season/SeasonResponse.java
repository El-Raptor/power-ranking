package br.com.powerranking.season;

import java.time.LocalDate;

public record SeasonResponse(Long id, int year, String name, LocalDate startDate, LocalDate endDate) {

    public static SeasonResponse from(Season season) {
        return new SeasonResponse(
                season.getId(), season.getYear(), season.getName(), season.getStartDate(), season.getEndDate());
    }
}
