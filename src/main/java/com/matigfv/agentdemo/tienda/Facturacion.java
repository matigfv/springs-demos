package com.matigfv.agentdemo.tienda;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.ShareAcknowledgment;
import org.springframework.stereotype.Component;

@Component
@Profile("share")
class Facturacion {

    @KafkaListener(id = "factura", topics = "pedidos", groupId = "facturacion",
            containerFactory = "manualShareFactory", concurrency = "10")
    void facturar(ConsumerRecord<String, Pedido> record, ShareAcknowledgment ack) throws InterruptedException {
        var pedido = record.value();
        IO.println("[factura] worker " + Thread.currentThread().getName() + " genera PDF de " + pedido.id());
        Thread.sleep(800);

        if (pedido.total() <= 0) {
            ack.reject();
            IO.println("[factura] pedido " + pedido.id() + " rechazado");
        } else if (primeraEntrega(record) && pedido.producto().equals("notebook")) {
            ack.release();
            IO.println("[factura] pedido " + pedido.id() + " liberado, otro worker lo reintenta");
        } else {
            ack.acknowledge();
        }
    }

    private boolean primeraEntrega(ConsumerRecord<String, Pedido> record) {
        return record.deliveryCount().orElse((short) 1) == 1;
    }
}
