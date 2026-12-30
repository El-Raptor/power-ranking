package br.com.powerranking.provider.apifootball;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class RequestThrottleTest {

    @Test
    void spacesOutConsecutiveRequests() {
        var throttle = new RequestThrottle(Duration.ofMillis(50));
        long start = System.nanoTime();

        throttle.acquire();
        throttle.acquire();
        throttle.acquire();

        assertThat(Duration.ofNanos(System.nanoTime() - start)).isGreaterThanOrEqualTo(Duration.ofMillis(100));
    }
}
