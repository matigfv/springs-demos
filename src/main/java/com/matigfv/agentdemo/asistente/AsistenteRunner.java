package com.matigfv.agentdemo.asistente;

import java.util.List;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
class AsistenteRunner implements CommandLineRunner {

    private final ChatModel modelo;
    private final EmbeddingModel embeddings;

    AsistenteRunner(ChatModel modelo, EmbeddingModel embeddings) {
        this.modelo = modelo;
        this.embeddings = embeddings;
    }

    @Override
    public void run(String... args) {
        var modo = args.length > 0 ? args[0] : "";
        if (!List.of("chat", "memoria", "agente").contains(modo)) {
            IO.println("Uso: chat | memoria | agente");
            return;
        }
        var memoria = SimpleVectorStore.builder(embeddings).build();
        var asistente = switch (modo) {
            case "chat" -> Asistente.chat(modelo);
            case "memoria" -> Asistente.conMemoria(modelo, memoria);
            default -> Asistente.agente(modelo, memoria);
        };

        IO.println("\nEscribí tu mensaje. Una línea vacía para salir.");
        String mensaje;
        while ((mensaje = IO.readln("\nVos: ")) != null && !mensaje.isBlank()) {
            IO.println("IA:  " + asistente.prompt(mensaje).call().content());
        }
    }
}
