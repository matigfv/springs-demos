# spring-ai-agent-demo

A collection of small demos exploring Spring AI Agent and its capabilities.

The `main` branch contains the base project. Each additional demo is available in its own branch, with its corresponding implementation and examples.

## Demos

| Branch | Description |
|---|---|
| [`source-streaming`](https://github.com/matigfv/springs-demos/tree/source-streaming) | Source code for the YouTube video tutorial about source streaming. |
| [`spring-kafka`](https://github.com/matigfv/springs-demos/tree/spring-kafka) | Source code for the YouTube video tutorial about Spring Kafka, Kafka Streams, dead letter queues and share consumers. |

More demos will be added over time.

## How to run the `spring-kafka` demo

An online store publishes orders to Kafka. Each section of the video is a Spring profile. The Kafka broker (`apache/kafka:4.4.0`) starts automatically from `compose.yaml` through Spring Boot Docker Compose support, so Docker must be running. The container is removed when the application stops, which resets all topics and offsets.

| Profile | What it shows |
|---|---|
| `grupos` | Consumer groups: `stock` splits the 3 partitions across 3 threads and `notificaciones` receives every order. |
| `dlt` | `@RetryableTopic` with retries and a dead letter topic for orders with an unknown product. |
| `streams` | Kafka Streams fraud detection with a 1-minute window, plus a dead letter queue for corrupt records. |
| `share` | Share consumers (Kafka as a queue) with 10 workers on 3 partitions and a share group dead letter queue. |

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=grupos
```

In IntelliJ, set the profile in "Active profiles" of the run configuration. Java 25 is required.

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