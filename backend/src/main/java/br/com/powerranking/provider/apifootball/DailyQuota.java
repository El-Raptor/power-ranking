package br.com.powerranking.provider.apifootball;

import br.com.powerranking.provider.ProviderQuotaExceededException;
import java.time.Clock;
import java.time.LocalDate;

/** Acompanha a cota diária informada pela API e preserva uma reserva mínima. */
class DailyQuota {

    private final int reserve;
    private final Clock clock;
    private LocalDate observedOn;
    private int remaining;

    DailyQuota(int reserve, Clock clock) {
        this.reserve = reserve;
        this.clock = clock;
    }

    synchronized void ensureAvailable() {
        boolean knownForToday = LocalDate.now(clock).equals(observedOn);
        if (knownForToday && remaining <= reserve) {
            throw new ProviderQuotaExceededException("Cota diária da API-Football esgotada");
        }
    }

    synchronized void update(int remainingRequests) {
        remaining = remainingRequests;
        observedOn = LocalDate.now(clock);
    }
}
