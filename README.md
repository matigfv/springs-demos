# spring-ai-agent-demo

A collection of small demos exploring Spring AI Agent and its capabilities.

The `main` branch contains the base project. Each additional demo is available in its own branch, with its corresponding implementation and examples.

## Demos

| Branch | Description |
|---|---|
| [`source-streaming`](https://github.com/matigfv/springs-demos/tree/source-streaming) | Source code for the YouTube video tutorial about source streaming. |

More demos will be added over time.

## Base project

The base project includes a small Pokemon agent with two trainers: one using a local Ollama model and another using Gemini. Both provide their opinions simultaneously through `AgentNodes.parallel`.

### Selection policy

`PokemonAgentConfig` uses `SelectionPolicy.first()`, which keeps the first answer received.

Change it to `SelectionPolicy.all()` to wait for both agents and collect their answers.

## Stack

- Java 21+
- Spring Boot 4.2.0
- Spring AI 2.1.0
- Spring AI Agent 0.8.0 (incubating, the API may change)
- Ollama (local model)
- Gemini (requires an API key)

## Run

Set the `GOOGLE_API_KEY` environment variable (never commit it), start Ollama, then run:

```bash
mvn spring-boot:run
```

`OLLAMA_BASE_URL` and `OLLAMA_MODEL` can be used to override the local defaults.