package br.com.powerranking.collection;

import br.com.powerranking.provider.FootballDataProvider;
import br.com.powerranking.provider.ProviderException;
import br.com.powerranking.provider.SeasonKey;

/** Etapa da coleta de uma temporada. A ordem de execução é dada por {@code @Order}. */
interface CollectionStep {

    /** @throws ProviderException quando não é possível seguir para as próximas etapas */
    void execute(FootballDataProvider provider, SeasonKey season);
}
