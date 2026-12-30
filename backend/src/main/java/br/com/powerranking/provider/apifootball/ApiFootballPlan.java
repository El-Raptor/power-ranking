package br.com.powerranking.provider.apifootball;

import java.time.Duration;

/** Limites de cada plano. A cota diária não entra aqui porque a API a informa em cada resposta. */
enum ApiFootballPlan {
    /** 10 requisições por minuto, 3 páginas por consulta e temporadas de 2022 a 2024. */
    FREE(Duration.ofMillis(6500), 3, 2022, 2024),
    /** Ritmo abaixo do limite do menor plano pago, de 300 requisições por minuto. */
    PAID(Duration.ofMillis(250), Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE);

    private final Duration requestInterval;
    private final int maxPage;
    private final int firstSeason;
    private final int lastSeason;

    ApiFootballPlan(Duration requestInterval, int maxPage, int firstSeason, int lastSeason) {
        this.requestInterval = requestInterval;
        this.maxPage = maxPage;
        this.firstSeason = firstSeason;
        this.lastSeason = lastSeason;
    }

    Duration requestInterval() {
        return requestInterval;
    }

    int maxPage() {
        return maxPage;
    }

    boolean covers(int season) {
        return season >= firstSeason && season <= lastSeason;
    }
}
