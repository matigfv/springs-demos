package com.matigfv.hexagonal;

import com.matigfv.hexagonal.aplicacion.ArmarEquipo;
import com.matigfv.hexagonal.aplicacion.CatalogoPokemon;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class HexagonalDemoApplication {

    static void main(String[] args) {
        SpringApplication.run(HexagonalDemoApplication.class, args);
    }

    @Bean
    ArmarEquipo armarEquipo(CatalogoPokemon catalogo) {
        return ArmarEquipo.builder().catalogo(catalogo).build();
    }
}
