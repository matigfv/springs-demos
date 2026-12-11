package com.matigfv.agentdemo.asistente;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.springframework.ai.tool.annotation.Tool;

class Calendario {

    @Tool(description = "Devuelve la fecha de hoy")
    String fechaDeHoy() {
        IO.println("   [herramienta] fechaDeHoy");
        return LocalDate.now().toString();
    }

    @Tool(description = "Cuenta los días que faltan desde hoy hasta una fecha AAAA-MM-DD. El año sale de fechaDeHoy")
    long diasHasta(String fecha) {
        IO.println("   [herramienta] diasHasta: " + fecha);
        return ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(fecha));
    }
}
