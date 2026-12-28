package com.naiomi.concurrency.virtualthreads;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

public final class VirtualThreadExamples {
    private VirtualThreadExamples() {}

    public static List<Boolean> threadKinds() throws Exception {
        try (var platform = Executors.newFixedThreadPool(1);
             var virtual = Executors.newVirtualThreadPerTaskExecutor()) {
            return List.of(platform.submit(() -> Thread.currentThread().isVirtual()).get(2, TimeUnit.SECONDS),
                    virtual.submit(() -> Thread.currentThread().isVirtual()).get(2, TimeUnit.SECONDS));
        }
    }

    public static int fanOut(int count) throws Exception {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var tasks = IntStream.range(0, count)
                    .mapToObj(i -> executor.submit(() -> 1)).toList();
            int total = 0;
            for (var task : tasks) { total += task.get(2, TimeUnit.SECONDS); }
            return total;
        }
    }

    public static int randomWithinBound(int bound) {
        return ThreadLocalRandom.current().nextInt(bound);
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Platform / virtual: " + threadKinds());
        System.out.println("Completed virtual tasks: " + fanOut(100));
        System.out.println("Random in [0, 10): " + randomWithinBound(10));
    }
}
