package com.matigfv.agentdemo.tienda;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class Tienda {

    private static final List<String> CLIENTES = List.of("ana", "bruno", "carla", "diego", "eva");
    private static final Map<String, Double> PRECIOS = Map.of(
            "teclado", 45.0, "monitor", 220.0, "mouse", 25.0, "auriculares", 80.0, "notebook", 900.0);
    private static final List<String> PRODUCTOS = List.copyOf(PRECIOS.keySet());
    private static final String TARJETA_ROBADA = "4111-XXXX";

    private final KafkaTemplate<String, Pedido> kafka;
    private final Environment entorno;
    private final AtomicInteger numero = new AtomicInteger();

    Tienda(KafkaTemplate<String, Pedido> kafka, Environment entorno) {
        this.kafka = kafka;
        this.entorno = entorno;
    }

    @Scheduled(fixedRate = 500)
    void pedidoNormal() {
        var azar = ThreadLocalRandom.current();
        var cliente = CLIENTES.get(azar.nextInt(CLIENTES.size()));
        var tarjeta = "4000-" + azar.nextInt(1000, 10000);
        enviar(pedido(cliente, tarjeta, producto()));
    }

    @Scheduled(initialDelay = 5000, fixedRate = 20000)
    void rafagaFraudulenta() {
        if (!perfil("streams")) {
            return;
        }
        for (int i = 0; i < 5; i++) {
            enviar(pedido("diego", TARJETA_ROBADA, "notebook"));
        }
    }

    private String producto() {
        var azar = ThreadLocalRandom.current();
        if (perfil("dlt") && azar.nextInt(8) == 0) {
            return "producto-inexistente";
        }
        return PRODUCTOS.get(azar.nextInt(PRODUCTOS.size()));
    }

    private Pedido pedido(String cliente, String tarjeta, String producto) {
        var azar = ThreadLocalRandom.current();
        int cantidad = azar.nextInt(1, 4);
        double total = perfil("share") && azar.nextInt(6) == 0
                ? 0
                : cantidad * PRECIOS.getOrDefault(producto, 10.0);
        return new Pedido("P" + numero.incrementAndGet(), cliente, tarjeta, producto, cantidad, total);
    }

    private void enviar(Pedido pedido) {
        kafka.send("pedidos", pedido.cliente(), pedido);
        IO.println("Pedido " + pedido.id() + " de " + pedido.cliente() + " → " + pedido.producto());
    }

    private boolean perfil(String nombre) {
        return entorno.acceptsProfiles(Profiles.of(nombre));
    }
}
