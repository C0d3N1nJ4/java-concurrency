package com.naiomi.concurrency.collections;

import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.TimeUnit;

public final class CollectionExamples {
    private CollectionExamples() {}

    public static int concurrentFrequency() throws Exception {
        ConcurrentMap<String, Integer> counts = new ConcurrentHashMap<>();
        try (var executor = Executors.newFixedThreadPool(4)) {
            var futures = java.util.stream.IntStream.range(0, 100)
                    .mapToObj(i -> executor.submit(() -> counts.merge("item", 1, Integer::sum)))
                    .toList();
            for (var future : futures) { future.get(2, TimeUnit.SECONDS); }
        }
        return counts.get("item");
    }

    public static List<Integer> sortedKeys() {
        var map = new ConcurrentSkipListMap<Integer, String>();
        map.put(3, "c"); map.put(1, "a"); map.put(2, "b");
        return List.copyOf(map.keySet());
    }

    public static List<String> boundedQueue() throws Exception {
        var queue = new ArrayBlockingQueue<String>(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var producer = executor.submit(() -> {
                if (!queue.offer("first", 2, TimeUnit.SECONDS)
                        || !queue.offer("second", 2, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Queue timed out");
                }
                return null;
            });
            var consumer = executor.submit(() -> List.of(
                    queue.poll(2, TimeUnit.SECONDS), queue.poll(2, TimeUnit.SECONDS)));
            var result = consumer.get(5, TimeUnit.SECONDS);
            producer.get(5, TimeUnit.SECONDS);
            return result;
        }
    }

    public static List<String> lifo() throws InterruptedException {
        var deque = new LinkedBlockingDeque<String>(2);
        deque.putFirst("first"); deque.putFirst("second");
        return List.of(deque.takeFirst(), deque.takeFirst());
    }

    public static List<String> nonBlockingFifo() {
        var queue = new ConcurrentLinkedQueue<String>();
        queue.offer("first"); queue.offer("second");
        return List.of(queue.poll(), queue.poll());
    }

    public static List<String> copyOnWriteSnapshot() {
        var list = new CopyOnWriteArrayList<>(List.of("initial"));
        var iterator = list.iterator();
        list.add("later");
        var snapshot = new java.util.ArrayList<String>();
        iterator.forEachRemaining(snapshot::add);
        return List.copyOf(snapshot);
    }

    public static int uniqueItems() {
        var set = new CopyOnWriteArraySet<String>();
        set.add("same"); set.add("same");
        return set.size();
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Frequency: " + concurrentFrequency());
        System.out.println("Sorted: " + sortedKeys());
        System.out.println("Bounded FIFO: " + boundedQueue());
        System.out.println("LIFO: " + lifo());
        System.out.println("Nonblocking FIFO: " + nonBlockingFifo());
        System.out.println("Snapshot: " + copyOnWriteSnapshot());
        System.out.println("Unique: " + uniqueItems());
    }
}
