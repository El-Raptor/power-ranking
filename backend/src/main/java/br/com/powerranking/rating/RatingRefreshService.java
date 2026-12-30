package br.com.powerranking.rating;

import br.com.powerranking.competition.Competition;
import br.com.powerranking.competition.CompetitionRepository;
import br.com.powerranking.competition.CompetitionType;
import br.com.powerranking.provider.DataSource;
import br.com.powerranking.rating.formula.RatingFormula;
import br.com.powerranking.rating.formula.RatingFormulaRepository;
import br.com.powerranking.season.Season;
import br.com.powerranking.season.SeasonRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Recalcula os rankings cujos dados ou fórmula mudaram desde a última execução. */
@Service
class RatingRefreshService {

    private record CombinedKey(DataSource source, int year) {
    }

    private final RatingCalculationService calculation;
    private final CountedSeasonResolver countedSeasons;
    private final CompetitionRepository competitions;
    private final SeasonRepository seasons;
    private final RatingFormulaRepository formulas;
    private final RatingRunRepository runs;

    RatingRefreshService(
            RatingCalculationService calculation,
            CountedSeasonResolver countedSeasons,
            CompetitionRepository competitions,
            SeasonRepository seasons,
            RatingFormulaRepository formulas,
            RatingRunRepository runs) {
        this.calculation = calculation;
        this.countedSeasons = countedSeasons;
        this.competitions = competitions;
        this.seasons = seasons;
        this.formulas = formulas;
        this.runs = runs;
    }

    @Transactional
    public void refreshLeague(Long seasonId) {
        seasons.findById(seasonId)
                .filter(season -> season.getCompetition().getType() == CompetitionType.LEAGUE)
                .ifPresent(season -> calculation.recalculate(season.getId()));
    }

    @Transactional
    public void refreshOutdated() {
        formulas.findByActiveTrue().ifPresent(formula -> {
            var withStatistics = seasons.findWithStatistics();
            createCombinedSeasons(withStatistics, formula);
            seasons.findRanked().stream()
                    .filter(season -> isOutdated(season, formula))
                    .forEach(season -> calculation.recalculate(season.getId()));
        });
    }

    /** O ranking geral de um ano passa a existir quando a primeira competição que conta fica pronta. */
    private void createCombinedSeasons(List<Season> withStatistics, RatingFormula formula) {
        withStatistics.stream()
                .filter(season -> formula.getParameters()
                        .strengthOf(season.getCompetition().getSource(), season.getCompetition().getExternalId())
                        .isPresent())
                .map(season -> new CombinedKey(season.getCompetition().getSource(), season.getYear()))
                .distinct()
                .forEach(this::createCombinedSeason);
    }

    private void createCombinedSeason(CombinedKey key) {
        var competition = competitions.findBySourceAndType(key.source(), CompetitionType.COMBINED)
                .orElseGet(() -> competitions.save(Competition.combined(key.source())));
        if (seasons.findByCompetitionIdAndYear(competition.getId(), key.year()).isEmpty()) {
            seasons.save(new Season(competition, key.year()));
        }
    }

    private boolean isOutdated(Season season, RatingFormula formula) {
        var counted = countedSeasons.resolve(season, formula.getParameters());
        if (counted.isEmpty()) {
            return false;
        }
        return runs.findLatest(season.getId(), null, Limit.of(1)).stream()
                .findFirst()
                .map(run -> !run.getFormula().getId().equals(formula.getId())
                        || counted.stream().anyMatch(item -> changedAfter(item.season(), run.getCalculatedAt())))
                .orElse(true);
    }

    private static boolean changedAfter(Season season, Instant calculation) {
        return season.getStatisticsUpdatedAt().isAfter(calculation);
    }
}
