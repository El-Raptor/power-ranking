package br.com.powerranking.match;

import br.com.powerranking.team.TeamResponse;
import java.time.Instant;

public record MatchResponse(
        Long id,
        String round,
        Instant kickoffAt,
        MatchStatus status,
        TeamResponse homeTeam,
        TeamResponse awayTeam,
        Integer homeScore,
        Integer awayScore) {

    public static MatchResponse from(FootballMatch match) {
        return new MatchResponse(
                match.getId(),
                match.getRound(),
                match.getKickoffAt(),
                match.getStatus(),
                TeamResponse.from(match.getHomeTeam()),
                TeamResponse.from(match.getAwayTeam()),
                match.getHomeScore(),
                match.getAwayScore());
    }
}
