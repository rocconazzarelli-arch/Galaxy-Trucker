package Model;

import Controller.Controller;
import org.junit.jupiter.api.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class HousingUnitTest {
    @Test
    public void testAddAstronautsAndCountPassengers() {
        HousingUnit unit = createEmptyUnit();
        unit.addAstronauts();
        assertEquals(2, unit.countPassengers());
    }
    @Test
    public void testRemoveAstronauts() {
        HousingUnit unit = createEmptyUnit();
        unit.addAstronauts();//2
        assertTrue(unit.removeAstronauts()); //-1
        assertEquals(1, unit.countPassengers());

        assertTrue(unit.removeAstronauts());
        assertEquals(0, unit.countPassengers());

        assertFalse(unit.removeAstronauts());
    }
    @Test
    public void testAddAndRemoveAlien() {
        HousingUnit unit = createEmptyUnit();
        Alien alien = new Alien(unit, AlienColor.BROWN);
        unit.setAlienAddOnTrue();
        unit.addAlien(AlienColor.BROWN);
        assertTrue(unit.hasAlien());
        assertEquals(AlienColor.BROWN, unit.getAlienColor());

        assertTrue(unit.removeAliens());
        assertFalse(unit.hasAlien());
        assertNull(unit.getAlienColor());

        assertFalse(unit.removeAliens()); // nessun alieno da rimuovere
    }
    @Test
    public void testEpidemicAstronauts() {
        HousingUnit unit = createEmptyUnit();

        // Caso con astronauti
        unit.addAstronauts();
        unit.epidemicAstronauts();
        assertEquals(1, unit.countPassengers());

        unit.epidemicAstronauts();
        assertEquals(0, unit.countPassengers());

        // Caso con alieno
        unit.addAlien(AlienColor.BROWN);
        assertTrue(unit.hasAlien());
        unit.epidemicAstronauts();
        assertFalse(unit.hasAlien());

        // Caso senza passeggeri
        unit.epidemicAstronauts();
    }
    private HousingUnit createEmptyUnit() {
        Controller controller = new Controller();
        Player dummy = new Player("Anita", 0.0, null,null,null);
        PlayerBoard dummyBoard = new PlayerBoard(dummy,controller);
        dummyBoard.setPosVietate(false);
        dummyBoard.addTile(new AlienAddOn(new int[]{0, 0, 0, 0}, 6, 5, dummyBoard, "H001", AlienColor.BROWN), 6,5);
        dummyBoard.addTile(new HousingUnit(new int[]{0, 0, 0, 0}, 5, 5, dummyBoard, "H001"), 5,5);

        return new HousingUnit(new int[]{0, 0, 0, 0}, 5, 5, dummyBoard, "H001");
    }


}
