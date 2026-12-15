package com.matigfv.agentdemo.tienda;

import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Profile("share")
class FacturasRechazadas {

    @KafkaListener(topics = "dlq.facturas", groupId = "auditoria")
    void guardar(Pedido pedido) {
        IO.println("[dlq.facturas] factura rechazada guardada " + pedido.id());
    }
}
