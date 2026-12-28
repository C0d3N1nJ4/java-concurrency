package com.naiomi.concurrency.atomic;

import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.LongAdder;

public final class AtomicExamples {
    private AtomicExamples() {}

    public record Counts(int atomic, long adder) {}
    public enum State { READY, RUNNING }

    public static Counts count(int tasks) throws Exception {
        var atomic = new AtomicInteger();
        var adder = new LongAdder();
        try (var executor = Executors.newFixedThreadPool(4)) {
            var futures = java.util.stream.IntStream.range(0, tasks).mapToObj(i ->
                    executor.submit(() -> {
                        atomic.incrementAndGet();
                        adder.increment();
                    })).toList();
            for (var future : futures) {
                future.get(2, TimeUnit.SECONDS);
            }
        }
        return new Counts(atomic.get(), adder.sum());
    }

    public static boolean transition(AtomicReference<State> state) {
        return state.compareAndSet(State.READY, State.RUNNING);
    }

    public static void main(String[] args) throws Exception {
        System.out.println(count(100));
        System.out.println("CAS: " + transition(new AtomicReference<>(State.READY)));
    }
}
