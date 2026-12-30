package br.com.powerranking.season;

import br.com.powerranking.competition.CompetitionRepository;
import br.com.powerranking.infrastructure.error.ResourceNotFoundException;
import br.com.powerranking.infrastructure.web.PageResponse;
import br.com.powerranking.match.FootballMatchRepository;
import br.com.powerranking.match.MatchResponse;
import br.com.powerranking.team.TeamRepository;
import br.com.powerranking.team.TeamResponse;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class SeasonController {

    private final CompetitionRepository competitions;
    private final SeasonRepository seasons;
    private final SeasonScope scope;
    private final TeamRepository teams;
    private final FootballMatchRepository matches;

    SeasonController(
            CompetitionRepository competitions,
            SeasonRepository seasons,
            SeasonScope scope,
            TeamRepository teams,
            FootballMatchRepository matches) {
        this.competitions = competitions;
        this.seasons = seasons;
        this.scope = scope;
        this.teams = teams;
        this.matches = matches;
    }

    @GetMapping("/competitions/{competitionId}/seasons")
    List<SeasonResponse> listSeasons(@PathVariable Long competitionId) {
        if (!competitions.existsById(competitionId)) {
            throw ResourceNotFoundException.of("Competição", competitionId);
        }
        return seasons.findByCompetitionIdOrderByYearDesc(competitionId).stream()
                .map(SeasonResponse::from)
                .toList();
    }

    @GetMapping("/seasons/{seasonId}/teams")
    List<TeamResponse> listTeams(@PathVariable Long seasonId) {
        return teams.findBySeasons(scope.seasonIdsOf(seasonId)).stream().map(TeamResponse::from).toList();
    }

    @GetMapping("/seasons/{seasonId}/matches")
    PageResponse<MatchResponse> listMatches(
            @PathVariable Long seasonId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        var result = matches.findBySeasonIdInOrderByKickoffAtDescIdDesc(
                scope.seasonIdsOf(seasonId), PageRequest.of(page, size));
        return PageResponse.of(result, result.map(MatchResponse::from).getContent());
    }
}
