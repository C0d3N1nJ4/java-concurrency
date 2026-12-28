package com.naiomi.concurrency;

import com.naiomi.concurrency.asynchronous.AsyncExamples;
import com.naiomi.concurrency.atomic.AtomicExamples;
import com.naiomi.concurrency.collections.CollectionExamples;
import com.naiomi.concurrency.coordination.CoordinationExamples;
import com.naiomi.concurrency.diagnostics.DiagnosticsExample;
import com.naiomi.concurrency.enterprise.OrderServiceExample;
import com.naiomi.concurrency.executors.ExecutorExamples;
import com.naiomi.concurrency.scopedvalues.ScopedValueExamples;
import com.naiomi.concurrency.synchronization.DeadlockAvoidance;
import com.naiomi.concurrency.synchronization.SynchronizationExamples;
import com.naiomi.concurrency.threads.ThreadExamples;
import com.naiomi.concurrency.virtualthreads.VirtualThreadExamples;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Timeout(value = 15, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class ConcurrencyExamplesTest {
    @Test void platformTasksCompleteAndThreadsCanBeInterrupted() throws Exception {
        assertEquals(2, ThreadExamples.runTasks());
        assertTrue(ThreadExamples.interruptWorker());
        assertEquals("caller:worker", ThreadExamples.isolatedContext());
    }

    @Test void compoundOperationCanLoseAnUpdateEvenWithAtomicGetAndSet() throws Exception {
        assertEquals(1, SynchronizationExamples.lostUpdate());
        assertEquals(1000, SynchronizationExamples.synchronizedCount(1000));
    }

    @Test void locksProtectState() {
        var balance = new SynchronizationExamples.LockedBalance();
        balance.credit(10);
        balance.credit(20);
        assertEquals(30, balance.balance());
        var value = new SynchronizationExamples.ReadMostlyValue();
        value.write("updated");
        assertEquals("updated", value.read());
        var signal = new SynchronizationExamples.StopSignal();
        assertFalse(signal.stopped());
        signal.stop();
        assertTrue(signal.stopped());
    }

    @Test void orderedLocksPreserveBalances() throws Exception {
        assertEquals(200, DeadlockAvoidance.reciprocalTransfers());
        var from = new DeadlockAvoidance.Account(10);
        var to = new DeadlockAvoidance.Account(0);
        assertFalse(DeadlockAvoidance.transfer(from, to, 11));
        assertEquals(10, from.balance());
        assertEquals(0, to.balance());
        assertTrue(DeadlockAvoidance.transfer(from, to, 5));
        assertEquals(5, from.balance());
        assertEquals(5, to.balance());
    }

    @Test void atomicCountersAndStateTransitions() throws Exception {
        assertEquals(new AtomicExamples.Counts(1000, 1000), AtomicExamples.count(1000));
        var state = new AtomicReference<>(AtomicExamples.State.READY);
        assertTrue(AtomicExamples.transition(state));
        assertFalse(AtomicExamples.transition(state));
        assertEquals(AtomicExamples.State.RUNNING, state.get());
    }

    @Test void executorSubmissionSchedulingAndSaturation() throws Exception {
        assertEquals(42, ExecutorExamples.submit());
        assertEquals(7, ExecutorExamples.scheduled());
        assertTrue(ExecutorExamples.rejectsWhenSaturated());
        assertEquals(55, ExecutorExamples.forkJoin());
    }

    @Test void asynchronousCompositionHandlesFailureTimeoutAndCancellation() throws Exception {
        assertEquals(42, AsyncExamples.combine());
        assertEquals(-1, AsyncExamples.recover());
        assertEquals(-1, AsyncExamples.timeoutFallback());
        assertTrue(AsyncExamples.cancel());
        assertEquals(5050, AsyncExamples.parallelSum());
    }

    @Test void concurrentCollectionsPreserveExpectedSemantics() throws Exception {
        assertEquals(100, CollectionExamples.concurrentFrequency());
        assertEquals(List.of(1, 2, 3), CollectionExamples.sortedKeys());
        assertEquals(List.of("first", "second"), CollectionExamples.boundedQueue());
        assertEquals(List.of("second", "first"), CollectionExamples.lifo());
        assertEquals(List.of("first", "second"), CollectionExamples.nonBlockingFifo());
        assertEquals(List.of("initial"), CollectionExamples.copyOnWriteSnapshot());
        assertEquals(1, CollectionExamples.uniqueItems());
    }

    @Test void coordinationPrimitivesSynchronizeTasks() throws Exception {
        assertEquals(2, CoordinationExamples.latch());
        assertEquals(1, CoordinationExamples.barrier());
        assertEquals(List.of(1, 20), CoordinationExamples.semaphore());
        assertEquals(1, CoordinationExamples.phaser());
        assertEquals(List.of("right", "left"), CoordinationExamples.exchange());
    }

    @Test void virtualThreadsAreDistinctFromPlatformThreads() throws Exception {
        assertEquals(List.of(false, true), VirtualThreadExamples.threadKinds());
        assertEquals(100, VirtualThreadExamples.fanOut(100));
        for (int i = 0; i < 10; i++) {
            int value = VirtualThreadExamples.randomWithinBound(10);
            assertTrue(value >= 0 && value < 10);
        }
    }

    @Test void scopedBindingDoesNotLeakOutsideScope() {
        assertFalse(ScopedValueExamples.bound());
        assertEquals("request:abc", ScopedValueExamples.request("abc"));
        assertFalse(ScopedValueExamples.bound());
    }

    @Test void localOrderAggregationReturnsResultsAndPropagatesFailures() throws Exception {
        assertEquals(new OrderServiceExample.OrderSummary(42, true),
                OrderServiceExample.summarize(() -> 42, () -> true));
        assertThrows(ExecutionException.class,
                () -> OrderServiceExample.summarize(() -> { throw new IllegalStateException(); }, () -> true));
    }

    @Test void diagnosticsEnumerateCurrentPlatformThread() {
        Thread current = Thread.currentThread();
        assertTrue(DiagnosticsExample.platformThreadNames().contains(current.getName()));
    }
}
