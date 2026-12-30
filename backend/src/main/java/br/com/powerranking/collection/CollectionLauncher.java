package br.com.powerranking.collection;

import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Dispara a coleta em segundo plano e garante que só uma execução ocorra por vez. */
@Component
class CollectionLauncher {

    private static final Logger log = LoggerFactory.getLogger(CollectionLauncher.class);

    private final CollectionService service;
    private final CollectionProperties properties;
    private final TaskExecutor executor;
    private final AtomicBoolean running = new AtomicBoolean();

    CollectionLauncher(
            CollectionService service,
            CollectionProperties properties,
            @Qualifier("applicationTaskExecutor") TaskExecutor executor) {
        this.service = service;
        this.properties = properties;
        this.executor = executor;
    }

    @EventListener(ApplicationReadyEvent.class)
    void onStartup() {
        if (properties.runOnStartup()) {
            launch();
        }
    }

    @Scheduled(cron = "${collection.cron}", zone = "UTC")
    void onSchedule() {
        launch();
    }

    /** @return falso se já houver uma coleta em andamento */
    boolean launch() {
        if (!running.compareAndSet(false, true)) {
            return false;
        }
        try {
            executor.execute(this::run);
            return true;
        } catch (RuntimeException exception) {
            running.set(false);
            throw exception;
        }
    }

    boolean isRunning() {
        return running.get();
    }

    private void run() {
        try {
            service.collectAll();
        } catch (RuntimeException exception) {
            log.error("Erro inesperado na coleta", exception);
        } finally {
            running.set(false);
        }
    }
}
