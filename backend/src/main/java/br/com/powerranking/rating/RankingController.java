package br.com.powerranking.rating;

import br.com.powerranking.player.Position;
import br.com.powerranking.rating.RatingResponses.CompetitionCoverage;
import br.com.powerranking.rating.RatingResponses.PlayerRanking;
import br.com.powerranking.rating.RatingResponses.TeamRanking;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class RankingController {

    record RecalculationResponse(int ratedPlayers) {
    }

    private final RatingQueryService queries;
    private final RatingCalculationService calculation;

    RankingController(RatingQueryService queries, RatingCalculationService calculation) {
        this.queries = queries;
        this.calculation = calculation;
    }

    @GetMapping("/rankings")
    PlayerRanking rankPlayers(
            @RequestParam Long seasonId,
            @RequestParam(required = false) Position position,
            @RequestParam(required = false) Long teamId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String formulaVersion,
            @RequestParam(defaultValue = "false") boolean includeProvisional,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        var filter = new RankingFilter(position, teamId, name, includeProvisional);
        return queries.rankPlayers(seasonId, formulaVersion, filter, page, size);
    }

    @GetMapping("/rankings/teams")
    TeamRanking rankTeams(@RequestParam Long seasonId, @RequestParam(required = false) String formulaVersion) {
        return queries.rankTeams(seasonId, formulaVersion);
    }

    @GetMapping("/rankings/competitions")
    List<CompetitionCoverage> listCompetitions(@RequestParam Long seasonId) {
        return queries.listCompetitions(seasonId);
    }

    /** Recalcula com a fórmula ativa, sem nenhuma consulta à fonte externa. */
    @PostMapping("/seasons/{seasonId}/ratings")
    RecalculationResponse recalculate(@PathVariable Long seasonId) {
        return new RecalculationResponse(calculation.recalculate(seasonId));
    }
}
