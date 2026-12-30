package br.com.powerranking.player;

import br.com.powerranking.infrastructure.error.ResourceNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/players")
class PlayerController {

    private final PlayerRepository players;

    PlayerController(PlayerRepository players) {
        this.players = players;
    }

    @GetMapping("/{playerId}")
    PlayerResponse find(@PathVariable Long playerId) {
        return players.findById(playerId)
                .map(PlayerResponse::from)
                .orElseThrow(() -> ResourceNotFoundException.of("Jogador", playerId));
    }
}
