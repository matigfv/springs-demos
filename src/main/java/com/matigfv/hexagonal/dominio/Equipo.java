package com.matigfv.hexagonal.dominio;

import lombok.Builder;

import java.util.List;

@Builder
public record Equipo(List<Pokemon> pokemones) {

    public Equipo {
        if (pokemones.size() != 3) {
            throw new IllegalArgumentException("El equipo lleva 3 Pokemon");
        }
        if (pokemones.stream().map(Pokemon::tipo).distinct().count() != 3) {
            throw new IllegalArgumentException("El equipo no puede repetir tipo");
        }
        pokemones = List.copyOf(pokemones);
    }
}
