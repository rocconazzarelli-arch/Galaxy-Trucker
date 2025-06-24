package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TileTest {
    private Tile tile;
    private PlayerBoard board;

    @BeforeEach
    void setUp() {
        board = new PlayerBoard(new Player("Anita", 0.0,"BLUE",null,null), null); // Supponendo che abbia costruttore vuoto
        int[] connectors = {1, 0, 2, 1};
        tile = new Tile(connectors, 2, 3, board, "tile01");
    }

    @Test
    void testInitialization() {
        assertEquals(2, tile.getRow());
        assertEquals(3, tile.getCol());
        assertEquals(board, tile.getPlayerBoard());
        assertArrayEquals(new int[]{1, 0, 2, 1}, tile.getConnectors());
        assertEquals("tile01", tile.getImageId());
    }

    @Test
    void testRotation() {
        tile.rotate();
        assertArrayEquals(new int[]{1, 1, 0, 2}, tile.getConnectors());
    }

    @Test
    void testSetters() {
        PlayerBoard newBoard = new PlayerBoard(new Player("Anita", 0.0,"BLUE",null,null), null); // Supponendo che abbia costruttore vuoto
        tile.setRow(5);
        tile.setCol(6);
        tile.setPlayerBoard(newBoard);

        assertEquals(5, tile.getRow());
        assertEquals(6, tile.getCol());
        assertEquals(newBoard, tile.getPlayerBoard());
    }

    @Test
    void testGetSymbolDefault() {
        assertEquals(" ", tile.getSymbol());
    }


    @Test
    void getImageId() {
    }



}