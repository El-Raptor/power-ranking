package br.com.powerranking.provider.apifootball;

import java.net.URI;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("providers.api-football")
record ApiFootballProperties(
        URI baseUrl,
        String apiKey,
        Duration connectTimeout,
        Duration responseTimeout,
        Duration minRequestInterval,
        int maxPage,
        int dailyReserve,
        int maxRetries,
        Duration retryDelay) {

    /** Não expõe a chave em logs. */
    @Override
    public String toString() {
        return "ApiFootballProperties[baseUrl=%s]".formatted(baseUrl);
    }
}
