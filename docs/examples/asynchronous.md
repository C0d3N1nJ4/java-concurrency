# Asynchronous programming

```bash
./mvnw compile
java -cp target/classes com.naiomi.concurrency.asynchronous.AsyncExamples
```

Expected: combined=42, recovered=-1, timeout=-1, cancelled=true, parallel sum=5050.

CompletableFuture combines independent results with thenCombine, handles exceptional completion with exceptionally, and completes a missing response with a fallback after a deadline. The synthetic missing response needs no sleeping worker. The cancellation demo cancels a pending future; CompletableFuture cancellation does not guarantee interruption of an already-running supplier.

The executor is explicit for asynchronous work rather than relying on the common pool. Parallel streams can help sufficiently large CPU-bound, stateless operations; avoid blocking or mutating shared state in stream operations.

**Practical use:** combine independent service calls and translate errors into deliberate fallback results. In production, enforce timeouts at the underlying HTTP or database client as well.
