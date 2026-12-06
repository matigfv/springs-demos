# spring-ai-agent-demo

A small Pokemon agent built with Spring AI Agent: two trainers, a local Ollama model and Gemini, give their opinion at the same time through `AgentNodes.parallel`.

## Selection policy

`PokemonAgentConfig` uses `SelectionPolicy.first()`, which keeps the first answer. Change it to `SelectionPolicy.all()` to wait for both.

## Stack

- Java 17+
- Spring Boot 4.2.0
- Spring AI 2.1.0
- Spring AI Agent 0.8.0 (incubating, the API may change)
- Ollama (local model)
- Gemini, with an API key

## Run

Set the `GOOGLE_API_KEY` environment variable (never commit it), start Ollama, then:

```bash
mvn spring-boot:run
```

`OLLAMA_BASE_URL` and `OLLAMA_MODEL` override the local defaults.
