# Choosing a concurrency primitive

| Problem | Start with | Watch out for |
| --- | --- | --- |
| Run a small independent task | Runnable and Thread | Join before reading results; propagate errors explicitly |
| Run many independent blocking I/O operations | Virtual-thread-per-task executor | Limit scarce downstream resources, not the virtual threads |
| CPU-bound parallel work | Bounded platform pool or ForkJoinPool | Too many threads add scheduling overhead |
| Compose dependent asynchronous results | CompletableFuture | Cancellation does not necessarily interrupt a supplier |
| Protect a compound invariant | synchronized or ReentrantLock | Release locks reliably; use consistent lock order |
| Publish a simple stop flag | volatile | Does not make read-modify-write atomic |
| Increment one shared counter | AtomicInteger/AtomicLong | Contention may justify LongAdder for statistics |
| Write-heavy statistics | LongAdder | sum is not an atomic snapshot during concurrent updates |
| Bound concurrent access to a service | Semaphore | Release only acquired permits; use timeouts |
| Wait for a fixed number of completions | CountDownLatch | One-shot; cannot reset |
| Meet at repeated synchronization points | CyclicBarrier or Phaser | Missing parties can block; define cancellation |
| Hand off work with backpressure | Bounded BlockingQueue | Unbounded queues can consume excessive memory |
| Maintain shared per-key state | ConcurrentHashMap | Use atomic methods such as merge for compound updates |
| Many reads, rare writes | CopyOnWriteArrayList or Set | Each mutation copies the underlying array |
| Pass read-only request context | ScopedValue | Binding lifetime is lexical; it does not make mutable objects immutable |
| Manage related subtasks with fail-fast semantics | StructuredTaskScope (Java 25 preview) | Opt in; cooperating interruption is required |

## Memory model essentials

Visibility, atomicity and ordering are separate properties. The Java Memory Model defines happens-before edges: an unlock precedes a later lock of the same monitor, a volatile write precedes a subsequent read of the same field, Thread.start publishes to the new thread, and successful join observes the terminated thread's actions. Future.get also supplies a task-completion visibility guarantee.

Do not infer correctness from console output order or one passing stress run. Use the synchronization guarantees of the API and test the invariant.

[Java 25 concurrency API](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/package-summary.html)
