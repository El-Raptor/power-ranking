package br.com.powerranking.collection;

import br.com.powerranking.provider.ProviderException;
import br.com.powerranking.provider.ProviderQuotaExceededException;
import java.time.Clock;
import java.time.Instant;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Evita coletas repetidas e registra o resultado de cada unidade, o que torna a coleta retomável. */
@Component
class CollectionTracker {

    enum Outcome {
        COLLECTED,
        SKIPPED,
        FAILED
    }

    private static final Logger log = LoggerFactory.getLogger(CollectionTracker.class);

    private final CollectionStateRepository states;
    private final Clock clock;

    CollectionTracker(CollectionStateRepository states, Clock clock) {
        this.states = states;
        this.clock = clock;
    }

    /**
     * Busca e grava uma unidade, se já estiver na hora. A busca ocorre fora de transação.
     *
     * @param nextCollection momento da próxima coleta, ou nulo se o dado for definitivo
     * @throws ProviderQuotaExceededException para que a coleta pare em vez de falhar em cada unidade
     */
    <T> Outcome collect(
            CollectionUnit unit, Supplier<T> fetch, Consumer<T> store, Function<T, Instant> nextCollection) {
        var state = states.findBySourceAndResourceAndResourceKey(unit.source(), unit.resource(), unit.key())
                .orElse(null);
        if (state != null && !state.isDueAt(clock.instant())) {
            return Outcome.SKIPPED;
        }
        if (state == null) {
            state = new CollectionState(unit);
        }
        try {
            T data = fetch.get();
            store.accept(data);
            state.succeed(clock.instant(), nextCollection.apply(data));
            states.save(state);
            return Outcome.COLLECTED;
        } catch (ProviderQuotaExceededException exception) {
            throw exception;
        } catch (ProviderException exception) {
            log.warn("Falha ao coletar {}: {}", unit, exception.getMessage());
            state.fail(clock.instant(), exception.getMessage());
            states.save(state);
            return Outcome.FAILED;
        }
    }
}
