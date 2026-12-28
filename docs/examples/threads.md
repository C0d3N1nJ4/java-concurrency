# Thread fundamentals

Run after `./mvnw compile`:

```bash
java -cp target/classes com.naiomi.concurrency.threads.ThreadExamples
```

Expected: two completed tasks, successful cooperative interruption, independent caller/worker context, and a daemon-thread flag.

The factory creates named platform threads for Runnable tasks. Calling start schedules a separate thread; calling run directly does not. A successful join observes its completed actions. The worker catches InterruptedException and restores its interrupt status before exiting. ThreadLocal stores per-thread context and is removed in finally; long-lived pool workers otherwise risk retaining request data.

A daemon thread does not keep the JVM alive, so do not depend on it for durable work. ThreadGroup is a historical API; many of its older operations are deprecated, and its enumeration does not account for virtual threads. Prefer executors and explicit lifecycle management.

**Practical use:** a background task that must finish before shutdown. Prefer an executor for repeated work rather than creating platform threads per request.
