package br.com.powerranking.rating;

import br.com.powerranking.collection.TrackedSeasons;
import br.com.powerranking.infrastructure.error.ResourceNotFoundException;
import br.com.powerranking.infrastructure.web.PageResponse;
import br.com.powerranking.player.PlayerRepository;
import br.com.powerranking.rating.RatingResponses.CompetitionCoverage;
import br.com.powerranking.rating.RatingResponses.ComponentResponse;
import br.com.powerranking.rating.RatingResponses.HistoryEntry;
import br.com.powerranking.rating.RatingResponses.PlayerRanking;
import br.com.powerranking.rating.RatingResponses.PlayerRankingEntry;
import br.com.powerranking.rating.RatingResponses.PlayerRating;
import br.com.powerranking.rating.RatingResponses.RunInfo;
import br.com.powerranking.rating.RatingResponses.TeamRanking;
import br.com.powerranking.rating.RatingResponses.TeamRankingEntry;
import br.com.powerranking.rating.engine.ComponentType;
import br.com.powerranking.team.TeamResponse;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Consultas de rankings e ratings já calculados. */
@Service
@Transactional(readOnly = true)
class RatingQueryService {

    private static final Sort RANKING_ORDER =
            Sort.by(Sort.Order.desc("rating"), Sort.Order.desc("minutes"), Sort.Order.asc("id"));

    private final RatingRunRepository runs;
    private final PlayerPowerRatingRepository ratings;
    private final PlayerRepository players;
    private final TrackedSeasons tracked;

    RatingQueryService(
            RatingRunRepository runs,
            PlayerPowerRatingRepository ratings,
            PlayerRepository players,
            TrackedSeasons tracked) {
        this.runs = runs;
        this.ratings = ratings;
        this.players = players;
        this.tracked = tracked;
    }

    PlayerRanking rankPlayers(Long seasonId, String formulaVersion, RankingFilter filter, int page, int size) {
        var run = latestRun(seasonId, formulaVersion);
        var result = ratings.findAll(
                RatingSpecifications.matching(run, filter), PageRequest.of(page, size, RANKING_ORDER));
        return new PlayerRanking(RunInfo.from(run), PageResponse.of(result, toEntries(run, filter, result)));
    }

    TeamRanking rankTeams(Long seasonId, String formulaVersion) {
        var run = latestRun(seasonId, formulaVersion);
        var entries = new ArrayList<TeamRankingEntry>();
        var seasonIds = run.getCountedSeasons().stream().map(counted -> counted.season().getId()).toList();
        for (var row : ratings.rankTeams(seasonIds, run.getId())) {
            entries.add(new TeamRankingEntry(
                    entries.size() + 1, TeamResponse.from(row.team()), row.rating(), row.ratedPlayers()));
        }
        return new TeamRanking(RunInfo.from(run), entries);
    }

    /** Competições da fórmula disputadas no ano, separando as que já entraram no cálculo das que faltam coletar. */
    List<CompetitionCoverage> listCompetitions(Long seasonId) {
        var run = latestRun(seasonId, null);
        return run.getFormula().getParameters().competitions().stream()
                .filter(competition -> tracked.includes(
                        competition.source(), competition.externalId(), run.getSeason().getYear()))
                .map(competition -> CompetitionCoverage.from(competition, run))
                .toList();
    }

    /** Sem temporada informada, considera a mais recente em que o jogador foi avaliado. */
    PlayerRating findRating(Long playerId, Long seasonId) {
        return PlayerRating.from(latestRating(playerId, seasonId));
    }

    List<ComponentResponse> findAttributes(Long playerId, Long seasonId) {
        return ComponentResponse.childrenOf(
                ComponentType.ATTRIBUTE.name(), latestRating(playerId, seasonId).getComponents());
    }

    List<HistoryEntry> findHistory(Long playerId) {
        requirePlayer(playerId);
        return ratings.findByPlayer(playerId, null, Limit.unlimited()).stream().map(HistoryEntry::from).toList();
    }

    private PlayerPowerRating latestRating(Long playerId, Long seasonId) {
        requirePlayer(playerId);
        return ratings.findByPlayer(playerId, seasonId, Limit.of(1)).stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("O jogador não tem rating calculado"));
    }

    private void requirePlayer(Long playerId) {
        if (!players.existsById(playerId)) {
            throw ResourceNotFoundException.of("Jogador", playerId);
        }
    }

    private RatingRun latestRun(Long seasonId, String formulaVersion) {
        return runs.findLatest(seasonId, formulaVersion, Limit.of(1)).stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Ainda não há ranking calculado para a temporada"));
    }

    private List<PlayerRankingEntry> toEntries(RatingRun run, RankingFilter filter, Page<PlayerPowerRating> page) {
        var entries = new ArrayList<PlayerRankingEntry>();
        for (var rating : page) {
            long rank = filter.hasName()
                    ? rankIgnoringName(run, filter, rating)
                    : page.getPageable().getOffset() + entries.size() + 1;
            entries.add(PlayerRankingEntry.from(rank, rating));
        }
        return entries;
    }

    /** Ao buscar por nome, mostra a colocação real do jogador, e não a posição no resultado da busca. */
    private long rankIgnoringName(RatingRun run, RankingFilter filter, PlayerPowerRating rating) {
        var above = RatingSpecifications.matching(run, filter.withoutName())
                .and(RatingSpecifications.rankedAbove(rating));
        return ratings.count(above) + 1;
    }
}
