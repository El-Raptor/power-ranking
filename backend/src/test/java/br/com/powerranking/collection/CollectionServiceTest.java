package br.com.powerranking.collection;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.powerranking.collection.CollectionProperties.TrackedCompetition;
import br.com.powerranking.provider.DataSource;
import br.com.powerranking.provider.FootballDataProvider;
import br.com.powerranking.provider.ProviderException;
import br.com.powerranking.provider.ProviderQuotaExceededException;
import br.com.powerranking.provider.ProviderRegistry;
import br.com.powerranking.provider.SeasonKey;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

class CollectionServiceTest {

    private final FootballDataProvider provider = mock(FootballDataProvider.class);
    private final List<String> executed = new ArrayList<>();
    private final ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);

    @BeforeEach
    void coverEverySeason() {
        when(provider.covers(any())).thenReturn(true);
    }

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

    @Test
    void neverAsksForSeasonsOutsideThePlan() {
        when(provider.covers(new SeasonKey(2, 2024))).thenReturn(false);

        collect(step("elencos"));

        assertThat(executed).containsExactly("elencos 1", "elencos 3");
    }

    @Test
    void startsWithTheMostRecentSeasons() {
        var targets = properties(competition(1, 2024, 2025), competition(2, 2025, 2026)).targets();

        assertThat(targets).extracting(target -> target.season() + "/" + target.competition())
                .containsExactly("2026/2", "2025/1", "2025/2", "2024/1");
    }

    private void collect(CollectionStep... steps) {
        var registry = mock(ProviderRegistry.class);
        when(registry.find(any())).thenReturn(Optional.of(provider));
        var properties = properties(competition(1, 2024), competition(2, 2024), competition(3, 2024));
        new CollectionService(registry, List.of(steps), properties, events).collectAll();
    }

    private static CollectionProperties properties(TrackedCompetition... competitions) {
        return new CollectionProperties(false, "", Duration.ofDays(1), List.of(competitions));
    }

    private static TrackedCompetition competition(long id, Integer... seasons) {
        return new TrackedCompetition(DataSource.API_FOOTBALL, id, List.of(seasons), "Competição " + id);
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
