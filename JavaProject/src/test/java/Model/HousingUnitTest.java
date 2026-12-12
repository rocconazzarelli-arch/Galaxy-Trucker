package Model;

import Controller.Controller;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
        unit.addAlien(AlienColor.BROWN,new Controller());
        assertTrue(unit.hasAlien());
        assertEquals(AlienColor.BROWN, unit.getAlienColor());

        assertTrue(unit.removeAliens());
        assertFalse(unit.hasAlien());
        assertNull(unit.getAlienColor());

        assertFalse(unit.removeAliens()); // no aliens to remove
    }
    @Test
    public void testEpidemicAstronauts() {
        HousingUnit unit = createEmptyUnit();
        Controller controller = new Controller();

        // Case with astronauts
        unit.addAstronauts();
        unit.epidemicAstronauts(controller);
        assertEquals(1, unit.countPassengers());

        unit.epidemicAstronauts(controller);
        assertEquals(0, unit.countPassengers());

        // Case with an alien
        unit.addAlien(AlienColor.BROWN, new Controller());
        assertTrue(unit.hasAlien());
        unit.epidemicAstronauts(controller);
        assertFalse(unit.hasAlien());

        // Case without passengers
        unit.epidemicAstronauts(controller);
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

    /** The controller asks again when the answer is false: it must be true as soon as somebody is aboard. */
    @Test
    public void testSetPassengersTellsIfSomebodyBoarded() {
        Controller controller = new Controller();
        PlayerBoard board = new PlayerBoard(new Player("Alice", 0.0, "RED", null, new Rocket(null)), controller);
        board.addTile(new AlienAddOn(new int[]{3, 3, 3, 3}, 8, 8, board, null, AlienColor.PURPLE), 8, 8);
        HousingUnit unit = new HousingUnit(new int[]{3, 3, 3, 3}, 8, 9, board, null);
        board.addTile(unit, 8, 9);

        assertFalse(unit.setPassengers("BROWN", controller));
        assertEquals(0, unit.countPassengers());
        assertTrue(unit.setPassengers("PURPLE", controller));
        assertEquals(AlienColor.PURPLE, unit.getAlienColor());
    }
}
