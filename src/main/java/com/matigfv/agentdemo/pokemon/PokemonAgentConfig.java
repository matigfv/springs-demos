package com.matigfv.agentdemo.pokemon;

import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.SelectionPolicy;
import org.springframework.ai.agent.graph.GraphAgent;
import org.springframework.ai.agent.graph.builtins.AgentNodes;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.graph.Graph;
import org.springframework.ai.graph.Node;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
class PokemonAgentConfig {

    @Bean
    Agent<String, List<Opinion>> agentePokemon(@Qualifier("ollamaChatModel") ChatModel ollama,
            @Qualifier("googleGenAiChatModel") ChatModel gemini) {
        return agente(List.of(entrenador("Ollama", ollama), entrenador("Gemini", gemini)),
                SelectionPolicy.first());
    }

    private static Node<String, Opinion> entrenador(String nombre, ChatModel modelo) {
        var cliente = ChatClient.builder(modelo)
                .defaultSystem("Sos un entrenador Pokémon. Recomendá un solo Pokémon contra el rival "
                        + "que menciona el usuario y explicá el motivo en una frase corta.")
                .build();

        return Node.builder(nombre)
                .inputType(String.class)
                .outputType(Opinion.class)
                .action(mensaje -> {
                    var inicio = System.currentTimeMillis();
                    log.info("{} está pensando...", nombre);
                    var recomendacion = cliente.prompt().user(mensaje).call().entity(Recomendacion.class);
                    log.info("{} respondió en {} ms", nombre, System.currentTimeMillis() - inicio);
                    return new Opinion(nombre, recomendacion.pokemon(), recomendacion.motivo());
                })
                .build();
    }

    static Agent<String, List<Opinion>> agente(List<Node<String, Opinion>> entrenadores,
            SelectionPolicy<Opinion> politica) {
        var consejo = AgentNodes.parallel("consejo", entrenadores, politica);

        return GraphAgent.builder(Graph.sequence(consejo).build())
                .build();
    }
}
