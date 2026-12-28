package com.naiomi.concurrency.diagnostics;

import java.lang.management.ManagementFactory;
import java.util.List;

/** Thread management diagnostics. ThreadMXBean reports platform threads, not virtual threads. */
public final class DiagnosticsExample {
    private DiagnosticsExample() {}

    public static List<String> platformThreadNames() {
        var bean = ManagementFactory.getThreadMXBean();
        return java.util.Arrays.stream(bean.dumpAllThreads(false, false))
                .map(info -> info.getThreadName()).sorted().toList();
    }

    public static void main(String[] args) {
        System.out.println("Platform threads: " + platformThreadNames());
    }
}
