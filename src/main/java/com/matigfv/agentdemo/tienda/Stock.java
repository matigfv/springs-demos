package com.matigfv.agentdemo.tienda;

import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
@Profile("grupos")
class Stock {

    @KafkaListener(id = "stock", topics = "pedidos", groupId = "stock", concurrency = "3")
    void descontar(Pedido pedido, @Header(KafkaHeaders.RECEIVED_PARTITION) int particion) {
        IO.println("[stock] partición " + particion + " " + Thread.currentThread().getName()
                + " descuenta " + pedido.producto());
    }
}
