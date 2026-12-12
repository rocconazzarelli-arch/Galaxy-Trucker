package Model;

import Controller.Controller;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {
    private Player player;
    private PlayerBoard board;
    private Rocket rocket;

    @BeforeEach
    void setUp() {
        board = new PlayerBoard(null, new Controller());
        rocket = new Rocket(null);
        player = new Player("Alice", 0.0, "RED", board, rocket);
    }

    @Test
    void setMyRocket() {

    }

    @Test
    void getNickname() {
        assertEquals("Alice", player.getNickname(), "Nickname should be 'Alice'");
    }

    @Test
    void getScore() {
        assertEquals(0.0, player.getScore(), "Initial score should be 0.0");
    }

    @Test
    void addScore() {
        player.addScore(10);
        assertEquals(10.0, player.getScore(), "Score should be updated to 10.0");
        player.addScore(5);
        assertEquals(15.0, player.getScore(), "Score should be updated to 15.0");
    }

    @Test
    void getColor() {
        assertEquals("RED", player.getColor(), "Color should be 'RED'");
    }

    @Test
    void testGetAndSetMyBoard() {
        PlayerBoard newBoard = new PlayerBoard(null,null);
        player.setMyBoard(newBoard);
        assertEquals(newBoard, player.getMyBoard(), "Board should be updated");
    }

    @Test
    void testGetAndSetMyRocket() {
        Rocket newRocket = new Rocket(player);
        player.setMyRocket(newRocket);
        assertEquals(newRocket, player.getMyRocket(), "Rocket should be updated");
    }


    @Test
    void testGetAndSetTileInHand() {
        Tile tile = new Tile(new int[]{1, 0, 1, 0}, 0, 0, null, "tile01");
        player.setTileInHand(tile);
        assertEquals(tile, player.getTileInHand(), "Tile in hand should match");

    }


    @Test
    void hasCompletedAssembly() {
        assertFalse(player.hasCompletedAssembly(), "Initial assembly should be false");
        player.setHasCompletedAssembly(true);
        assertTrue(player.hasCompletedAssembly(), "Assembly should be true after setting");

    }

}