# Synchronization and visibility

```bash
java -cp target/classes com.naiomi.concurrency.synchronization.SynchronizationExamples
java -cp target/classes com.naiomi.concurrency.synchronization.DeadlockAvoidance
```

Compile with `./mvnw compile` first. The deliberately split read/write operation yields 1 rather than 2. Although each atomic get and set is thread-safe, their composition is not atomic. The synchronized example returns 100 and protects the increment. The transfer demonstration preserves a total balance of 200.

```mermaid
sequenceDiagram
    participant A as Thread A
    participant B as Thread B
    participant C as Counter
    A->>C: read 0
    B->>C: read 0
    A->>C: write 1
    B->>C: write 1
    Note over C: One increment lost
```

A synchronized method uses its monitor for mutual exclusion and visibility. ReentrantLock offers explicit lock management and must be released in finally. ReentrantReadWriteLock can permit concurrent readers, but measure contention before choosing it. A volatile stop flag provides visibility, not atomic compound updates.

DeadlockAvoidance orders all account locks by an immutable unique ID. Acquiring them consistently prevents cyclic lock ordering in this example. Do not mix unrelated lock orders or hold locks across slow I/O.

**Practical use:** an in-memory balance or cache invariant. Real financial transfers additionally require durable transactional consistency.
