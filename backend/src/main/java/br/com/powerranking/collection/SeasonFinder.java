package br.com.powerranking.collection;

import br.com.powerranking.provider.DataSource;
import br.com.powerranking.provider.ProviderException;
import br.com.powerranking.provider.SeasonKey;
import br.com.powerranking.season.Season;
import br.com.powerranking.season.SeasonRepository;
import org.springframework.stereotype.Component;

/** Recupera a temporada gravada pela primeira etapa; sem ela as demais não podem continuar. */
@Component
class SeasonFinder {

    private final SeasonRepository seasons;

    SeasonFinder(SeasonRepository seasons) {
        this.seasons = seasons;
    }

    Season require(DataSource source, SeasonKey key) {
        return seasons.findByCompetitionSourceAndCompetitionExternalIdAndYear(
                        source, key.competitionExternalId(), key.year())
                .orElseThrow(() -> new ProviderException("Temporada %s ainda não coletada".formatted(key)));
    }
}
