package br.com.powerranking.rating;

import br.com.powerranking.competition.CompetitionType;
import br.com.powerranking.rating.engine.FormulaParameters;
import br.com.powerranking.season.Season;
import br.com.powerranking.season.SeasonScope;
import java.util.List;
import java.util.OptionalDouble;
import org.springframework.stereotype.Component;

/** Decide quais temporadas entram em um cálculo. No ranking geral, quem define isso é a fórmula. */
@Component
class CountedSeasonResolver {

    /** Dentro de uma única competição a força é igual para todos e não mudaria a ordem. */
    private static final double SINGLE_COMPETITION_STRENGTH = 1;

    private final SeasonScope scope;

    CountedSeasonResolver(SeasonScope scope) {
        this.scope = scope;
    }

    List<CountedSeason> resolve(Season season, FormulaParameters parameters) {
        if (season.getCompetition().getType() != CompetitionType.COMBINED) {
            return List.of(new CountedSeason(season, SINGLE_COMPETITION_STRENGTH));
        }
        return scope.seasonsOf(season).stream()
                .flatMap(candidate -> strengthOf(candidate, parameters).stream()
                        .mapToObj(strength -> new CountedSeason(candidate, strength)))
                .toList();
    }

    private static OptionalDouble strengthOf(Season season, FormulaParameters parameters) {
        var competition = season.getCompetition();
        return parameters.strengthOf(competition.getSource(), competition.getExternalId());
    }
}
