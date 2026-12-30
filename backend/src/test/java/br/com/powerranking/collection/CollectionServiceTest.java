package br.com.powerranking.collection;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.powerranking.collection.CollectionProperties.CollectionTarget;
import br.com.powerranking.provider.DataSource;
import br.com.powerranking.provider.FootballDataProvider;
import br.com.powerranking.provider.ProviderException;
import br.com.powerranking.provider.ProviderQuotaExceededException;
import br.com.powerranking.provider.ProviderRegistry;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

class CollectionServiceTest {

    private final List<String> executed = new ArrayList<>();
    private final ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);

    @Test
    void finishesEachStepInEveryCompetitionBeforeTheNextOne() {
        collect(step("elencos"), step("partidas"));

        assertThat(executed).containsExactly(
                "elencos 1", "elencos 2", "elencos 3", "partidas 1", "partidas 2", "partidas 3");
        verify(events).publishEvent(any(CollectionFinished.class));
    }

    @Test
    void keepsGoingWithTheOthersWhenOneCompetitionFails() {
        collect(failingAt(2, new ProviderException("fora do ar")), step("partidas"));

        assertThat(executed).containsExactly("partidas 1", "partidas 3");
    }

    @Test
    void stopsTheSourceWhenTheQuotaEndsAndStillRefreshesRankings() {
        collect(failingAt(2, new ProviderQuotaExceededException("esgotada")), step("partidas"));

        assertThat(executed).isEmpty();
        verify(events).publishEvent(any(CollectionFinished.class));
    }

    private void collect(CollectionStep... steps) {
        var registry = mock(ProviderRegistry.class);
        when(registry.find(any())).thenReturn(Optional.of(mock(FootballDataProvider.class)));
        var targets = List.of(target(1), target(2), target(3));
        var properties = new CollectionProperties(false, "", Duration.ofDays(1), targets);
        new CollectionService(registry, List.of(steps), properties, events).collectAll();
    }

    private static CollectionTarget target(long competition) {
        return new CollectionTarget(DataSource.API_FOOTBALL, competition, 2024, "Competição " + competition);
    }

    private CollectionStep step(String name) {
        return (provider, season) -> executed.add(name + " " + season.competitionExternalId());
    }

    private static CollectionStep failingAt(long competition, ProviderException failure) {
        return (provider, season) -> {
            if (season.competitionExternalId() == competition) {
                throw failure;
            }
        };
    }
}
