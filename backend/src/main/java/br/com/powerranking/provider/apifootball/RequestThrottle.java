package br.com.powerranking.provider.apifootball;

import br.com.powerranking.provider.ProviderException;
import java.time.Duration;

/** Garante um intervalo mínimo entre requisições consecutivas. */
class RequestThrottle {

    private final long intervalNanos;
    private long nextSlot = System.nanoTime();

    RequestThrottle(Duration interval) {
        this.intervalNanos = interval.toNanos();
    }

    synchronized void acquire() {
        long wait = nextSlot - System.nanoTime();
        if (wait > 0) {
            sleep(wait);
        }
        nextSlot = System.nanoTime() + intervalNanos;
    }

    private static void sleep(long nanos) {
        try {
            Thread.sleep(Duration.ofNanos(nanos));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ProviderException("Coleta interrompida", exception);
        }
    }
}
