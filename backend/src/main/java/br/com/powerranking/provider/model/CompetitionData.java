package br.com.powerranking.provider.model;

import br.com.powerranking.competition.CompetitionType;

public record CompetitionData(
        String name, CompetitionType type, String country, String logoUrl, SeasonData season) {
}
