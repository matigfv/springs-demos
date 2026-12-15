package com.matigfv.agentdemo.tienda;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
class Topicos {

    @Bean
    NewTopic topicoPedidos() {
        return TopicBuilder.name("pedidos").partitions(3).build();
    }

    @Bean
    NewTopic topicoFraude() {
        return TopicBuilder.name("fraude").build();
    }

    @Bean
    NewTopic topicoPedidosDlq() {
        return TopicBuilder.name("pedidos-dlq").build();
    }

    @Bean
    NewTopic topicoFacturasDlq() {
        return TopicBuilder.name("dlq.facturas")
                .config("errors.deadletterqueue.group.enable", "true")
                .build();
    }
}
