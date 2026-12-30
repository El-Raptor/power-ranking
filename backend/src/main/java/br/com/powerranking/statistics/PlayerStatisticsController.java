package br.com.powerranking.statistics;

import br.com.powerranking.match.MatchResponse;
import br.com.powerranking.season.SeasonScope;
import br.com.powerranking.team.TeamResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/players/{playerId}")
class PlayerStatisticsController {

    record SeasonStatisticsResponse(String competition, TeamResponse team, int appearances, StatLine stats) {
    }

    record MatchStatisticsResponse(MatchResponse match, TeamResponse team, StatLine stats) {
    }

    private final SeasonScope scope;
    private final PlayerSeasonStatisticsRepository seasonStatistics;
    private final PlayerMatchStatisticsRepository matchStatistics;

    PlayerStatisticsController(
            SeasonScope scope,
            PlayerSeasonStatisticsRepository seasonStatistics,
            PlayerMatchStatisticsRepository matchStatistics) {
        this.scope = scope;
        this.seasonStatistics = seasonStatistics;
        this.matchStatistics = matchStatistics;
    }

    @GetMapping("/statistics")
    List<SeasonStatisticsResponse> listSeasonStatistics(@PathVariable Long playerId, @RequestParam Long seasonId) {
        return seasonStatistics.findBySeasonIdInAndPlayerIdOrderById(scope.seasonIdsOf(seasonId), playerId).stream()
                .map(row -> new SeasonStatisticsResponse(
                        row.getSeason().getCompetition().getName(),
                        TeamResponse.from(row.getTeam()),
                        row.getAppearances(),
                        row.getStats()))
                .toList();
    }

    @GetMapping("/matches")
    List<MatchStatisticsResponse> listMatchStatistics(@PathVariable Long playerId, @RequestParam Long seasonId) {
        return matchStatistics.findByPlayerAndSeasons(playerId, scope.seasonIdsOf(seasonId)).stream()
                .map(row -> new MatchStatisticsResponse(
                        MatchResponse.from(row.getMatch()), TeamResponse.from(row.getTeam()), row.getStats()))
                .toList();
    }
}
