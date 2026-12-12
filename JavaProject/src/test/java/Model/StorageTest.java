package Model;
import Controller.Controller;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class StorageTest {

    @Test
    public void testAddCargo() {
        // Set up the player and board for the storage
        Controller controller = new Controller();
        Player player = new Player("Alice", 0.0, "RED", null, new Rocket(null));
        PlayerBoard playerBoard = new PlayerBoard(player, controller);
        Storage storage = new Storage(new int[]{3, 3, 3, 3}, 5, 5, playerBoard,null, 3, true); // Capacity of 3, can hold red cargo

        // Add a cargo of type 4 (red)
        assertTrue(storage.addCargo(4), "Red cargo should be added successfully");

        // Try to add a cargo of type 3 (yellow)
        assertTrue(storage.addCargo(3), "Yellow cargo should be added successfully");

        // Try to add another cargo of type 2 (green)
        assertTrue(storage.addCargo(2), "Green cargo should be added successfully");

        // Try to add a cargo of type 1 (blue) - This should fail because storage is full
        assertFalse(storage.addCargo(1), "Blue cargo should fail to add since the storage is full");
    }

    @Test
    public void testCheckCapacity() {
        // Setup player and storage with a capacity of 3
        Controller controller = new Controller();
        Player player = new Player("Bob", 0.0, "BLUE", null, new Rocket(null));
        PlayerBoard playerBoard = new PlayerBoard(player, controller);
        Storage storage = new Storage(new int[]{3, 3, 3, 3}, 6, 7, playerBoard,null, 3, true);

        // Initially, storage is empty, so capacity should be 3
        assertEquals(3, storage.checkCapacity(), "Initial capacity should be 3");

        // Add some cargo
        storage.addCargo(4); // Red cargo
        storage.addCargo(2); // Green cargo

        // After adding two cargoes, capacity should be 1
        assertEquals(1, storage.checkCapacity(), "Capacity should be 1 after adding two cargoes");
    }

    @Test
    public void testCheckRed() {
        // Setup storage that can hold red cargo
        Controller controller = new Controller();
        Player player = new Player("Bob", 0.0, "BLUE", null, new Rocket(null));
        PlayerBoard playerBoard = new PlayerBoard(player, controller);
        Storage storage = new Storage(new int[]{3, 3, 3, 3}, 7, 8, playerBoard,null, 5, true); // Can hold red cargo

        // Assert that storage can hold red cargo
        assertTrue(storage.checkRed(), "Storage should be able to hold red cargo");

        // Setup storage that cannot hold red cargo
        Storage storage2 = new Storage(new int[]{3, 3, 3, 3}, 9, 9, playerBoard,null, 5, false); // Cannot hold red cargo

        // Assert that storage cannot hold red cargo
        assertFalse(storage2.checkRed(), "Storage should not be able to hold red cargo");
    }

    @Test
    public void testCheckTotalValue() {
        // Set up the storage
        Controller controller = new Controller();
        Player player = new Player("Alice", 0.0, "RED", null, new Rocket(null));
        PlayerBoard playerBoard = new PlayerBoard(player, controller);
        Storage storage = new Storage(new int[]{3, 3, 3, 3}, 5, 5, playerBoard,null, 5, true);

        // Add some cargos to the storage
        storage.addCargo(4); // Red cargo
        storage.addCargo(3); // Yellow cargo
        storage.addCargo(1); // Blue cargo

        // The total value should be 4 + 3 + 1 = 8
        assertEquals(8, storage.checkTotalValue(), "Total value should be the sum of cargo values (4 + 3 + 1 = 8)");
    }

    @Test
    public void testRemoveCargo() {
        // Set up the storage and add cargo
        Controller controller = new Controller();
        Player player = new Player("Bob", 0.0, "BLUE", null, new Rocket(null));
        PlayerBoard playerBoard = new PlayerBoard(player, controller);
        Storage storage = new Storage(new int[]{3, 3, 3, 3}, 6, 7, playerBoard,null, 3, true);

        storage.addCargo(4); // Red cargo
        storage.addCargo(3); // Yellow cargo
        storage.addCargo(1); // Blue cargo

        // Try to remove a yellow cargo
        assertTrue(storage.removeCargo(3), "Yellow cargo should be removed successfully");

        // Try to remove a cargo that doesn't exist (Green cargo)
        assertFalse(storage.removeCargo(2), "Green cargo does not exist, so it cannot be removed");

        // Remove the last cargo
        assertTrue(storage.removeCargo(1), "Blue cargo should be removed successfully");

        // After removing two cargos, check the remaining cargos
        assertEquals(1, storage.getCargoValues().size(), "There should be one cargo left in storage");
        assertTrue(storage.getCargoValues().contains(4), "Only red cargo should remain in storage");
    }

    @Test
    void testSymbol() {
        PlayerBoard dummyBoard = new PlayerBoard(new Player("Anita",0.0,null,null,null), null);
        Tile redStorage = new Storage(new int[]{1, 0, 1, 0}, 1, 2, dummyBoard, "redStorage", 3, true);
        Tile noRedStorage = new Storage(new int[]{1, 1, 1, 1}, 2, 3, dummyBoard, "noRed", 2, false);

        assertEquals("C", redStorage.getSymbol());
        assertEquals("C", noRedStorage.getSymbol());
    }
}