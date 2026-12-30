package br.com.powerranking.provider.apifootball;

import br.com.powerranking.provider.ProviderException;
import br.com.powerranking.provider.ProviderQuotaExceededException;
import br.com.powerranking.provider.apifootball.ApiFootballDtos.Envelope;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.retry.RetryException;
import org.springframework.core.retry.RetryPolicy;
import org.springframework.core.retry.RetryTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

/**
 * Transporte HTTP da API-Football: respeita limites, repete falhas recuperáveis e traduz erros.
 * A API também informa erros dentro de respostas 200, no campo {@code errors}.
 */
class ApiFootballClient {

    private static final Logger log = LoggerFactory.getLogger(ApiFootballClient.class);
    private static final String DAILY_REMAINING_HEADER = "x-ratelimit-requests-remaining";
    private static final int TOO_MANY_REQUESTS = 429;

    private final WebClient webClient;
    private final RequestThrottle throttle;
    private final DailyQuota quota;
    private final RetryTemplate retry;
    private final ApiFootballPlan plan;

    ApiFootballClient(
            WebClient webClient, RequestThrottle throttle, DailyQuota quota, ApiFootballProperties properties) {
        this.webClient = webClient;
        this.throttle = throttle;
        this.quota = quota;
        this.plan = properties.plan();
        this.retry = new RetryTemplate(RetryPolicy.builder()
                .includes(TransientProviderException.class)
                .maxRetries(properties.maxRetries())
                .delay(properties.retryDelay())
                .multiplier(2)
                .build());
    }

    ApiFootballPlan plan() {
        return plan;
    }

    <T> Envelope<T> get(
            String path, Map<String, ?> parameters, ParameterizedTypeReference<Envelope<T>> responseType) {
        try {
            return retry.execute(() -> request(path, parameters, responseType));
        } catch (RetryException exception) {
            if (exception.getCause() instanceof ProviderException providerException) {
                throw providerException;
            }
            throw new ProviderException("Falha ao consultar " + path, exception);
        }
    }

    private <T> Envelope<T> request(
            String path, Map<String, ?> parameters, ParameterizedTypeReference<Envelope<T>> responseType) {
        quota.ensureAvailable();
        throttle.acquire();
        log.info("API-Football GET {} {}", path, parameters);

        ResponseEntity<Envelope<T>> response = exchange(path, parameters, responseType);
        updateQuota(response.getHeaders());
        Envelope<T> body = response.getBody();
        if (body == null || body.response() == null) {
            throw new ProviderException("Resposta vazia da API-Football em " + path);
        }
        rejectReportedErrors(path, body);
        return body;
    }

    private <T> ResponseEntity<Envelope<T>> exchange(
            String path, Map<String, ?> parameters, ParameterizedTypeReference<Envelope<T>> responseType) {
        try {
            return webClient.get()
                    .uri(builder -> {
                        builder.path(path);
                        parameters.forEach((name, value) -> builder.queryParam(name, value));
                        return builder.build();
                    })
                    .retrieve()
                    .toEntity(responseType)
                    .block();
        } catch (WebClientResponseException exception) {
            throw translate(path, exception.getStatusCode());
        } catch (WebClientRequestException exception) {
            throw new TransientProviderException("Falha de rede em " + path, exception);
        } catch (WebClientException exception) {
            throw new ProviderException("Falha ao consultar " + path, exception);
        }
    }

    private static ProviderException translate(String path, HttpStatusCode status) {
        var message = "API-Football respondeu %d em %s".formatted(status.value(), path);
        boolean recoverable = status.is5xxServerError() || status.value() == TOO_MANY_REQUESTS;
        return recoverable ? new TransientProviderException(message) : new ProviderException(message);
    }

    private void updateQuota(HttpHeaders headers) {
        var remaining = headers.getFirst(DAILY_REMAINING_HEADER);
        if (remaining != null) {
            quota.update(Integer.parseInt(remaining));
        }
    }

    private static void rejectReportedErrors(String path, Envelope<?> body) {
        var errors = body.errors();
        if (errors == null || errors.isEmpty()) {
            return;
        }
        if (errors.has("requests")) {
            throw new ProviderQuotaExceededException("Cota diária da API-Football esgotada");
        }
        if (errors.has("rateLimit")) {
            throw new TransientProviderException("Limite de requisições por minuto atingido");
        }
        throw new ProviderException("API-Football recusou %s: %s".formatted(path, errors));
    }
}
