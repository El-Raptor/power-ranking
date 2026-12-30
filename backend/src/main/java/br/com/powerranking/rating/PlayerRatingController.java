package br.com.powerranking.rating;

import br.com.powerranking.rating.RatingResponses.ComponentResponse;
import br.com.powerranking.rating.RatingResponses.HistoryEntry;
import br.com.powerranking.rating.RatingResponses.PlayerRating;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/players/{playerId}")
class PlayerRatingController {

    private final RatingQueryService queries;

    PlayerRatingController(RatingQueryService queries) {
        this.queries = queries;
    }

    @GetMapping("/rating")
    PlayerRating findRating(@PathVariable Long playerId, @RequestParam(required = false) Long seasonId) {
        return queries.findRating(playerId, seasonId);
    }

    @GetMapping("/attributes")
    List<ComponentResponse> findAttributes(
            @PathVariable Long playerId, @RequestParam(required = false) Long seasonId) {
        return queries.findAttributes(playerId, seasonId);
    }

    @GetMapping("/rating/history")
    List<HistoryEntry> findHistory(@PathVariable Long playerId) {
        return queries.findHistory(playerId);
    }
}
