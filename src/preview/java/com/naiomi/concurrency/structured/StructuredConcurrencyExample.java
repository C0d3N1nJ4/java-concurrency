package com.naiomi.concurrency.structured;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.StructuredTaskScope;

public final class StructuredConcurrencyExample {
    private StructuredConcurrencyExample() {}

    public static int add(Callable<Integer> left, Callable<Integer> right) throws InterruptedException {
        try (var scope = StructuredTaskScope.open(
                StructuredTaskScope.Joiner.<Integer>allSuccessfulOrThrow(),
                config -> config.withTimeout(Duration.ofSeconds(2)))) {
            scope.fork(left);
            scope.fork(right);
            return scope.join().mapToInt(StructuredTaskScope.Subtask::get).sum();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Structured result: " + add(() -> 40, () -> 2));
    }
}
