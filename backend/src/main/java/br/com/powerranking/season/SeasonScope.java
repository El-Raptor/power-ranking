package br.com.powerranking.season;

import br.com.powerranking.competition.CompetitionType;
import br.com.powerranking.infrastructure.error.ResourceNotFoundException;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Traduz uma temporada nas temporadas de onde vêm seus dados: ela mesma ou, no ranking geral, todas as
 * do mesmo ano que já têm as estatísticas completas.
 */
@Component
@Transactional(readOnly = true)
public class SeasonScope {

    private final SeasonRepository seasons;

    SeasonScope(SeasonRepository seasons) {
        this.seasons = seasons;
    }

    public List<Season> seasonsOf(Season season) {
        var competition = season.getCompetition();
        return competition.getType() == CompetitionType.COMBINED
                ? seasons.findWithStatistics(competition.getSource(), season.getYear())
                : List.of(season);
    }

    public List<Long> seasonIdsOf(Long seasonId) {
        var season = seasons.findById(seasonId)
                .orElseThrow(() -> ResourceNotFoundException.of("Temporada", seasonId));
        return seasonsOf(season).stream().map(Season::getId).toList();
    }
}
