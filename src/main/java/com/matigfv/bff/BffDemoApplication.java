package com.matigfv.bff;

import com.matigfv.bff.web.ProductClient;
import com.matigfv.bff.web.ReviewClient;
import com.matigfv.bff.web.StockClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.service.registry.ImportHttpServices;

@SpringBootApplication
@ImportHttpServices(group = "backends", types = {ProductClient.class, StockClient.class, ReviewClient.class})
public class BffDemoApplication {

    static void main(String[] args) {
        SpringApplication.run(BffDemoApplication.class, args);
    }
}
