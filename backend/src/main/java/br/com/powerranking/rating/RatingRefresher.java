package br.com.powerranking.rating;

import br.com.powerranking.collection.CollectionFinished;
import br.com.powerranking.collection.SeasonStatisticsCollected;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Mantém os rankings em dia com a coleta. O de cada liga sai assim que os dados dela ficam prontos; o
 * geral, mais pesado, é refeito uma única vez ao fim da execução.
 */
@Component
class RatingRefresher {

    private final RatingRefreshService refresh;

    RatingRefresher(RatingRefreshService refresh) {
        this.refresh = refresh;
    }

    @EventListener
    void on(SeasonStatisticsCollected event) {
        refresh.refreshLeague(event.seasonId());
    }

    @EventListener
    void on(CollectionFinished event) {
        refresh.refreshOutdated();
    }
}
