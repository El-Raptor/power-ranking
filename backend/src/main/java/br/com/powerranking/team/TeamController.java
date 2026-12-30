package br.com.powerranking.team;

import br.com.powerranking.infrastructure.error.ResourceNotFoundException;
import br.com.powerranking.player.PlayerRepository;
import br.com.powerranking.player.PlayerResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/teams")
class TeamController {

    private final TeamRepository teams;
    private final PlayerRepository players;

    TeamController(TeamRepository teams, PlayerRepository players) {
        this.teams = teams;
        this.players = players;
    }

    /** Elenco do time em uma temporada ou, sem {@code seasonId}, em todas as temporadas coletadas. */
    @GetMapping("/{teamId}/players")
    List<PlayerResponse> listPlayers(@PathVariable Long teamId, @RequestParam(required = false) Long seasonId) {
        if (!teams.existsById(teamId)) {
            throw ResourceNotFoundException.of("Time", teamId);
        }
        var squad = seasonId == null ? players.findByTeam(teamId) : players.findByTeamAndSeason(teamId, seasonId);
        return squad.stream().map(PlayerResponse::from).toList();
    }
}
