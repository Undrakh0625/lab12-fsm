package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static mn.edu.must.sqat.GumballMachine.State.*;

class GumballMachineTest {

    @Test
    void t01_init_withPositiveGumballs_goesToIdle() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    @Test
    void t02_init_withZeroGumballs_goesToSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    @Test
    void t03_idle_insertCoin_transitionsToReady() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertEquals(READY, m.getState());
        assertTrue(m.hasCoin());
    }

    @Test
    void t04_idle_ejectCoin_staysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test
    void t05_idle_turnCrank_staysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t06_idle_refillPositive_addsGumballsAndStaysIdle() {
        GumballMachine m = new GumballMachine(2);
        assertTrue(m.refill(3));
        assertEquals(IDLE, m.getState());
        assertEquals(5, m.getGumballs());
    }

    @Test
    void t07_ready_insertCoin_ignoredAndStaysReady() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertFalse(m.insertCoin());
        assertEquals(READY, m.getState());
        assertTrue(m.hasCoin());
    }

    @Test
    void t08_ready_ejectCoin_returnsCoinAndTransitionsToIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test
    void t09_ready_turnCrank_withMultipleGumballs_transitionsToIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
        assertFalse(m.hasCoin());
    }

    @Test
    void t10_ready_turnCrank_withLastGumball_transitionsToSoldOut() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        assertTrue(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
        assertFalse(m.hasCoin());
    }

    @Test
    void t11_ready_refillPositive_addsGumballsAndStaysReady() {
        GumballMachine m = new GumballMachine(2);
        m.insertCoin();
        assertTrue(m.refill(3));
        assertEquals(READY, m.getState());
        assertEquals(5, m.getGumballs());
        assertTrue(m.hasCoin());
    }

    @Test
    void t12_soldOut_insertCoin_ignoredAndStaysSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.insertCoin());
        assertEquals(SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test
    void t13_soldOut_ejectCoin_ignoredAndStaysSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.ejectCoin());
        assertEquals(SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test
    void t14_soldOut_turnCrank_ignoredAndStaysSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t15_soldOut_refillPositive_addsGumballsAndTransitionsToIdle() {
        GumballMachine m = new GumballMachine(0);
        assertTrue(m.refill(4));
        assertEquals(IDLE, m.getState());
        assertEquals(4, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    @Test
    void regression_lastGumballTurnCrank_resetsHasCoinAndSatisfiesI3() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        m.turnCrank();
        assertEquals(SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
    }
}
