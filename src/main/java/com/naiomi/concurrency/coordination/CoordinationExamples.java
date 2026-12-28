package com.naiomi.concurrency.coordination;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Exchanger;
import java.util.concurrent.Executors;
import java.util.concurrent.Phaser;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public final class CoordinationExamples {
    private CoordinationExamples() {}

    public static int latch() throws Exception {
        var ready = new CountDownLatch(2);
        var completed = new AtomicInteger();
        try (var executor = Executors.newFixedThreadPool(2)) {
            Runnable task = () -> { completed.incrementAndGet(); ready.countDown(); };
            executor.submit(task); executor.submit(task);
            if (!ready.await(2, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Latch timed out");
            }
            return completed.get();
        }
    }

    public static int barrier() throws Exception {
        var trips = new AtomicInteger();
        var barrier = new CyclicBarrier(2, trips::incrementAndGet);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> barrier.await(2, TimeUnit.SECONDS));
            var second = executor.submit(() -> barrier.await(2, TimeUnit.SECONDS));
            first.get(3, TimeUnit.SECONDS); second.get(3, TimeUnit.SECONDS);
        }
        return trips.get();
    }

    public static List<Integer> semaphore() throws Exception {
        var limit = new Semaphore(1);
        var inside = new AtomicInteger();
        var peak = new AtomicInteger();
        var done = new AtomicInteger();
        try (var executor = Executors.newFixedThreadPool(4)) {
            var tasks = java.util.stream.IntStream.range(0, 20).mapToObj(i ->
                    executor.submit(() -> {
                        if (!limit.tryAcquire(2, TimeUnit.SECONDS)) {
                            throw new IllegalStateException("Permit timed out");
                        }
                        try {
                            peak.accumulateAndGet(inside.incrementAndGet(), Math::max);
                            done.incrementAndGet();
                        } finally {
                            inside.decrementAndGet();
                            limit.release();
                        }
                        return null;
                    })).toList();
            for (var task : tasks) { task.get(3, TimeUnit.SECONDS); }
        }
        return List.of(peak.get(), done.get());
    }

    public static int phaser() throws Exception {
        var phaser = new Phaser(2);
        try (var executor = Executors.newFixedThreadPool(2)) {
            java.util.concurrent.Callable<Integer> task = () -> {
                int phase = phaser.arrive();
                return phaser.awaitAdvanceInterruptibly(phase, 2, TimeUnit.SECONDS);
            };
            var first = executor.submit(task); var second = executor.submit(task);
            first.get(3, TimeUnit.SECONDS); second.get(3, TimeUnit.SECONDS);
            return phaser.getPhase();
        } finally {
            phaser.forceTermination();
        }
    }

    public static List<String> exchange() throws Exception {
        var exchanger = new Exchanger<String>();
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> exchanger.exchange("left", 2, TimeUnit.SECONDS));
            var second = executor.submit(() -> exchanger.exchange("right", 2, TimeUnit.SECONDS));
            return List.of(first.get(3, TimeUnit.SECONDS), second.get(3, TimeUnit.SECONDS));
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Latch: " + latch());
        System.out.println("Barrier trips: " + barrier());
        System.out.println("Semaphore peak/completed: " + semaphore());
        System.out.println("Phaser: " + phaser());
        System.out.println("Exchanged: " + exchange());
    }
}
