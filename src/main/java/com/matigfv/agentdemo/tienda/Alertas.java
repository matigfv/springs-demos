package com.matigfv.agentdemo.tienda;

import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Profile("streams")
class Alertas {

    @KafkaListener(topics = "fraude", groupId = "alertas",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    void alertar(String alerta) {
        IO.println("[fraude] " + alerta);
    }

    @KafkaListener(topics = "pedidos-dlq", groupId = "revision",
            properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
    void registroRoto(String registro) {
        IO.println("[streams-dlq] registro roto desviado");
    }
}
