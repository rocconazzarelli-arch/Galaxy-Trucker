package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PowerCenterTest {
    private PowerCenter powerCenter;

    @BeforeEach
    void setUp() {
        // Inizializza un PowerCenter con capacità 2
        powerCenter = new PowerCenter(new int[]{1, 0, 2, 1}, 1, 1, new PlayerBoard(null,null), "power01", 2);
    }

    @Test
    void checkBattery() {
        assertEquals(2, powerCenter.checkBattery(), "Initial available batteries should match capacity");
    }

    @Test
    void removeBattery() {
        assertTrue(powerCenter.removeBattery(), "First removal should succeed");
        assertEquals(1, powerCenter.checkBattery(), "Battery count should decrease to 1");

        assertTrue(powerCenter.removeBattery(), "Second removal should also succeed");
        assertEquals(0, powerCenter.checkBattery(), "Battery count should decrease to 0");

        assertFalse(powerCenter.removeBattery(), "Third removal should fail (no battery left)");
        assertEquals(0, powerCenter.checkBattery(), "Battery count should remain at 0");

    }

    @Test
    void addBattery() {
        powerCenter.removeBattery(); // da 2 → 1
        powerCenter.removeBattery(); // da 1 → 0
        assertEquals(0, powerCenter.checkBattery());

        powerCenter.addBattery(); // torna a 1
        assertEquals(1, powerCenter.checkBattery());

        powerCenter.addBattery(); // torna a 2
        assertEquals(2, powerCenter.checkBattery());

    }

    @Test
    void getSymbol() {
        assertEquals("C", powerCenter.getSymbol(), "Symbol for PowerCenter should be 'C'");

    }
}