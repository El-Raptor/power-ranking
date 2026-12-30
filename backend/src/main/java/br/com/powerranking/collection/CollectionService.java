package br.com.powerranking.collection;

import br.com.powerranking.collection.CollectionProperties.CollectionTarget;
import br.com.powerranking.provider.DataSource;
import br.com.powerranking.provider.FootballDataProvider;
import br.com.powerranking.provider.ProviderException;
import br.com.powerranking.provider.ProviderQuotaExceededException;
import br.com.powerranking.provider.ProviderRegistry;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

/**
 * Executa a coleta das temporadas configuradas. Cada etapa percorre todas elas antes da seguinte, para
 * que a cota diária complete primeiro o que é barato e já produz ranking em todas as competições.
 */
@Service
public class CollectionService {

    private static final Logger log = LoggerFactory.getLogger(CollectionService.class);

    private record Job(FootballDataProvider provider, CollectionTarget target) {
    }

    private final ProviderRegistry providers;
    private final List<CollectionStep> steps;
    private final CollectionProperties properties;
    private final ApplicationEventPublisher events;

    CollectionService(
            ProviderRegistry providers,
            List<CollectionStep> steps,
            CollectionProperties properties,
            ApplicationEventPublisher events) {
        this.providers = providers;
        this.steps = steps;
        this.properties = properties;
        this.events = events;
    }

    public void collectAll() {
        var jobs = enabledJobs();
        log.info("Coleta iniciada: {} temporadas", jobs.size());
        for (var step : steps) {
            jobs = execute(step, jobs);
        }
        log.info("Coleta encerrada");
        events.publishEvent(new CollectionFinished());
    }

    private List<Job> enabledJobs() {
        return properties.targets().stream()
                .flatMap(target -> providers.find(target.source()).stream()
                        .filter(provider -> provider.covers(target.seasonKey()))
                        .map(provider -> new Job(provider, target)))
                .toList();
    }

    /** @return as temporadas que podem seguir para a próxima etapa */
    private List<Job> execute(CollectionStep step, List<Job> jobs) {
        var completed = new ArrayList<Job>();
        var exhausted = EnumSet.noneOf(DataSource.class);
        for (var job : jobs) {
            var source = job.target().source();
            if (exhausted.contains(source)) {
                continue;
            }
            try {
                step.execute(job.provider(), job.target().seasonKey());
                completed.add(job);
            } catch (ProviderQuotaExceededException exception) {
                log.info("Coleta de {} pausada, continua na próxima execução: {}", source, exception.getMessage());
                exhausted.add(source);
            } catch (ProviderException exception) {
                log.warn("Coleta de {} interrompida: {}", job.target().name(), exception.getMessage());
            }
        }
        completed.removeIf(job -> exhausted.contains(job.target().source()));
        return completed;
    }
}
