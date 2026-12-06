package com.matigfv.agentdemo.mozo;

import java.util.List;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

class ModeloFalso implements ChatModel {

    private List<Message> vistos = List.of();

    @Override
    public ChatResponse call(Prompt prompt) {
        List<Message> mensajes = prompt.getInstructions();
        if (mensajes.getFirst().getText().startsWith("You are a conversation summarizer")) {
            return respuesta(contiene(mensajes, "alérgica") ? "Ana es alérgica al maní." : "Sin datos.");
        }
        vistos = mensajes;
        if (!ultimo(mensajes).contains("postre")) {
            return respuesta("Anotado.");
        }
        return respuesta(contiene(mensajes, "maní")
                ? "Torta de frutilla, sin maní"
                : "Le recomiendo la torta de maní");
    }

    List<Message> vistos() {
        return vistos;
    }

    private static String ultimo(List<Message> mensajes) {
        return mensajes.get(mensajes.size() - 1).getText();
    }

    private static boolean contiene(List<Message> mensajes, String texto) {
        return mensajes.stream().anyMatch(m -> m.getText().contains(texto));
    }

    private static ChatResponse respuesta(String texto) {
        return new ChatResponse(List.of(new Generation(new AssistantMessage(texto))));
    }
}
