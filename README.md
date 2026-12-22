# spring-ai-agent-demo

A collection of small demos exploring Spring AI Agent and the Spring ecosystem.

This branch holds only this index. Each demo lives in its own branch, with its own code.

## Demos

| Branch | Description |
|---|---|
| [`pokemon-agent`](https://github.com/matigfv/springs-demos/tree/pokemon-agent) | A Pokemon agent with two trainers, one on Ollama and one on Gemini, answering in parallel with `AgentNodes.parallel`. |
| [`source-streaming`](https://github.com/matigfv/springs-demos/tree/source-streaming) | The same streaming problem solved with Reactor (`Flux`) and with `stream-source`. |
| [`chat-memory-session`](https://github.com/matigfv/springs-demos/tree/chat-memory-session) | From `ChatMemory` to the Session API in Spring AI 2.1. |
| [`chat-to-agent`](https://github.com/matigfv/springs-demos/tree/chat-to-agent) | A simple chat that becomes an agent in three steps: chat, memory and tools. |
| [`spring-kafka`](https://github.com/matigfv/springs-demos/tree/spring-kafka) | Spring Kafka: consumer groups, dead letter topics, Kafka Streams and share consumers. |
| [`bff-patron`](https://github.com/matigfv/springs-demos/tree/bff-patron) | Backend For Frontend: one call from the frontend, three calls behind it. |
| [`hexagonal-patron`](https://github.com/matigfv/springs-demos/tree/hexagonal-patron) | Hexagonal architecture (ports and adapters) building a Pokemon team. |

To run a demo, switch to its branch and follow the README there:

```bash
git switch pokemon-agent
```

More demos will be added over time.
