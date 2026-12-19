package com.matigfv.bff.web.clients;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

import java.math.BigDecimal;

public interface ProductClient {

    @GetExchange("/api/products/{id}")
    Product find(@PathVariable long id);

    record Product(String name, BigDecimal price) {
    }
}
