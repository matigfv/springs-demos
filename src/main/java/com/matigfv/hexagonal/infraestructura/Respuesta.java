package com.matigfv.hexagonal.infraestructura;

import java.util.List;

record Respuesta(String name, List<Casilla> types) {

    record Casilla(Tipo type) {
    }

    record Tipo(String name) {
    }
}
