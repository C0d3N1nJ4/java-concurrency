package com.naiomi.concurrency.structured;

import java.util.concurrent.StructuredTaskScope;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Timeout(value = 10, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class StructuredConcurrencyTest {
    @Test void joinsSuccessfulSubtasks() throws Exception {
        assertEquals(42, StructuredConcurrencyExample.add(() -> 40, () -> 2));
    }

    @Test void propagatesSubtaskFailure() {
        assertThrows(StructuredTaskScope.FailedException.class,
                () -> StructuredConcurrencyExample.add(() -> { throw new IllegalStateException(); }, () -> 2));
    }
}
