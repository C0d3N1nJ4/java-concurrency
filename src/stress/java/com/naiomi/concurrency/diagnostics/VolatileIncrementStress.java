package com.naiomi.concurrency.diagnostics;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Arbiter;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.I_Result;

@JCStressTest
@State
@Outcome(id = "2", expect = Expect.ACCEPTABLE, desc = "Both updates happened to be serialized.")
@Outcome(id = "1", expect = Expect.ACCEPTABLE_INTERESTING, desc = "Visibility did not make ++ atomic.")
@Outcome(expect = Expect.FORBIDDEN, desc = "Unexpected result.")
public class VolatileIncrementStress {
    private volatile int counter;

    @Actor public void first() { counter++; }
    @Actor public void second() { counter++; }
    @Arbiter public void result(I_Result result) { result.r1 = counter; }
}
