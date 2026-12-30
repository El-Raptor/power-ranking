package br.com.powerranking.rating;

import br.com.powerranking.team.Team;

public record TeamRatingRow(Team team, double rating, long ratedPlayers) {
}
