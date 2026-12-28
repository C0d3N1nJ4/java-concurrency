# Enterprise example: order aggregation

This is a local simulation, not an HTTP service or complete order-processing platform.

```bash
./mvnw compile
java -cp target/classes com.naiomi.concurrency.enterprise.OrderServiceExample
```

Expected: OrderSummary[price=42, inStock=true].

```mermaid
flowchart LR
    Request --> Aggregator
    Aggregator --> Price[Pricing callable]
    Aggregator --> Inventory[Inventory callable]
    Price --> Result[Order summary]
    Inventory --> Result
```

A virtual-thread executor runs pricing and stock lookup in parallel. Each operation acquires a permit before accessing the simulated downstream resource; the helper releases acquired permits even if a call fails. Waits are timed, and outstanding futures are cancelled in finally.

The permit limit is per invocation in this teaching example. In a server, share a bulkhead across requests targeting the same downstream dependency. Future cancellation is cooperative; a blocking client needs its own timeouts. This example does not implement retries, persistence or distributed transactions.

**When not to use:** independent CPU-heavy operations at unbounded concurrency, or operations that cannot safely be cancelled.
