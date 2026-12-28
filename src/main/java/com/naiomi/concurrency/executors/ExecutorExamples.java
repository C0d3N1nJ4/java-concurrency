package com.naiomi.concurrency.executors;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.RecursiveTask;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

public final class ExecutorExamples {
    private ExecutorExamples() {}

    public static int submit() throws Exception {
        try (var executor = Executors.newFixedThreadPool(2)) {
            Callable<Integer> task = () -> 42;
            Future<Integer> result = executor.submit(task);
            return result.get(2, TimeUnit.SECONDS);
        }
    }

    public static int scheduled() throws Exception {
        try (var executor = Executors.newSingleThreadScheduledExecutor()) {
            return executor.schedule(() -> 7, 0, TimeUnit.MILLISECONDS).get(2, TimeUnit.SECONDS);
        }
    }

    public static boolean rejectsWhenSaturated() throws Exception {
        var gate = new CountDownLatch(1);
        var started = new CountDownLatch(1);
        try (var executor = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(1), new ThreadPoolExecutor.AbortPolicy())) {
            try {
                executor.submit(() -> {
                    started.countDown();
                    gate.await();
                    return null;
                });
                if (!started.await(2, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Worker did not start");
                }
                executor.submit(() -> {});
                try {
                    executor.submit(() -> {});
                    return false;
                } catch (RejectedExecutionException expected) {
                    return true;
                }
            } finally {
                gate.countDown();
            }
        }
    }

    private static final class Sum extends RecursiveTask<Integer> {
        private static final long serialVersionUID = 1L;
        private final int[] values;

        Sum(int[] values) { this.values = values; }

        @Override protected Integer compute() {
            if (values.length <= 2) {
                return java.util.Arrays.stream(values).sum();
            }
            int middle = values.length / 2;
            var left = new Sum(java.util.Arrays.copyOfRange(values, 0, middle));
            left.fork();
            int right = new Sum(java.util.Arrays.copyOfRange(values, middle, values.length)).compute();
            return left.join() + right;
        }
    }

    public static int forkJoin() throws Exception {
        try (var pool = new ForkJoinPool(2)) {
            return pool.submit(new Sum(IntStream.rangeClosed(1, 10).toArray()))
                    .get(2, TimeUnit.SECONDS);
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Callable: " + submit());
        System.out.println("Scheduled: " + scheduled());
        System.out.println("Saturation rejected: " + rejectsWhenSaturated());
        System.out.println("Fork/join sum: " + forkJoin());
    }
}
