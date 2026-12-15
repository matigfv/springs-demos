package com.matigfv.agentdemo.tienda;

import java.util.HashMap;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.kafka.autoconfigure.KafkaConfigBuilder;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Profile("streams")
class RegistroRoto {

    private final KafkaProperties kafka;

    RegistroRoto(KafkaProperties kafka) {
        this.kafka = kafka;
    }

    @Scheduled(initialDelayString = "PT10S", fixedDelayString = "P1D")
    void enviar() {
        var config = new HashMap<>(KafkaConfigBuilder.of(kafka).producer().build());
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        try (var productor = new KafkaProducer<String, String>(config)) {
            productor.send(new ProducerRecord<>("pedidos", "roto", "{pedido roto"));
        }
        IO.println("Pedido roto enviado: {pedido roto");
    }
}
