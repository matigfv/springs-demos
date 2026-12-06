# spring-ai-agent-demo: stream-source

This branch (`source-streaming`) holds one example, `Pokedex`, that solves the same streaming problem twice: once with Reactor (`Flux`) and once with [stream-source](https://spring.io/blog/2026/12/01/stream-source-announcement), the experimental Spring library for consuming a stream with a plain loop instead of callbacks.

## The scenario

A producer looks up Pokemon one by one. A slow consumer (300 ms each) processes them and leaves at the first Water type. There is no model and no Spring context, so it needs no Ollama and no API key. Both versions must:

- run the producer and the consumer on different threads;
- hold back the producer when the buffer (2 items) is full (backpressure);
- stop the producer when the consumer leaves, even though there are Pokemon left.

## The two versions

- `flux`: `subscribeOn`, `publishOn(..., 2)`, `takeUntil`, `doFinally` and `blockLast`. Threads, buffer and cut-off are each an operator, and the `sleep` needs a helper because a lambda cannot throw `InterruptedException`.
- `source`: a `Producer` that calls `sink.send`, started with `SourceTask.fromProducer(...).capacity(2).start()`, and a `while (source.receiveNext())` loop inside `try-with-resources`. Leaving the loop with `break` closes the `Source`, which cancels the producer.

## What you get

Both print the same behaviour: the producer runs a little ahead, stops when the buffer is full, and prints `productor: termino` as soon as the consumer leaves at Squirtle, without delivering the rest. Same result and same speed; what changes is how the code is written and read. Reactor also has backpressure, so `stream-source` is not faster or more capable here, it is simpler to read.

## Run it

```bash
mvn spring-boot:run -Dspring-boot.run.main-class=com.matigfv.agentdemo.pokedex.Pokedex -Dspring-boot.run.arguments=flux
mvn spring-boot:run -Dspring-boot.run.main-class=com.matigfv.agentdemo.pokedex.Pokedex -Dspring-boot.run.arguments=source
```

It also runs from the IDE with `flux` or `source` as the program argument. `source` runs the producer on a virtual thread by default.

## Stack

- Java 25 (uses `IO.println`)
- stream-source 0.8.0 (experimental, the API may change before 1.0)
- Reactor Core (version managed by Spring Boot 4.2.0)
