package com.matigfv.bff.web;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

public interface StockClient {

    @GetExchange("/api/stock/{id}")
    Stock find(@PathVariable long id);

    record Stock(int units) {
    }
}
