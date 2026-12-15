package com.matigfv.agentdemo.tienda;

import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Profile("grupos")
class Notificaciones {

    @KafkaListener(id = "notificaciones", topics = "pedidos", groupId = "notificaciones", concurrency = "1")
    void avisar(Pedido pedido) {
        IO.println("[notificaciones] email a " + pedido.cliente());
    }
}
