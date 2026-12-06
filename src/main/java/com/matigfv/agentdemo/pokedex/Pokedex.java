package com.matigfv.agentdemo.pokedex;

import java.io.IOException;
import java.util.List;

import io.spring.streamsource.Source;
import io.spring.streamsource.task.Producer;
import io.spring.streamsource.task.SourceTask;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

public class Pokedex {

    record Pokemon(String nombre, String tipo) {
    }

    private static final List<Pokemon> POKEDEX = List.of(
            new Pokemon("Charmander", "Fuego"),
            new Pokemon("Geodude", "Roca"),
            new Pokemon("Pikachu", "Electrico"),
            new Pokemon("Onix", "Roca"),
            new Pokemon("Squirtle", "Agua"),
            new Pokemon("Bulbasaur", "Planta"),
            new Pokemon("Psyduck", "Agua"),
            new Pokemon("Eevee", "Normal"));

    public static void main(String[] args) throws IOException, InterruptedException {
        var modo = args.length > 0 ? args[0] : "flux";
        if (modo.equals("source")) {
            conSource();
        } else {
            conFlux();
        }
    }

    static void conFlux() {
        Flux.fromIterable(POKEDEX)
                .doOnNext(pokemon -> IO.println("productor: entrego " + pokemon.nombre()))
                .doFinally(senal -> IO.println("productor: termino"))
                .subscribeOn(Schedulers.boundedElastic())
                .publishOn(Schedulers.boundedElastic(), 2)
                .doOnNext(pokemon -> {
                    IO.println("consumidor: procesa " + pokemon.nombre());
                    dormir(300);
                })
                .takeUntil(pokemon -> pokemon.tipo().equals("Agua"))
                .blockLast();
        IO.println("consumidor: cerrado");
    }

    static void conSource() throws IOException, InterruptedException {
        Producer<Pokemon> productor = sink -> {
            try {
                for (var pokemon : POKEDEX) {
                    sink.send(pokemon);
                    IO.println("productor: entrego " + pokemon.nombre());
                }
            } finally {
                IO.println("productor: termino");
            }
        };

        try (Source<Pokemon> pokedex = SourceTask.fromProducer(productor).capacity(2).start()) {
            while (pokedex.receiveNext()) {
                var pokemon = pokedex.next();
                IO.println("consumidor: procesa " + pokemon.nombre());
                Thread.sleep(300);
                if (pokemon.tipo().equals("Agua")) {
                    break;
                }
            }
        }
        IO.println("consumidor: cerrado");
    }

    private static void dormir(long milisegundos) {
        try {
            Thread.sleep(milisegundos);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
