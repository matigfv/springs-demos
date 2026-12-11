package com.matigfv.agentdemo.asistente;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.MemoryAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.VectorStoreChatMemoryAdvisor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.vectorstore.VectorStore;

class Asistente {

    static final String INSTRUCCIONES = "Sos un asistente. Respondé en español, en una o dos frases.";

    static ChatClient chat(ChatModel modelo) {
        return ChatClient.builder(modelo)
                .defaultSystem(INSTRUCCIONES)
                .build();
    }

    static ChatClient conMemoria(ChatModel modelo, VectorStore memoria) {
        return ChatClient.builder(modelo)
                .defaultSystem(INSTRUCCIONES)
                .defaultAdvisors(a -> a
                        .advisors(VectorStoreChatMemoryAdvisor.builder(memoria).build())
                        .param(MemoryAdvisor.CONVERSATION_ID, "demo"))
                .build();
    }

    static ChatClient agente(ChatModel modelo, VectorStore memoria) {
        return conMemoria(modelo, memoria)
                .mutate()
                .defaultTools(new Calendario())
                .build();
    }
}
