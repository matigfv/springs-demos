package com.matigfv.hexagonal.infraestructura;

import com.matigfv.hexagonal.aplicacion.ArmarEquipo;
import com.matigfv.hexagonal.dominio.Equipo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
class EquipoController {

    private final ArmarEquipo armarEquipo;

    @GetMapping("/equipo")
    Equipo armar(@RequestParam List<String> nombres) {
        return armarEquipo.armar(nombres);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    String invalido(IllegalArgumentException e) {
        return e.getMessage();
    }
}
