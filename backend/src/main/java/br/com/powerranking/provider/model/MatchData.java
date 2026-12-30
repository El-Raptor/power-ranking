package br.com.powerranking.provider.model;

import br.com.powerranking.match.MatchStatus;
import java.time.Instant;

public record MatchData(
        long externalId,
        String round,
        Instant kickoffAt,
        MatchStatus status,
        long homeTeamExternalId,
        long awayTeamExternalId,
        Integer homeScore,
        Integer awayScore) {
}
