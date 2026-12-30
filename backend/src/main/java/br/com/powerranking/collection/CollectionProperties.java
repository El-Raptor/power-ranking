package br.com.powerranking.collection;

import br.com.powerranking.provider.DataSource;
import br.com.powerranking.provider.SeasonKey;
import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("collection")
record CollectionProperties(
        boolean runOnStartup, String cron, Duration refreshInterval, List<CollectionTarget> targets) {

    /** @param name rótulo exibido no andamento da coleta */
    record CollectionTarget(DataSource source, long competition, int season, String name) {

        SeasonKey seasonKey() {
            return new SeasonKey(competition, season);
        }
    }
}
