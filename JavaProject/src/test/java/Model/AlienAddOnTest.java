package Model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AlienAddOnTest {

    @Test
    void getColor() {
        AlienAddOn addOn = new AlienAddOn(new int[]{1, 2, 3, 0}, 5, 5, null, "id1", AlienColor.PURPLE);
        assertEquals(AlienColor.PURPLE, addOn.getColor());
    }

    @Test
    void getSymbol() {
        AlienAddOn addOn = new AlienAddOn(new int[]{0, 0, 0, 0}, 0, 0, null, "id2", AlienColor.BROWN);
        assertEquals("A", addOn.getSymbol());
    }
}