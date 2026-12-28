package com.naiomi.concurrency.synchronization;

import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/** Always acquire account locks in a stable order, regardless of transfer direction. */
public final class DeadlockAvoidance {
    private DeadlockAvoidance() {}

    public static final class Account {
        private static final AtomicLong NEXT_ID = new AtomicLong();
        private final long id = NEXT_ID.incrementAndGet();
        private int balance;

        public Account(int balance) {
            if (balance < 0) { throw new IllegalArgumentException("Negative balance"); }
            this.balance = balance;
        }

        public synchronized int balance() { return balance; }
    }

    public static boolean transfer(Account from, Account to, int amount) {
        if (from == to || amount <= 0) { throw new IllegalArgumentException("Invalid transfer"); }
        Account first = from.id < to.id ? from : to;
        Account second = from.id < to.id ? to : from;
        synchronized (first) {
            synchronized (second) {
                if (from.balance < amount) { return false; }
                int newRecipientBalance = Math.addExact(to.balance, amount);
                from.balance -= amount;
                to.balance = newRecipientBalance;
                return true;
            }
        }
    }

    public static int reciprocalTransfers() throws Exception {
        var first = new Account(100);
        var second = new Account(100);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var a = executor.submit(() -> transfer(first, second, 20));
            var b = executor.submit(() -> transfer(second, first, 20));
            if (!a.get(2, TimeUnit.SECONDS) || !b.get(2, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Transfer failed");
            }
        }
        return first.balance() + second.balance();
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Total balance: " + reciprocalTransfers());
    }
}
