package com.matigfv.bff.web;

import com.matigfv.bff.shared.exception.BackendUnavailableException;
import com.matigfv.bff.web.clients.ProductClient;
import com.matigfv.bff.web.clients.ReviewClient;
import com.matigfv.bff.web.clients.StockClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;

@Slf4j
@RestController
@RequestMapping("/bff")
@RequiredArgsConstructor
class BffController {

    private final ProductClient products;
    private final StockClient stocks;
    private final ReviewClient reviews;

    @GetMapping("/one-by-one/{id}")
    ProductPage oneByOne(@PathVariable long id) {
        log.info("BFF one by one: building the page for product {}", id);
        var start = System.nanoTime();
        var page = ProductPage.of(products.find(id), stocks.find(id), findReviews(id));
        log.info("BFF one by one: page ready in {} ms", since(start));
        return page;
    }

    @GetMapping("/products/{id}")
    ProductPage parallel(@PathVariable long id) throws InterruptedException, ExecutionException {
        log.info("BFF parallel: building the page for product {}", id);
        var start = System.nanoTime();
        ProductPage page;
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var product = executor.submit(() -> products.find(id));
            var stock = executor.submit(() -> stocks.find(id));
            var review = executor.submit(() -> findReviews(id));
            page = ProductPage.of(product.get(), stock.get(), review.get());
        }
        log.info("BFF parallel: page ready in {} ms", since(start));
        return page;
    }

    private static long since(long start) {
        return (System.nanoTime() - start) / 1_000_000;
    }

    private ReviewClient.Reviews findReviews(long id) {
        try {
            return reviews.find(id);
        } catch (BackendUnavailableException e) {
            log.info("BFF: reviews unavailable, the page goes without them");
            return null;
        }
    }
}
