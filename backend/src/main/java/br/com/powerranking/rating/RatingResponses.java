package br.com.powerranking.rating;

import br.com.powerranking.competition.Competition;
import br.com.powerranking.infrastructure.web.PageResponse;
import br.com.powerranking.player.PlayerResponse;
import br.com.powerranking.player.Position;
import br.com.powerranking.rating.engine.CompetitionStrength;
import br.com.powerranking.season.Season;
import br.com.powerranking.team.TeamResponse;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** Contratos REST de rankings e ratings. */
final class RatingResponses {

    private RatingResponses() {
    }

    record RunInfo(
            String formulaVersion, String formulaName, boolean formulaProvisional, double scale,
            Instant calculatedAt, boolean consolidatedData) {

        static RunInfo from(RatingRun run) {
            var formula = run.getFormula();
            return new RunInfo(
                    formula.getVersion(),
                    formula.getName(),
                    formula.isProvisional(),
                    formula.getParameters().scale(),
                    run.getCalculatedAt(),
                    run.isConsolidatedData());
        }
    }

    record PlayerRanking(RunInfo run, PageResponse<PlayerRankingEntry> page) {
    }

    record PlayerRankingEntry(
            long rank, PlayerResponse player, TeamResponse team, Position position, int minutes, double rating,
            boolean provisional) {

        static PlayerRankingEntry from(long rank, PlayerPowerRating rating) {
            return new PlayerRankingEntry(
                    rank,
                    PlayerResponse.from(rating.getPlayer()),
                    TeamResponse.from(rating.getTeam()),
                    rating.getPosition(),
                    rating.getMinutes(),
                    rating.getRating(),
                    rating.isProvisional());
        }
    }

    record TeamRanking(RunInfo run, List<TeamRankingEntry> items) {
    }

    record TeamRankingEntry(int rank, TeamResponse team, double rating, long ratedPlayers) {
    }

    record SeasonSummary(Long id, int year, String competition) {

        static SeasonSummary from(Season season) {
            return new SeasonSummary(season.getId(), season.getYear(), season.getCompetition().getName());
        }
    }

    record CompetitionCoverage(String name, double strength, boolean counted, boolean consolidatedData) {

        static CompetitionCoverage from(CompetitionStrength competition, RatingRun run) {
            var season = run.getCountedSeasons().stream()
                    .map(CountedSeason::season)
                    .filter(candidate -> isOf(candidate.getCompetition(), competition))
                    .findFirst();
            return new CompetitionCoverage(
                    competition.name(),
                    competition.strength(),
                    season.isPresent(),
                    season.map(Season::isConsolidated).orElse(false));
        }

        private static boolean isOf(Competition candidate, CompetitionStrength competition) {
            return candidate.getSource() == competition.source()
                    && Objects.equals(candidate.getExternalId(), competition.externalId());
        }
    }

    record PlayerRating(
            RunInfo run, SeasonSummary season, TeamResponse team, Position position, int minutes, double rating,
            boolean provisional, double competitionFactor, List<ComponentResponse> components) {

        static PlayerRating from(PlayerPowerRating rating) {
            return new PlayerRating(
                    RunInfo.from(rating.getRun()),
                    SeasonSummary.from(rating.getRun().getSeason()),
                    TeamResponse.from(rating.getTeam()),
                    rating.getPosition(),
                    rating.getMinutes(),
                    rating.getRating(),
                    rating.isProvisional(),
                    rating.getCompetitionFactor(),
                    ComponentResponse.childrenOf(null, rating.getComponents()));
        }
    }

    record HistoryEntry(RunInfo run, SeasonSummary season, TeamResponse team, double rating, boolean provisional) {

        static HistoryEntry from(PlayerPowerRating rating) {
            return new HistoryEntry(
                    RunInfo.from(rating.getRun()),
                    SeasonSummary.from(rating.getRun().getSeason()),
                    TeamResponse.from(rating.getTeam()),
                    rating.getRating(),
                    rating.isProvisional());
        }
    }

    /** Árvore que explica o rating: {@code contribution} são os pontos somados ao nível de cima. */
    record ComponentResponse(
            String name, Double rawValue, double score, double weight, double contribution,
            List<ComponentResponse> children) {

        static List<ComponentResponse> childrenOf(String parent, List<PlayerRatingComponent> components) {
            return components.stream()
                    .filter(component -> Objects.equals(component.getParent(), parent))
                    .map(component -> new ComponentResponse(
                            component.getComponent(),
                            component.getRawValue(),
                            component.getNormalizedValue(),
                            component.getWeight(),
                            component.getWeightedValue(),
                            childrenOf(component.getComponent(), components)))
                    .toList();
        }
    }
}
