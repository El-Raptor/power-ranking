package br.com.powerranking.collection;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

/** Define quando um dado da temporada deve ser coletado de novo. */
@Component
class RefreshPolicy {

    /** Margem para o fuso horário e para correções da fonte após a última rodada. */
    private static final int CONSOLIDATION_DAYS = 3;

    private final CollectionProperties properties;
    private final Clock clock;

    RefreshPolicy(CollectionProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
    }

    /** Nulo quando a temporada já terminou e os dados não mudam mais. */
    Instant nextCollection(LocalDate seasonEnd) {
        boolean consolidated =
                seasonEnd != null && seasonEnd.plusDays(CONSOLIDATION_DAYS).isBefore(LocalDate.now(clock));
        return consolidated ? null : clock.instant().plus(properties.refreshInterval());
    }
}
