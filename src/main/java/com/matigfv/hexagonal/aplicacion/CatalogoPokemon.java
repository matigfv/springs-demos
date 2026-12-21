package com.matigfv.hexagonal.aplicacion;

import com.matigfv.hexagonal.dominio.Pokemon;

public interface CatalogoPokemon {

    Pokemon buscar(String nombre);
}
