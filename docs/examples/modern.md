# Modern Java concurrency

```bash
./mvnw compile
java -cp target/classes com.naiomi.concurrency.virtualthreads.VirtualThreadExamples
java -cp target/classes com.naiomi.concurrency.scopedvalues.ScopedValueExamples
```

Expected: platform/virtual=[false, true], completed virtual tasks=100, random value in [0, 10), request:42, bound after call=false.

Virtual threads are useful for large numbers of concurrent blocking tasks; they do not make CPU calculations faster. Use a virtual-thread-per-task executor rather than pooling virtual threads. Limit downstream resources (connections or API calls) separately with a semaphore. ThreadLocalRandom avoids sharing a random-number generator across threads.

ScopedValue is a final Java 25 API (JEP 506) for a bounded, read-only binding. It is not a guarantee of deep immutability; prefer immutable context objects. The example verifies the binding disappears after the call.

## Optional: structured concurrency

```bash
./mvnw -Ppreview clean verify
java --enable-preview -cp target/classes com.naiomi.concurrency.structured.StructuredConcurrencyExample
```

Expected: Structured result: 42. The Java 25 fifth preview uses StructuredTaskScope.open and a Joiner. Its timeout and failure policy cancel unfinished siblings, and the scope closes when leaving the try block. Tasks must cooperate with interruption. Preview sources and tests are outside the default Maven source tree.

```mermaid
flowchart TB
    Scope[Task scope] --> Left[Subtask A]
    Scope --> Right[Subtask B]
    Left --> Join[Join results or fail]
    Right --> Join
```

**Practical use:** parallel blocking service calls and request-scoped context. Do not assume the preview API will remain source-compatible in later Java releases.

References: [Virtual threads](https://docs.oracle.com/en/java/javase/25/core/virtual-threads.html), [JEP 505](https://openjdk.org/jeps/505), [JEP 506](https://openjdk.org/jeps/506).
