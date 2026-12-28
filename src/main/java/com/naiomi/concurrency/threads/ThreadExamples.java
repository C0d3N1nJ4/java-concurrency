package com.naiomi.concurrency.threads;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/** Platform thread lifecycle, runnable tasks, cancellation and thread-local state. */
public final class ThreadExamples {
    private ThreadExamples() {}

    public static int runTasks() throws InterruptedException {
        var completed = new AtomicInteger();
        ThreadFactory factory = Thread.ofPlatform().name("worker-", 1).factory();
        Thread first = factory.newThread(completed::incrementAndGet);
        Thread second = factory.newThread(completed::incrementAndGet);
        first.start();
        second.start();
        try {
            await(first);
            await(second);
        } finally {
            first.interrupt();
            second.interrupt();
        }
        return completed.get();
    }

    public static boolean interruptWorker() throws InterruptedException {
        var started = new CountDownLatch(1);
        var interrupted = new AtomicBoolean();
        Thread worker = Thread.ofPlatform().start(() -> {
            started.countDown();
            try {
                new CountDownLatch(1).await();
            } catch (InterruptedException exception) {
                interrupted.set(true);
                Thread.currentThread().interrupt();
            }
        });
        try {
            if (!started.await(2, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Worker did not start");
            }
        } finally {
            worker.interrupt();
            await(worker);
        }
        return interrupted.get();
    }

    public static String isolatedContext() throws InterruptedException {
        ThreadLocal<String> context = new ThreadLocal<>();
        context.set("caller");
        var result = new AtomicReference<String>();
        try {
            Thread worker = Thread.ofPlatform().start(() -> {
                try {
                    context.set("worker");
                    result.set(context.get());
                } finally {
                    context.remove();
                }
            });
            await(worker);
            return context.get() + ":" + result.get();
        } finally {
            context.remove();
        }
    }

    private static void await(Thread worker) throws InterruptedException {
        if (!worker.join(Duration.ofSeconds(2))) {
            worker.interrupt();
            throw new IllegalStateException("Worker did not terminate");
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Completed tasks: " + runTasks());
        System.out.println("Interrupted: " + interruptWorker());
        System.out.println("Contexts: " + isolatedContext());
        System.out.println("Daemon: " + Thread.ofPlatform().daemon().unstarted(() -> {}).isDaemon());
    }
}
