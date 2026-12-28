package com.naiomi.concurrency.enterprise;

import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/** Local simulation of an order aggregation service: parallel lookups and bounded downstream access. */
public final class OrderServiceExample {
    private OrderServiceExample() {}

    public record OrderSummary(int price, boolean inStock) {}

    private static <T> T limited(Semaphore permits, Callable<T> operation) throws Exception {
        if (!permits.tryAcquire(2, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Downstream busy");
        }
        try {
            return operation.call();
        } finally {
            permits.release();
        }
    }

    public static OrderSummary summarize(Callable<Integer> pricing, Callable<Boolean> inventory)
            throws Exception {
        var permits = new Semaphore(2);
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var price = executor.submit(() -> limited(permits, pricing));
            var stock = executor.submit(() -> limited(permits, inventory));
            try {
                return new OrderSummary(price.get(2, TimeUnit.SECONDS), stock.get(2, TimeUnit.SECONDS));
            } finally {
                price.cancel(true);
                stock.cancel(true);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println(summarize(() -> 42, () -> true));
    }
}
