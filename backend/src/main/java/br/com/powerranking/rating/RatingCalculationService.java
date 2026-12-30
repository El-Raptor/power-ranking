package br.com.powerranking.rating;

import br.com.powerranking.infrastructure.error.ResourceNotFoundException;
import br.com.powerranking.player.PlayerRepository;
import br.com.powerranking.rating.engine.RatingEngine;
import br.com.powerranking.rating.engine.RatingResult;
import br.com.powerranking.rating.engine.ScoreNode;
import br.com.powerranking.rating.formula.RatingFormulaRepository;
import br.com.powerranking.season.SeasonRepository;
import br.com.powerranking.team.TeamRepository;
import java.time.Clock;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Recalcula uma temporada usando apenas dados já persistidos e guarda o resultado como nova execução. */
@Service
public class RatingCalculationService {

    private static final Logger log = LoggerFactory.getLogger(RatingCalculationService.class);

    private final RatingEngine engine = new RatingEngine();
    private final CountedSeasonResolver countedSeasons;
    private final RatingInputAssembler inputs;
    private final RatingFormulaRepository formulas;
    private final SeasonRepository seasons;
    private final PlayerRepository players;
    private final TeamRepository teams;
    private final RatingRunRepository runs;
    private final PlayerPowerRatingRepository ratings;
    private final Clock clock;

    RatingCalculationService(
            CountedSeasonResolver countedSeasons,
            RatingInputAssembler inputs,
            RatingFormulaRepository formulas,
            SeasonRepository seasons,
            PlayerRepository players,
            TeamRepository teams,
            RatingRunRepository runs,
            PlayerPowerRatingRepository ratings,
            Clock clock) {
        this.countedSeasons = countedSeasons;
        this.inputs = inputs;
        this.formulas = formulas;
        this.seasons = seasons;
        this.players = players;
        this.teams = teams;
        this.runs = runs;
        this.ratings = ratings;
        this.clock = clock;
    }

    /** @return quantidade de jogadores avaliados */
    @Transactional
    public int recalculate(Long seasonId) {
        var season = seasons.findById(seasonId)
                .orElseThrow(() -> ResourceNotFoundException.of("Temporada", seasonId));
        var formula = formulas.findByActiveTrue()
                .orElseThrow(() -> new IllegalStateException("Nenhuma fórmula ativa"));

        var counted = countedSeasons.resolve(season, formula.getParameters());
        var results = engine.calculate(formula.getParameters(), inputs.assemble(counted));
        var run = runs.save(new RatingRun(season, formula, counted, clock.instant()));
        ratings.saveAll(results.stream().map(result -> toEntity(run, result)).toList());
        log.info("Temporada {}: {} ratings calculados com a fórmula {} sobre {} competições",
                seasonId, results.size(), formula.getVersion(), counted.size());
        return results.size();
    }

    private PlayerPowerRating toEntity(RatingRun run, RatingResult result) {
        var input = result.input();
        var rating = new PlayerPowerRating(
                run,
                players.getReferenceById(input.playerId()),
                teams.getReferenceById(input.teamId()),
                input.position(),
                input.minutes(),
                result.rating(),
                result.provisional(),
                input.competitionFactor());
        addComponents(rating, null, result.breakdown().children());
        return rating;
    }

    private static void addComponents(PlayerPowerRating rating, String parent, List<ScoreNode> nodes) {
        for (var node : nodes) {
            rating.addComponent(new PlayerRatingComponent(
                    rating, parent, node.name(), node.rawValue(), node.score(), node.weight(),
                    node.contributionAmong(nodes)));
            addComponents(rating, node.name(), node.children());
        }
    }
}
