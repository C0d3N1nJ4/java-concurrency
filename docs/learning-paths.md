# Learning paths

## Foundations

1. [Threads](examples/threads.md): start and join work; cancel a waiting thread.
2. [Synchronization](examples/synchronization.md): reproduce a lost update and protect the invariant.
3. [Atomics](examples/atomics.md): compare atomic increment and compound operations.
4. [Executors](examples/executors.md): move from managing individual threads to managing tasks.

## Application engineering

1. [Asynchronous tasks](examples/asynchronous.md): combine outcomes and handle failure.
2. [Collections](examples/collections.md): choose a bounded queue and concurrent map.
3. [Coordination](examples/coordination.md): limit access and synchronize phases.
4. [Enterprise example](examples/enterprise.md): combine concurrent lookups.

## Modern Java and performance

1. [Modern concurrency](examples/modern.md): virtual threads and scoped context; optional structured concurrency.
2. [Diagnostics](examples/diagnostics.md): observe threads, measure counter throughput and stress atomicity.

After each lesson run the example, compare the documented output and run `./mvnw test`. Then modify the example to explore its failure mode while keeping timeouts and cleanup in place.
