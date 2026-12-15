package com.matigfv.agentdemo.tienda;

import java.util.Set;

import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.stereotype.Component;

@Component
@Profile("dlt")
class StockConReintentos {

    private static final Set<String> CATALOGO = Set.of("teclado", "monitor", "mouse", "auriculares", "notebook");

    @RetryableTopic(attempts = "3", backOff = @BackOff(delay = 1000))
    @KafkaListener(topics = "pedidos", groupId = "stock")
    void descontar(Pedido pedido) {
        IO.println("[stock] pedido " + pedido.id() + " " + pedido.producto());
        if (!CATALOGO.contains(pedido.producto())) {
            throw new IllegalStateException("Producto fuera del catálogo: " + pedido.producto());
        }
    }

    @DltHandler
    void guardar(Pedido pedido) {
        IO.println("[dlt] pedido " + pedido.id() + " guardado para revisar");
    }
}
