package br.com.powerranking.rating;

import br.com.powerranking.match.FootballMatch;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/** Aproveitamento de pontos de cada time em um conjunto de partidas. */
class TeamForm {

    private static final int POINTS_PER_WIN = 3;
    private static final int POINTS_PER_DRAW = 1;

    private final Map<Long, Integer> pointsByTeam = new HashMap<>();
    private final Map<Long, Integer> matchesByTeam = new HashMap<>();

    TeamForm(Collection<FootballMatch> matches) {
        matches.stream().filter(FootballMatch::hasFinalScore).forEach(this::register);
    }

    private void register(FootballMatch match) {
        int difference = match.getHomeScore() - match.getAwayScore();
        register(match.getHomeTeam().getId(), difference);
        register(match.getAwayTeam().getId(), -difference);
    }

    private void register(Long teamId, int goalDifference) {
        int points = goalDifference > 0 ? POINTS_PER_WIN : goalDifference == 0 ? POINTS_PER_DRAW : 0;
        pointsByTeam.merge(teamId, points, Integer::sum);
        matchesByTeam.merge(teamId, 1, Integer::sum);
    }

    /** De 0 a 1, ou nulo se o time não tem partidas encerradas. */
    Double pointsShareOf(Long teamId) {
        var played = matchesByTeam.get(teamId);
        return played == null ? null : (double) pointsByTeam.get(teamId) / (played * POINTS_PER_WIN);
    }
}
