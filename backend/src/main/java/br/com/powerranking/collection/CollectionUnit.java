package br.com.powerranking.collection;

import br.com.powerranking.provider.DataSource;
import br.com.powerranking.provider.SeasonKey;

/** Menor porção coletável: uma consulta lógica cujo resultado é gravado em uma transação. */
record CollectionUnit(DataSource source, CollectionResource resource, String key) {

    static CollectionUnit ofSeason(DataSource source, CollectionResource resource, SeasonKey season) {
        return new CollectionUnit(source, resource, season.toString());
    }

    static CollectionUnit ofItem(DataSource source, CollectionResource resource, SeasonKey season, long itemId) {
        return new CollectionUnit(source, resource, season + ":" + itemId);
    }
}
