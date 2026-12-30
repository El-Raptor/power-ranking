package br.com.powerranking.collection;

import br.com.powerranking.provider.DataSource;
import org.springframework.stereotype.Component;

/** Informa aos demais módulos quais temporadas o sistema acompanha, coletadas ou não. */
@Component
public class TrackedSeasons {

    private final CollectionProperties properties;

    TrackedSeasons(CollectionProperties properties) {
        this.properties = properties;
    }

    public boolean includes(DataSource source, long competitionExternalId, int year) {
        return properties.targets().stream().anyMatch(target -> target.source() == source
                && target.competition() == competitionExternalId
                && target.season() == year);
    }
}
