package com.matigfv.bff;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT, properties = "server.port=8089")
class BffDemoApplicationTests {

    private final RestClient http = RestClient.create("http://localhost:8089");

    @Test
    void pageSurvivesWithoutReviewsButNotWithoutProducts() {
        assertThat(body("/bff/products/1"))
                .contains("Auriculares", "\"stock\":12", "\"count\":230")
                .doesNotContain("supplier", "cost", "warehouse");

        toggle("reviews");
        assertThat(body("/bff/products/1")).contains("Auriculares", "\"reviews\":null");
        toggle("reviews");

        toggle("products");
        assertThat(status("/bff/products/1").value()).isEqualTo(502);
        assertThat(status("/bff/one-by-one/1").value()).isEqualTo(502);
        toggle("products");
    }

    @Test
    void parallelTakesAsLongAsTheSlowestCall() {
        body("/bff/products/1");

        long oneByOne = millis("/bff/one-by-one/1");
        long parallel = millis("/bff/products/1");

        log.info("one by one: {} ms, parallel: {} ms", oneByOne, parallel);
        assertThat(oneByOne).isGreaterThanOrEqualTo(1000);
        assertThat(parallel).isBetween(500L, 800L);
    }

    private String body(String path) {
        return http.get().uri(path).retrieve().body(String.class);
    }

    private HttpStatusCode status(String path) {
        return http.get().uri(path).exchange((request, response) -> response.getStatusCode());
    }

    private void toggle(String service) {
        http.post().uri("/api/{service}/toggle", service).retrieve().toBodilessEntity();
    }

    private long millis(String path) {
        long start = System.nanoTime();
        body(path);
        return (System.nanoTime() - start) / 1_000_000;
    }
}
