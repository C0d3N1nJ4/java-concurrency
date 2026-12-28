# Executors and thread pools

```bash
./mvnw compile
java -cp target/classes com.naiomi.concurrency.executors.ExecutorExamples
```

Expected: callable=42, scheduled=7, saturation rejected=true, fork/join sum=55.

A Callable returns a value or throws. Future.get exposes failures and supports timed waits. The single-thread scheduler runs a one-shot task. The bounded ThreadPoolExecutor rejects work when its one worker and one-element queue are full; the test uses a gate to reproduce saturation without sleeps. The fork/join example recursively splits CPU work.

```mermaid
flowchart LR
    Tasks[Submitted tasks] --> Q[Bounded queue]
    Q --> W[Worker]
    Tasks -. queue full and worker busy .-> R[Reject]
```

Close executors to shut them down. Closing can wait for tasks to finish, so ensure tasks respond to interruption and provide deadlines for external dependencies. A fixed thread pool uses an unbounded queue by default; prefer an explicit capacity and rejection policy when admitting production traffic.

**Practical use:** bounded job processing, delayed work and CPU-bound batch calculations. Do not use ForkJoinPool for blocking network calls without considering its execution model.
