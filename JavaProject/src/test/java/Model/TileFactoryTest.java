package Model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TileFactoryTest {

    @Test
    void testCreateDrillTile() {
        PlayerBoard board = new PlayerBoard(new Player("Anita",0.0, null,null,null),null); // Costruttore vuoto funzionante
        String filename = "GT-new_tiles_16_for web101.jpg"; // Drill
        Tile tile = TileFactory.createTile(filename, 2, 3, board);

        assertNotNull(tile);
        assertTrue(tile instanceof Drill);
        assertEquals(2, tile.getRow());
        assertEquals(3, tile.getCol());
        assertEquals(board, tile.getPlayerBoard());
        assertEquals(filename, tile.getImageId());
    }

    @Test
    void testCreateStorageTile() {
        PlayerBoard board = new PlayerBoard(new Player("Anita",0.0, null,null,null),null); // Costruttore vuoto funzionante

        String filename = "GT-new_tiles_16_for web24.jpg"; // Storage
        Tile tile = TileFactory.createTile(filename, 1, 1, board);

        assertNotNull(tile);
        assertTrue(tile instanceof Storage);
        Storage storage = (Storage) tile;
        assertEquals(2, storage.checkCapacity() + storage.getCargoValues().size()); // Controllo la capacità iniziale
        assertFalse(storage.checkRed());
    }

    @Test
    void testCreatePowerCenterTile() {
        PlayerBoard board = new PlayerBoard(new Player("Anita",0.0, null,null,null),null); // Costruttore vuoto funzionante

        String filename = "GT-new_tiles_16_for web4.jpg"; // PowerCenter
        Tile tile = TileFactory.createTile(filename, 0, 0, board);

        assertNotNull(tile);
        assertTrue(tile instanceof PowerCenter);
        assertEquals(filename, tile.getImageId());
    }

    @Test
    void testCreateAlienAddOnTile() {
        PlayerBoard board = new PlayerBoard(new Player("Anita",0.0, null,null,null),null); // Costruttore vuoto funzionante

        String filename = "GT-new_tiles_16_for web137.jpg"; // AlienAddOn
        Tile tile = TileFactory.createTile(filename, 4, 4, board);

        assertNotNull(tile);
        assertTrue(tile instanceof AlienAddOn);
        AlienAddOn addon = (AlienAddOn) tile;
        assertEquals(AlienColor.BROWN, addon.getColor());
    }

    @Test
    void testCreateTileUnsupportedFilename() {
        PlayerBoard board = new PlayerBoard(new Player("Anita",0.0, null,null,null),null); // Costruttore vuoto funzionante

        String invalidFilename = "non_existing_tile.jpg";
        Tile tile = TileFactory.createTile(invalidFilename, 0, 0, board);

        assertNull(tile);
    }

    @Test
    void testIsSupported() {
        PlayerBoard board = new PlayerBoard(new Player("Anita",0.0, null,null,null),null); // Costruttore vuoto funzionante

        assertTrue(TileFactory.isSupported("GT-new_tiles_16_for web26.jpg")); // esiste
        assertFalse(TileFactory.isSupported("invalid_name.jpg")); // non esiste
    }

    @Test
    void testCloneConnectorsIndependently() {
        PlayerBoard board = new PlayerBoard(new Player("Anita",0.0, null,null,null),null); // Costruttore vuoto funzionante

        String filename = "GT-new_tiles_16_for web16.jpg";
        Tile original = TileFactory.createTile(filename, 0, 0, board);
        Tile clone = TileFactory.createTile(filename, 1, 1, board);

        assertNotSame(original.getConnectors(), clone.getConnectors(), "Connectors must be cloned, not shared");
        assertArrayEquals(original.getConnectors(), clone.getConnectors(), "Values must be the same");
    }
}