package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static mn.edu.must.sqat.GumballMachine.State.*;

class ExplorerTest {
    private static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    private int totalChecked = 0;
    private int violations = 0;
    private String shortestCounterexample = null;

    @Test
    void exploreUpToDepth5() {
        int[] initialGumballs = {0, 1, 3};
        for (int depth = 0; depth <= 5; depth++) {
            for (int initG : initialGumballs) {
                explore(depth, initG, new ArrayList<>());
            }
        }
        System.out.println("Niit shalgasan daraalal: " + totalChecked);
        System.out.println("Niit zurchliin too: " + violations);
        System.out.println("Hamgiin bogino sorog jishee: " + shortestCounterexample);
        assertEquals(0, violations, "Invariant zurchigdsun! " + shortestCounterexample);
    }

    private void explore(int remainingDepth, int initG, List<String> seq) {
        if (remainingDepth == 0) {
            GumballMachine m = new GumballMachine(initG);
            for (String e : seq) apply(m, e);
            totalChecked++;
            String v = checkInvariants(m);
            if (v != null) {
                violations++;
                if (shortestCounterexample == null) {
                    shortestCounterexample = "Ehnii bohi=" + initG + ", Daraalal=" + seq + " -> Zurchil: " + v;
                }
            }
            return;
        }
        for (String ev : EVENTS) {
            seq.add(ev);
            explore(remainingDepth - 1, initG, seq);
            seq.remove(seq.size() - 1);
        }
    }

    private void apply(GumballMachine m, String event) {
        switch (event) {
            case "insertCoin" -> m.insertCoin();
            case "ejectCoin"  -> m.ejectCoin();
            case "turnCrank"  -> m.turnCrank();
            case "refill(2)"  -> m.refill(2);
        }
    }

    private String checkInvariants(GumballMachine m) {
        if (m.getGumballs() < 0) return "I1 (gumballs >= 0)";
        if ((m.getState() == SOLD_OUT) != (m.getGumballs() == 0)) return "I2 (SOLD_OUT <=> gumballs == 0)";
        if (m.hasCoin() != (m.getState() == READY)) return "I3 (hasCoin <=> READY)";
        return null;
    }
}
