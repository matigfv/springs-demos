package com.matigfv.hexagonal.infraestructura;

import com.matigfv.hexagonal.aplicacion.CatalogoPokemon;
import com.matigfv.hexagonal.dominio.Pokemon;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
@Profile("pokeapi")
class CatalogoPokeApi implements CatalogoPokemon {

    private final RestClient http = RestClient.create("https://pokeapi.co/api/v2");

    @Override
    public Pokemon buscar(String nombre) {
        log.info("Consultando la PokeAPI por {}", nombre);
        try {
            var respuesta = http.get().uri("/pokemon/{nombre}", nombre.toLowerCase())
                    .retrieve().body(Respuesta.class);
            return Pokemon.builder()
                    .nombre(respuesta.name())
                    .tipo(respuesta.types().getFirst().type().name())
                    .build();
        } catch (HttpClientErrorException.NotFound e) {
            throw new IllegalArgumentException("No existe el Pokemon " + nombre);
        }
    }
}
