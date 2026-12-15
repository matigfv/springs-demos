package com.matigfv.agentdemo.tienda;

import java.time.Duration;

import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Grouped;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Produced;
import org.apache.kafka.streams.kstream.TimeWindows;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.support.serializer.JacksonJsonSerde;

@Configuration
@EnableKafkaStreams
@Profile("streams")
class Fraude {

    @Bean
    KStream<String, Pedido> deteccion(StreamsBuilder builder) {
        var pedidoSerde = new JacksonJsonSerde<>(Pedido.class);
        KStream<String, Pedido> pedidos = builder.stream("pedidos", Consumed.with(Serdes.String(), pedidoSerde));

        pedidos.selectKey((cliente, pedido) -> pedido.tarjeta())
                .groupByKey(Grouped.with(Serdes.String(), pedidoSerde))
                .windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofMinutes(1)))
                .count()
                .filter((ventana, cantidad) -> cantidad > 3)
                .toStream()
                .map((ventana, cantidad) -> KeyValue.pair(ventana.key(),
                        "tarjeta " + ventana.key() + ": " + cantidad + " pedidos en 1 minuto"))
                .to("fraude", Produced.with(Serdes.String(), Serdes.String()));

        return pedidos;
    }
}
