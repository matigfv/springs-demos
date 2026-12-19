package com.matigfv.bff;

import com.matigfv.bff.web.clients.ProductClient;
import com.matigfv.bff.web.clients.ReviewClient;
import com.matigfv.bff.web.clients.StockClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.service.registry.ImportHttpServices;

@SpringBootApplication
@ImportHttpServices(group = "products", types = ProductClient.class)
@ImportHttpServices(group = "stock", types = StockClient.class)
@ImportHttpServices(group = "reviews", types = ReviewClient.class)
public class BffDemoApplication {

    static void main(String[] args) {
        SpringApplication.run(BffDemoApplication.class, args);
    }
}
