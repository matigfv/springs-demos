package com.matigfv.agentdemo.pokemon;

import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.agent.Agent;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
class PokemonRunner implements CommandLineRunner {

    private final Agent<String, List<Opinion>> agentePokemon;

    @Override
    public void run(String... args) {
        var mensaje = args.length > 0 ? String.join(" ", args) : "Mañana peleo contra un gimnasio de roca";

        var inicio = System.currentTimeMillis();
        var opiniones = agentePokemon.result(mensaje).output();

        opiniones.forEach(o -> log.info("{} recomienda {}: {}", o.entrenador(), o.pokemon(), o.motivo()));
        log.info("Tiempo total: {} ms", System.currentTimeMillis() - inicio);
    }
}
