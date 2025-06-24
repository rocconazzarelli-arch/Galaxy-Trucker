package Model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AlienTest {

    @Test
    void getColor() {
        HousingUnit housingUnit = new HousingUnit(new int[]{3, 3, 3, 3}, 5, 5, null, "H1");
        Alien alien = new Alien(housingUnit, AlienColor.BROWN);
        assertEquals(AlienColor.BROWN, alien.getColor());
    }

    @Test
    void getHousingUnit() {
        HousingUnit housingUnit = new HousingUnit(new int[]{3, 3, 3, 3}, 2, 2, null, "H2");
        Alien alien = new Alien(housingUnit, AlienColor.PURPLE);
        assertEquals(housingUnit, alien.getHousingUnit());
    }
}