# Java Concurrency

A hands-on Java 25 guide to concurrency, from platform threads and memory visibility to virtual threads and structured concurrency. Every stable lesson has runnable code and assertion-based tests. The default project has no application dependencies.

## Get started

Install JDK 25 and use the included Maven Wrapper (Maven 3.9.11). The first build requires internet access to download Maven and dependencies.

```bash
./mvnw clean verify
java -cp target/classes com.naiomi.concurrency.threads.ThreadExamples
```

On Windows use `mvnw.cmd clean verify`. Check `java -version` and `./mvnw -version` if the build reports a toolchain mismatch.

Expected output:

```text
Completed tasks: 2
Interrupted: true
Contexts: caller:worker
Daemon: true
```

## Learning guide

| Topic | Main concepts | Lesson |
| --- | --- | --- |
| Threads | Runnable, lifecycle, interruption, ThreadFactory, ThreadLocal, daemon threads | [Thread fundamentals](docs/examples/threads.md) |
| Synchronization | Race conditions, happens-before, synchronized, volatile, locks and deadlock avoidance | [Synchronization](docs/examples/synchronization.md) |
| Atomics | AtomicInteger, LongAdder, AtomicReference, compare-and-set | [Atomic operations](docs/examples/atomics.md) |
| Executors | Callable, Future, scheduling, bounded pools, rejection, fork/join | [Executors](docs/examples/executors.md) |
| Asynchronous tasks | CompletableFuture, composition, recovery, cancellation, parallel streams | [Asynchronous programming](docs/examples/asynchronous.md) |
| Collections | ConcurrentMap, bounded queues, blocking deque, snapshots | [Concurrent collections](docs/examples/collections.md) |
| Coordination | CountDownLatch, CyclicBarrier, Semaphore, Phaser, Exchanger | [Thread coordination](docs/examples/coordination.md) |
| Modern Java | Platform versus virtual threads, thread-per-task executors, ScopedValue, structured concurrency (preview) | [Modern concurrency](docs/examples/modern.md) |
| Enterprise usage | Local order aggregation and downstream concurrency limits | [Enterprise example](docs/examples/enterprise.md) |
| Diagnostics | ThreadMXBean, thread dumps, JFR, optional JMH and JCStress | [Performance and diagnostics](docs/examples/diagnostics.md) |

Use the [decision guide](docs/concurrency-decision-guide.md) to choose an appropriate primitive and the [learning paths](docs/learning-paths.md) to work through the lessons.

## Optional profiles

Structured concurrency is a Java 25 preview API. Only the preview profile enables it:

```bash
./mvnw -Ppreview clean verify
java --enable-preview -cp target/classes com.naiomi.concurrency.structured.StructuredConcurrencyExample
```

JMH benchmarks and JCStress tests are separate opt-in profiles. See [performance and diagnostics](docs/examples/diagnostics.md) for build and run commands. Benchmarks and stress tests are not run as part of the default JUnit suite.

## Testing

```bash
./mvnw clean verify
./mvnw -Dtest=ConcurrencyExamplesTest test
```

The tests assert results, coordinate workers and use bounded timeouts rather than arbitrary sleeps. CI builds the stable and preview variants, runs the stable demos, and packages and lists the optional harnesses. It does not assert numerical benchmark performance.

## License

[MIT License](LICENSE).

The bundled Apache Maven Wrapper files retain their upstream Apache-2.0 licensing.
