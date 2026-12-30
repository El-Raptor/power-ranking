package br.com.powerranking.team;

public record TeamResponse(Long id, String name, String country, String logoUrl) {

    public static TeamResponse from(Team team) {
        return new TeamResponse(team.getId(), team.getName(), team.getCountry(), team.getLogoUrl());
    }
}
