# De chatbot a agente

Un chat simple que se convierte en agente con Spring AI 2.1.0, en tres pasos.

| Argumento | Qué agrega | Qué se ve |
|---|---|---|
| `chat` | Un `ChatClient` y nada más | No recuerda tu nombre ni sabe qué día es |
| `memoria` | `VectorStoreChatMemoryAdvisor` | Recuerda lo que le dijiste, pero sigue siendo un chat |
| `agente` | `.defaultTools(new Calendario())` | Pide la fecha y cuenta los días: ya es un agente |

## Cómo correrlo

Necesita Java 25 y [Ollama](https://ollama.com) con `gemma4:12b` (se puede cambiar con `OLLAMA_MODEL`) y `nomic-embed-text`.

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=agente
```

Escribí los mensajes en la consola; una línea vacía para salir. La memoria vive en el proceso y se pierde al cerrarlo.
