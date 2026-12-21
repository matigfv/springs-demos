package com.matigfv.hexagonal.aplicacion;

import com.matigfv.hexagonal.dominio.Equipo;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@Builder
public class ArmarEquipo {

    private final CatalogoPokemon catalogo;

    public Equipo armar(List<String> nombres) {
        log.info("Armando equipo con {}", nombres);
        return Equipo.builder()
                .pokemones(nombres.stream().map(catalogo::buscar).toList())
                .build();
    }
}
