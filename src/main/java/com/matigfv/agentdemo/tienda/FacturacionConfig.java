package com.matigfv.agentdemo.tienda;

import java.util.List;
import java.util.Map;

import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.AlterConfigOp;
import org.apache.kafka.clients.admin.ConfigEntry;
import org.apache.kafka.common.config.ConfigResource;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.kafka.autoconfigure.KafkaConfigBuilder;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.config.ShareKafkaListenerContainerFactory;
import org.springframework.kafka.core.DefaultShareConsumerFactory;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.kafka.core.ShareConsumerFactory;
import org.springframework.kafka.listener.ContainerProperties.ShareAckMode;

@Configuration
@Profile("share")
class FacturacionConfig {

    @Bean
    ShareConsumerFactory<String, Pedido> shareConsumerFactory(KafkaProperties kafka) {
        var propiedades = KafkaConfigBuilder.of(kafka).consumer().build();
        propiedades.keySet().removeAll(List.of("auto.offset.reset", "isolation.level"));
        return new DefaultShareConsumerFactory<>(propiedades);
    }

    @Bean
    ShareKafkaListenerContainerFactory<String, Pedido> manualShareFactory(
            ShareConsumerFactory<String, Pedido> consumerFactory) {
        var factory = new ShareKafkaListenerContainerFactory<>(consumerFactory);
        factory.getContainerProperties().setShareAckMode(ShareAckMode.MANUAL);
        return factory;
    }

    @Bean
    ApplicationRunner colaDeFacturasRechazadas(KafkaAdmin kafkaAdmin) {
        return args -> {
            try (var admin = Admin.create(kafkaAdmin.getConfigurationProperties())) {
                var grupo = new ConfigResource(ConfigResource.Type.GROUP, "facturacion");
                var cambios = List.of(
                        set("errors.deadletterqueue.topic.name", "dlq.facturas"),
                        set("errors.deadletterqueue.copy.record.enable", "true"));
                admin.incrementalAlterConfigs(Map.of(grupo, cambios)).all().get();
            }
        };
    }

    private AlterConfigOp set(String clave, String valor) {
        return new AlterConfigOp(new ConfigEntry(clave, valor), AlterConfigOp.OpType.SET);
    }
}
