package com.naiomi.concurrency.synchronization;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/** Demonstrates lost updates, mutual exclusion and visibility. */
public final class SynchronizationExamples {
    private SynchronizationExamples() {}

    private static final class Counter {
        private int value;
        synchronized void increment() { value++; }
        synchronized int value() { return value; }
    }

    public static int synchronizedCount(int tasks) throws Exception {
        Counter counter = new Counter();
        try (var executor = Executors.newFixedThreadPool(4)) {
            var futures = java.util.stream.IntStream.range(0, tasks)
                    .mapToObj(i -> executor.submit(counter::increment)).toList();
            for (var future : futures) {
                future.get(2, TimeUnit.SECONDS);
            }
        }
        return counter.value();
    }

    // Force both reads before either write; the lost update is reproducible.
    public static int lostUpdate() throws Exception {
        var value = new AtomicInteger();
        var reads = new CountDownLatch(2);
        try (var executor = Executors.newFixedThreadPool(2)) {
            java.util.concurrent.Callable<Void> operation = () -> {
                int snapshot = value.get();
                reads.countDown();
                if (!reads.await(2, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Both reads did not occur");
                }
                value.set(snapshot + 1);
                return null;
            };
            var first = executor.submit(operation);
            var second = executor.submit(operation);
            first.get(3, TimeUnit.SECONDS);
            second.get(3, TimeUnit.SECONDS);
        }
        return value.get();
    }

    public static final class LockedBalance {
        private final ReentrantLock lock = new ReentrantLock();
        private int balance;

        public void credit(int amount) {
            lock.lock();
            try { balance += amount; } finally { lock.unlock(); }
        }

        public int balance() {
            lock.lock();
            try { return balance; } finally { lock.unlock(); }
        }
    }

    public static final class ReadMostlyValue {
        private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
        private String value = "initial";

        public String read() {
            lock.readLock().lock();
            try { return value; } finally { lock.readLock().unlock(); }
        }

        public void write(String replacement) {
            lock.writeLock().lock();
            try { value = replacement; } finally { lock.writeLock().unlock(); }
        }
    }

    public static final class StopSignal {
        private volatile boolean stopped;
        public void stop() { stopped = true; }
        public boolean stopped() { return stopped; }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Lost update: " + lostUpdate());
        System.out.println("Synchronized count: " + synchronizedCount(100));
        var balance = new LockedBalance();
        balance.credit(25);
        System.out.println("Locked balance: " + balance.balance());
        var value = new ReadMostlyValue();
        value.write("updated");
        System.out.println("Read/write lock: " + value.read());
        var signal = new StopSignal();
        signal.stop();
        System.out.println("Stop requested: " + signal.stopped());
    }
}
