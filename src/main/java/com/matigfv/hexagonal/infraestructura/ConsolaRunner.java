package com.matigfv.hexagonal.infraestructura;

import com.matigfv.hexagonal.aplicacion.ArmarEquipo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@Profile("consola")
@RequiredArgsConstructor
class ConsolaRunner implements ApplicationRunner {

    private final ArmarEquipo armarEquipo;

    @Override
    public void run(ApplicationArguments args) {
        var nombres = args.getNonOptionArgs().isEmpty()
                ? List.of("pikachu", "squirtle", "charmander")
                : args.getNonOptionArgs();
        try {
            armarEquipo.armar(nombres).pokemones()
                    .forEach(p -> log.info("{} ({})", p.nombre(), p.tipo()));
        } catch (IllegalArgumentException e) {
            log.warn(e.getMessage());
        }
    }
}
