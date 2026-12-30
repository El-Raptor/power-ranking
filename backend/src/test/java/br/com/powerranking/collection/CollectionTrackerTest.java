package br.com.powerranking.collection;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.powerranking.collection.CollectionTracker.Outcome;
import br.com.powerranking.provider.DataSource;
import br.com.powerranking.provider.ProviderException;
import br.com.powerranking.provider.ProviderQuotaExceededException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

class CollectionTrackerTest {

    private static final Instant NOW = Instant.parse("2026-01-10T12:00:00Z");
    private static final CollectionUnit UNIT =
            new CollectionUnit(DataSource.DEMO, CollectionResource.TEAMS, "1:2024");

    private final CollectionStateRepository states = mock(CollectionStateRepository.class);
    private final CollectionTracker tracker = new CollectionTracker(states, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void collectsWhatWasNeverCollected() {
        assertThat(collect(() -> "dados", null)).isEqualTo(Outcome.COLLECTED);
        verify(states).save(any());
    }

    @Test
    void skipsDefinitiveAndRecentData() {
        given(null);
        assertThat(collect(CollectionTrackerTest::unexpected, null)).isEqualTo(Outcome.SKIPPED);

        given(NOW.plusSeconds(1));
        assertThat(collect(CollectionTrackerTest::unexpected, null)).isEqualTo(Outcome.SKIPPED);
    }

    @Test
    void collectsAgainWhenDue() {
        given(NOW);
        assertThat(collect(() -> "dados", null)).isEqualTo(Outcome.COLLECTED);
    }

    @Test
    void recordsFailuresAndTriesAgainLater() {
        var state = given(NOW);

        assertThat(collect(() -> {
            throw new ProviderException("indisponível");
        }, null)).isEqualTo(Outcome.FAILED);
        assertThat(state.isDueAt(NOW)).isTrue();
    }

    @Test
    void stopsTheCollectionWhenTheQuotaIsOver() {
        assertThatThrownBy(() -> collect(() -> {
            throw new ProviderQuotaExceededException("cota");
        }, null)).isInstanceOf(ProviderQuotaExceededException.class);
        verify(states, never()).save(any());
    }

    private Outcome collect(Supplier<String> fetch, Instant next) {
        return tracker.collect(UNIT, fetch, data -> { }, data -> next);
    }

    private CollectionState given(Instant nextCollection) {
        var state = new CollectionState(UNIT);
        state.succeed(NOW.minusSeconds(60), nextCollection);
        when(states.findBySourceAndResourceAndResourceKey(UNIT.source(), UNIT.resource(), UNIT.key()))
                .thenReturn(Optional.of(state));
        return state;
    }

    private static String unexpected() {
        throw new AssertionError("não deveria consultar a fonte");
    }
}
