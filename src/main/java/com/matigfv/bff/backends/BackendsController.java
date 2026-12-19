package com.matigfv.bff.backends;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@RestController
@RequestMapping("/api")
class BackendsController {

    private final Set<String> down = ConcurrentHashMap.newKeySet();

    @GetMapping("/products/{id}")
    Product product(@PathVariable long id) throws InterruptedException {
        respondIn(300, "products");
        return new Product(id, "Auriculares", new BigDecimal("89.00"), "AUR-001", "Acme",
                "Depósito 3", new BigDecimal("41.00"), LocalDateTime.of(2026, 1, 15, 10, 30));
    }

    @GetMapping("/stock/{id}")
    Stock stock(@PathVariable long id) throws InterruptedException {
        respondIn(200, "stock");
        return new Stock(id, 12, "Depósito 3", 2);
    }

    @GetMapping("/reviews/{id}")
    Reviews reviews(@PathVariable long id) throws InterruptedException {
        respondIn(500, "reviews");
        return new Reviews(id, 4.8, 230, "moderation-v2");
    }

    @PostMapping("/{service}/toggle")
    String toggle(@PathVariable String service) {
        if (!down.remove(service)) {
            down.add(service);
        }
        var state = service + (down.contains(service) ? " down" : " up");
        log.info("Backend switched: {}", state);
        return state;
    }

    private void respondIn(long millis, String service) throws InterruptedException {
        if (down.contains(service)) {
            log.warn("Backend {} is down, answering 503", service);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, service + " is down");
        }
        log.info("Backend {} called, it takes {} ms", service, millis);
        Thread.sleep(millis);
        log.info("Backend {} answered", service);
    }

    record Product(long id, String name, BigDecimal price, String sku, String supplier,
                   String warehouse, BigDecimal cost, LocalDateTime createdAt) {
    }

    record Stock(long productId, int units, String warehouse, int reserved) {
    }

    record Reviews(long productId, double rating, int count, String moderationModel) {
    }
}
