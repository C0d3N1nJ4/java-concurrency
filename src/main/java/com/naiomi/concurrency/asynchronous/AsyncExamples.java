package com.naiomi.concurrency.asynchronous;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

public final class AsyncExamples {
    private AsyncExamples() {}

    public static int combine() throws Exception {
        try (var executor = Executors.newFixedThreadPool(2)) {
            var price = CompletableFuture.supplyAsync(() -> 40, executor);
            var tax = CompletableFuture.supplyAsync(() -> 2, executor);
            return price.thenCombine(tax, Integer::sum).get(2, TimeUnit.SECONDS);
        }
    }

    public static int recover() {
        return CompletableFuture.<Integer>failedFuture(new IllegalStateException("unavailable"))
                .exceptionally(error -> -1).join();
    }

    public static int timeoutFallback() throws Exception {
        // No worker thread is needed to simulate a response that never arrives.
        return new CompletableFuture<Integer>()
                .completeOnTimeout(-1, 20, TimeUnit.MILLISECONDS).get(2, TimeUnit.SECONDS);
    }

    public static boolean cancel() {
        var pending = new CompletableFuture<Integer>();
        return pending.cancel(true) && pending.isCancelled();
    }

    public static int parallelSum() {
        return IntStream.rangeClosed(1, 100).parallel().sum();
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Combined: " + combine());
        System.out.println("Recovered: " + recover());
        System.out.println("Timeout: " + timeoutFallback());
        System.out.println("Cancelled: " + cancel());
        System.out.println("Parallel sum: " + parallelSum());
    }
}
