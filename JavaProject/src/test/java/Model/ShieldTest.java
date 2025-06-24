package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShieldTest {
    private Shield shield;

    @BeforeEach
    void setup() {
        int[] connectors = {1, 0, 2, 1}; // esempio arbitrario
        shield = new Shield(connectors, 2, 3, new PlayerBoard(null,null), "shield01");
    }

    @Test
    void getDefence() {
        int[] defence = shield.getDefence();
        assertArrayEquals(new int[]{0, 1, 1, 0}, defence, "Initial defence should match default");

    }

    @Test
    void rotate() {
        int[] initialConnectors = shield.getConnectors().clone();
        int[] initialDefence = shield.getDefence().clone();

        shield.rotate();

        // Check connectors rotated clockwise: [sx, up, dx, down] → [down, sx, up, dx]
        int[] expectedConnectors = {
                initialConnectors[3],
                initialConnectors[0],
                initialConnectors[1],
                initialConnectors[2]
        };
        assertArrayEquals(expectedConnectors, shield.getConnectors(), "Connectors should be rotated");

        // Check defence rotated: [sx, up, dx, down] → [down, sx, up, dx]
        int[] expectedDefence = {
                initialDefence[3],
                initialDefence[0],
                initialDefence[1],
                initialDefence[2]
        };
        assertArrayEquals(expectedDefence, shield.getDefence(), "Defence array should be rotated");

    }

    @Test
    void getSymbol() {
        assertEquals("S", shield.getSymbol(), "Shield symbol should be 'S'");
    }
}