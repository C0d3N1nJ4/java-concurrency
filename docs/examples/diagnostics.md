# Performance and diagnostics

```bash
./mvnw compile
java -cp target/classes com.naiomi.concurrency.diagnostics.DiagnosticsExample
```

Expected: a list of platform thread names; exact names depend on the JVM. ThreadMXBean does not enumerate virtual threads.

For a running Java application, use the JDK diagnostic tools:

```bash
jcmd -l
jcmd <pid> Thread.print
jcmd <pid> Thread.dump_to_file -format=json threads.json
jcmd <pid> JFR.start name=concurrency duration=30s filename=concurrency.jfr
```

Replace the placeholder PID with the running application's PID. The JSON thread dump includes virtual threads. Inspect the JFR recording for contention, allocation, blocking and scheduling events. JFR and diagnostic tools are observational, not a proof of thread safety.

## JMH benchmarks (optional)

```bash
./mvnw -Pbenchmarks clean package -DskipTests
java -jar target/benchmarks.jar -l
java -jar target/benchmarks.jar CounterBenchmark
```

The benchmark compares contended AtomicLong and LongAdder increments using shared state and four worker threads. JMH performs warmups and forked measurements. Results depend on the JVM, hardware and workload: no universal performance advantage is asserted.

## JCStress (optional)

```bash
./mvnw -Pstress clean package -DskipTests
java -jar target/jcstress.jar -l true
java -jar target/jcstress.jar -t '.*IncrementStress.*' -m quick
```

Two actors increment a shared counter and an arbiter reads it. AtomicIncrementStress accepts 2 only; VolatileIncrementStress permits 1 as an interesting lost-update result and 2 as a serialized result. A legal interleaving need not appear on every run. Do not interpret absence of an interesting outcome as proof of correctness.

The two harness profiles are intended to be built separately using clean package. They are not dependencies of the stable examples and their long-running measurements are deliberately not CI gates.

**Practical use:** benchmark changes to high-contention code and test memory-model assumptions with repeated actor interleavings. Use JUnit for deterministic contract tests and JCStress for concurrency outcomes.
