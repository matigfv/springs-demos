package com.matigfv.hexagonal.infraestructura;

import com.matigfv.hexagonal.aplicacion.CatalogoPokemon;
import com.matigfv.hexagonal.dominio.Pokemon;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@Profile("!pokeapi")
class CatalogoEnMemoria implements CatalogoPokemon {

    private static final Map<String, String> TIPOS = Map.of(
            "pikachu", "electric",
            "squirtle", "water",
            "charmander", "fire",
            "charizard", "fire",
            "bulbasaur", "grass",
            "gengar", "ghost",
            "onix", "rock",
            "eevee", "normal",
            "dragonite", "dragon");

    @Override
    public Pokemon buscar(String nombre) {
        log.info("Buscando {} en memoria", nombre);
        var clave = nombre.toLowerCase();
        var tipo = TIPOS.get(clave);
        if (tipo == null) {
            throw new IllegalArgumentException("No existe el Pokemon " + nombre);
        }
        return Pokemon.builder().nombre(clave).tipo(tipo).build();
    }
}
