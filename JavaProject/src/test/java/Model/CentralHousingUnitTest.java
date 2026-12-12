package Model;

import Controller.Controller;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CentralHousingUnitTest {

    @Test
    void removeAstronauts_Success() {
        // Creates a CentralHousingUnit with 2 astronauts
        CentralHousingUnit centralHousingUnit = new CentralHousingUnit(new int[]{3, 3, 3, 3}, 7, 7, null,null);

        // Checks that there are 2 astronauts at first
        assertEquals(2, centralHousingUnit.countPassengers());

        // Removes 1 astronaut
        boolean result = centralHousingUnit.removeAstronauts();

        // Checks that the removal worked
        assertTrue(result);
        assertEquals(1, centralHousingUnit.countPassengers());  // There should be 1 astronaut after the removal
    }
    @Test
    void removeAstronauts_Failure() {
        // Creates a CentralHousingUnit with 2 astronauts
        CentralHousingUnit centralHousingUnit = new CentralHousingUnit(new int[]{3, 3, 3, 3}, 7, 7, null,null);

        // Removes both astronauts
        centralHousingUnit.removeAstronauts();
        centralHousingUnit.removeAstronauts();

        // Now there are 0 astronauts
        assertEquals(0, centralHousingUnit.countPassengers());

        // Tries to remove an astronaut when there are none left
        boolean result = centralHousingUnit.removeAstronauts();

        // Checks that the removal fails
        assertFalse(result);
        assertEquals(0, centralHousingUnit.countPassengers());  // The number of astronauts should not change
    }

    @Test
    public void testEpidemicAstronauts_Success() {
        // Creates a CentralHousingUnit with 2 astronauts
        Controller controller = new Controller();
        Player player = new Player("Alice", 0.0, "RED", null, new Rocket(null));
        PlayerBoard board = new PlayerBoard(player, controller);
        CentralHousingUnit centralHousingUnit = new CentralHousingUnit(new int[]{3, 3, 3, 3}, 7, 7, board,null);

        // Checks that there are 2 astronauts at first
        assertEquals(2, centralHousingUnit.countPassengers());

        // Simulates an epidemic that removes an astronaut
        centralHousingUnit.epidemicAstronauts(controller);

        // Checks that an astronaut was removed and the message was printed
        assertEquals(1, centralHousingUnit.countPassengers());
    }

    @Test
    public void testEpidemicAstronauts_Failure() {
        // Creates a CentralHousingUnit with 2 astronauts
        CentralHousingUnit centralHousingUnit = new CentralHousingUnit(new int[]{3, 3, 3, 3}, 7, 7, null,null);
        Controller controller = new Controller();

        // Removes both astronauts
        centralHousingUnit.removeAstronauts();
        centralHousingUnit.removeAstronauts();

        // Now there are 0 astronauts
        assertEquals(0, centralHousingUnit.countPassengers());

        // Tries to remove an astronaut because of an epidemic
        centralHousingUnit.epidemicAstronauts(controller);

        // Checks that no astronauts were removed and the error message was printed
        assertEquals(0, centralHousingUnit.countPassengers());
    }
    @Test
    public void testSetAstronauts_AddsTwoAstronauts() {
        CentralHousingUnit unit = new CentralHousingUnit(new int[]{3, 3, 3, 3}, 0, 0, null, null);
        assertEquals(2, unit.countPassengers()); // start

        unit.setAstronauts();  // +2
        assertEquals(4, unit.countPassengers());

        unit.setAstronauts();  // +2
        assertEquals(6, unit.countPassengers());
    }
    @Test
    public void testGetSymbol_ReturnsO() {
        CentralHousingUnit unit = new CentralHousingUnit(new int[]{3, 3, 3, 3}, 0, 0, null, null);
        assertEquals("O", unit.getSymbol());
    }

}