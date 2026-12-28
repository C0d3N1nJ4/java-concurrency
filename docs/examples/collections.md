# Concurrent collections

```bash
./mvnw compile
java -cp target/classes com.naiomi.concurrency.collections.CollectionExamples
```

Expected: frequency=100, sorted keys=[1, 2, 3], FIFO=[first, second], LIFO=[second, first], snapshot=[initial], unique=1.

ConcurrentHashMap.merge atomically updates a per-key frequency. ConcurrentSkipListMap maintains key order. ArrayBlockingQueue with capacity 1 applies backpressure to the producer; timed offer and poll avoid indefinite waits. LinkedBlockingDeque supports a stack-style LIFO using putFirst/takeFirst; there is no standard BlockingStack API. ConcurrentLinkedQueue is non-blocking and does not provide bounded queue admission. CopyOnWriteArrayList iterators observe a snapshot; CopyOnWriteArraySet suppresses duplicates.

```mermaid
flowchart LR
    Producer -->|offer with timeout| Queue[Queue capacity 1]
    Queue -->|poll with timeout| Consumer
```

**Practical use:** task buffers, counters by key, subscriber lists. Concurrent collection operations do not make sequences of separate calls atomic. Copy-on-write suits rare writes, not write-heavy workloads.
