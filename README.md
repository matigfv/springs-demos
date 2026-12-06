# spring-ai-agent-demo: ChatMemory vs Session API

Source code for the YouTube video about moving from `ChatMemory` to the Session API in Spring AI 2.1.

The same conversation (a customer who says she is allergic to peanuts, orders a pizza, and then asks for a dessert) is run two ways:

- `chatmemory`: `MessageWindowChatMemory` with a window of 4 messages. The allergy falls out of the window, so the waiter recommends the peanut cake.
- `session`: Session API with a compaction. The log keeps everything and the model gets a summary plus the last turn, so the waiter recommends a dessert without peanuts.

No model and no API key are needed: `ModeloFalso` is a fake `ChatModel` that answers "Anotado." and, when asked for a dessert, checks whether the allergy is in the messages it received. The point is what each memory hands to the model, not the model.

## Run

From IntelliJ, one run configuration per mode with `chatmemory` or `session` in Program arguments (SDK 25).

From Maven:

```bash
mvn spring-boot:run "-Dspring-boot.run.main-class=com.matigfv.agentdemo.mozo.Mozo" "-Dspring-boot.run.arguments=chatmemory"
mvn spring-boot:run "-Dspring-boot.run.main-class=com.matigfv.agentdemo.mozo.Mozo" "-Dspring-boot.run.arguments=session"
```

## What to expect

`chatmemory`: the model sees 5 messages and none mentions the allergy, so the answer is "Le recomiendo la torta de maní".

`session`: the model sees the summary ("Ana es alérgica al maní."), the last turn and the question, so the answer is "Torta de frutilla, sin maní". The session log keeps all 11 events.

## Stack

- Java 25 (`IO.println` from JEP 512)
- Spring Boot 4.2.0
- Spring AI 2.1.0 (`spring-ai-client-chat`, `spring-ai-session`, `spring-ai-session-advisor`)

`ChatMemory`, `MessageWindowChatMemory` and `MessageChatMemoryAdvisor` are deprecated in Spring AI 2.1 and will be removed in 3.0.0.
