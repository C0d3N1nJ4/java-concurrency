# Coordination primitives

```bash
./mvnw compile
java -cp target/classes com.naiomi.concurrency.coordination.CoordinationExamples
```

Expected: latch=2, barrier trips=1, semaphore peak/completed=[1, 20], phaser=1, exchanged=[right, left].

- CountDownLatch waits for a one-time event or set of completions.
- CyclicBarrier allows a fixed group to meet at a reusable checkpoint.
- Semaphore limits concurrent access to one permit; each acquired permit is released in finally.
- Phaser advances through synchronization phases with flexible registration.
- Exchanger transfers values between two parties.

Use timed waits and design failure handling when a party never arrives. A semaphore is not ownership-aware like a lock. A permit limit controls concurrency, not a time-based request rate.

**Practical use:** bound database or external-service concurrency, wait for initialization and coordinate processing stages.
