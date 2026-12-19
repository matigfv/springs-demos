package com.matigfv.bff.web.clients;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

public interface ReviewClient {

    @GetExchange("/api/reviews/{id}")
    Reviews find(@PathVariable long id);

    record Reviews(double rating, int count) {
    }
}
