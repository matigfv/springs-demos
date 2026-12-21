package com.matigfv.hexagonal.dominio;

import lombok.Builder;

@Builder
public record Pokemon(String nombre, String tipo) {
}
