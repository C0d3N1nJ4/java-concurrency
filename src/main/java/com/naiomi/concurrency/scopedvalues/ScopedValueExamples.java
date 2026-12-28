package com.naiomi.concurrency.scopedvalues;

/** Java 25 final API: immutable context binding with a bounded lifetime. */
public final class ScopedValueExamples {
    private static final ScopedValue<String> REQUEST_ID = ScopedValue.newInstance();

    private ScopedValueExamples() {}

    private static String handle() {
        return "request:" + REQUEST_ID.get();
    }

    public static String request(String id) {
        return ScopedValue.where(REQUEST_ID, id).call(ScopedValueExamples::handle);
    }

    public static boolean bound() {
        return REQUEST_ID.isBound();
    }

    public static void main(String[] args) {
        System.out.println(request("42"));
        System.out.println("Bound after call: " + bound());
    }
}
