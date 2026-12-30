package br.com.powerranking.provider.apifootball;

import br.com.powerranking.provider.FootballDataProvider;
import io.netty.channel.ChannelOption;
import java.time.Clock;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

/** Registra a API-Football somente quando há uma chave configurada. */
@Configuration
@ConditionalOnExpression("!'${providers.api-football.api-key:}'.isBlank()")
class ApiFootballConfig {

    @Bean
    FootballDataProvider apiFootballProvider(
            WebClient.Builder builder, ApiFootballProperties properties, Clock clock) {
        var httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, (int) properties.connectTimeout().toMillis())
                .responseTimeout(properties.responseTimeout());
        var webClient = builder
                .baseUrl(properties.baseUrl().toString())
                .defaultHeader("x-apisports-key", properties.apiKey())
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
        var client = new ApiFootballClient(
                webClient,
                new RequestThrottle(properties.plan().requestInterval()),
                new DailyQuota(properties.dailyReserve(), clock),
                properties);
        return new ApiFootballProvider(client, new ApiFootballMapper());
    }
}
