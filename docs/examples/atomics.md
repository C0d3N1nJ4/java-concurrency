# Atomic operations

```bash
./mvnw compile
java -cp target/classes com.naiomi.concurrency.atomic.AtomicExamples
```

Expected: atomic=100, adder=100, and CAS=true.

AtomicInteger performs read-modify-write increments atomically. LongAdder spreads contention across internal cells; its sum is accurate after the tasks complete, but is not an atomic snapshot while writers are active. AtomicReference.compareAndSet performs a reference-identity comparison. The lesson uses enum constants to express state transitions without an equality ambiguity.

**Practical use:** counters for metrics and one-way state transitions. Use a lock for invariants spanning multiple fields. Choose between counter implementations using the optional [JMH benchmark](diagnostics.md), not a single stopwatch timing.
