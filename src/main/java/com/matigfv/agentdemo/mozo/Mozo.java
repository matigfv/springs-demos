package com.matigfv.agentdemo.mozo;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.ChatModelSummarizer;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;

public class Mozo {

    private static final List<String> PEDIDOS = List.of(
            "Soy alérgica al maní",
            "Quiero una pizza",
            "Con extra queso",
            "¿Qué postre me recomendás?");

    public static void main(String[] args) {
        var modelo = new ModeloFalso();
        switch (args.length > 0 ? args[0] : "") {
            case "chatmemory" -> conChatMemory(modelo);
            case "session" -> conSession(modelo);
            default -> IO.println("Uso: chatmemory | session");
        }
    }

    static void conChatMemory(ModeloFalso modelo) {
        ChatMemory memoria = MessageWindowChatMemory.builder().maxMessages(4).build();

        ChatClient cliente = ChatClient.builder(modelo)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(memoria).build())
                .build();

        for (String pedido : PEDIDOS) {
            IO.println("Ana: " + pedido);
            String respuesta = cliente.prompt()
                    .user(pedido)
                    .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, "ana"))
                    .call()
                    .content();
            IO.println("Mozo: " + respuesta);
        }

        mostrarLoQueVioElModelo(modelo);
    }

    static void conSession(ModeloFalso modelo) {
        SessionService sesiones = DefaultSessionService.builder()
                .sessionRepository(InMemorySessionRepository.builder().build())
                .build();

        ChatClient cliente = ChatClient.builder(modelo)
                .defaultAdvisors(SessionAdvisors.builder(sesiones)
                        .compaction(new TurnCountTrigger(2),
                                WindowCompactionStrategy.builder()
                                        .lastTurns(1)
                                        .summarizer(ChatModelSummarizer.builder(modelo).build())
                                        .build())
                        .build())
                .build();

        for (String pedido : PEDIDOS) {
            IO.println("Ana: " + pedido);
            String respuesta = cliente.prompt()
                    .user(pedido)
                    .advisors(SessionAdvisors.session("ana"))
                    .call()
                    .content();
            IO.println("Mozo: " + respuesta);
        }

        mostrarLoQueVioElModelo(modelo);
        IO.println("Registro de la sesión: " + sesiones.getEvents("ana").size() + " eventos");
    }

    private static void mostrarLoQueVioElModelo(ModeloFalso modelo) {
        IO.println();
        IO.println("El modelo vio " + modelo.vistos().size() + " mensajes en la última pregunta:");
        modelo.vistos().forEach(m -> IO.println("  " + m.getMessageType() + ": " + m.getText()));
    }
}
