package com.matigfv.agentdemo.asistente;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import reactor.core.publisher.Flux;

import static org.assertj.core.api.Assertions.assertThat;

class AsistenteTest {

    private final List<String> enviado = new ArrayList<>();

    private final ChatModel modelo = new ChatModel() {
        @Override
        public ChatResponse call(Prompt prompt) {
            enviado.add(prompt.getContents());
            if (prompt.getInstructions().getLast() instanceof ToolResponseMessage resultado) {
                return texto("Hoy es " + resultado.getResponses().getFirst().responseData());
            }
            var hayHerramientas = prompt.getOptions() instanceof ToolCallingChatOptions opciones
                    && opciones.getToolCallbacks() != null && !opciones.getToolCallbacks().isEmpty();
            if (!hayHerramientas) {
                return texto("ok");
            }
            var llamada = new AssistantMessage.ToolCall("1", "function", "fechaDeHoy", "{}");
            return new ChatResponse(List.of(new Generation(
                    AssistantMessage.builder().content("").toolCalls(List.of(llamada)).build())));
        }

        @Override
        public ChatOptions getOptions() {
            return ToolCallingChatOptions.builder().build();
        }

        @Override
        public Flux<ChatResponse> stream(Prompt prompt) {
            return Flux.just(call(prompt));
        }

        private ChatResponse texto(String texto) {
            return new ChatResponse(List.of(new Generation(new AssistantMessage(texto))));
        }
    };

    private final EmbeddingModel embeddings = new EmbeddingModel() {
        @Override
        public EmbeddingResponse call(EmbeddingRequest pedido) {
            return new EmbeddingResponse(IntStream.range(0, pedido.getInstructions().size())
                    .mapToObj(i -> new Embedding(new float[] {1f}, i))
                    .toList());
        }

        @Override
        public float[] embed(Document documento) {
            return new float[] {1f};
        }
    };

    @Test
    void elCalendarioCuentaLosDiasQueFaltan() {
        var enDiecisieteDias = LocalDate.now().plusDays(17).toString();

        assertThat(new Calendario().diasHasta(enDiecisieteDias)).isEqualTo(17);
    }

    @Test
    void elChatNoRecuerda() {
        var chat = Asistente.chat(modelo);

        chat.prompt("Me llamo Ana").call().content();
        chat.prompt("¿Cómo me llamo?").call().content();

        assertThat(enviado.getLast()).doesNotContain("Me llamo Ana");
    }

    @Test
    void conMemoriaElMensajeAnteriorVuelveAlModelo() {
        var chat = Asistente.conMemoria(modelo, SimpleVectorStore.builder(embeddings).build());

        chat.prompt("Me llamo Ana").call().content();
        chat.prompt("¿Cómo me llamo?").call().content();

        assertThat(enviado.getLast()).contains("Me llamo Ana");
    }

    @Test
    void elAgenteUsaLaHerramientaYRecuerda() {
        var agente = Asistente.agente(modelo, SimpleVectorStore.builder(embeddings).build());

        assertThat(agente.prompt("Me llamo Ana. ¿Qué día es hoy?").call().content())
                .contains(LocalDate.now().toString());
        agente.prompt("¿Cómo me llamo?").call().content();

        assertThat(enviado).anySatisfy(prompt -> assertThat(prompt).contains("¿Cómo me llamo?", "Me llamo Ana"));
    }
}
