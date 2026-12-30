package br.com.powerranking.competition;

import br.com.powerranking.provider.DataSource;

public record CompetitionResponse(
        Long id, String name, CompetitionType type, String country, String logoUrl, DataSource source) {

    public static CompetitionResponse from(Competition competition) {
        return new CompetitionResponse(
                competition.getId(),
                competition.getName(),
                competition.getType(),
                competition.getCountry(),
                competition.getLogoUrl(),
                competition.getSource());
    }
}
