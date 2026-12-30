package br.com.powerranking.collection;

import br.com.powerranking.provider.DataSource;
import br.com.powerranking.provider.SeasonKey;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("collection")
record CollectionProperties(
        boolean runOnStartup, String cron, Duration refreshInterval, List<TrackedCompetition> competitions) {

    /** @param name rótulo exibido no andamento da coleta */
    record TrackedCompetition(DataSource source, long id, List<Integer> seasons, String name) {
    }

    record CollectionTarget(DataSource source, long competition, int season, String name) {

        SeasonKey seasonKey() {
            return new SeasonKey(competition, season);
        }
    }

    /** Uma entrada por competição e ano: os anos mais recentes primeiro, na ordem configurada. */
    List<CollectionTarget> targets() {
        return competitions.stream()
                .flatMap(competition -> competition.seasons().stream()
                        .map(season -> new CollectionTarget(
                                competition.source(), competition.id(), season, competition.name())))
                .sorted(Comparator.comparingInt(CollectionTarget::season).reversed())
                .toList();
    }
}
