package Model;

import Controller.Controller;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    @Test
    void drawTileFromFaceDown() {
        Game game = new Game(2, null, null);

        System.out.println("Before) size: "+ game.getFaceDownTiles().size());

        Tile drawnTile = game.drawTileFromFaceDown();

        // Checks that the drawn tile is not null
        assertNotNull(drawnTile);

        System.out.println("After) size: "+ game.getFaceDownTiles().size());
    }

    @Test
    void testGetPlayerByNickname_Found() {
        // Creates a Game and adds two players
        Game game = new Game(2, null, null);
        game.setController(new Controller(game));

        game.newPlayer("Alice");
        game.newPlayer("Bob");

        // Tests that the method returns Alice
        Player foundPlayer = game.getPlayerByNickname("Alice");
        assertEquals("Alice", foundPlayer.getNickname(), "The player should be Alice");
    }

    @Test
    void testGetPlayerByNickname_NotFound() throws NoSuchElementException {
        // Creates a Game without adding players
        Game game = new Game(2, null, null);

        // Tests that the method throws an exception for a nickname that does not exist
        assertThrows(NoSuchElementException.class, () -> {
            game.getPlayerByNickname("Alice");
        }, "Expected to throw NoSuchElementException when player is not found");
    }

    @Test
    void initializeGameBoard() {
        Game game = new Game(2, null, null);
        game.setController(new Controller(game));
        game.newPlayer("Alice");
        game.newPlayer("Bob");

        // Initialises the board
        game.initializeGameBoard();

        // Checks that the board was initialised correctly
        assertNotNull(game.getBoard(), "Game board should be initialized.");
        assertEquals(2, game.getBoard().getRocketArray().size(), "There should be 2 rockets in the rocket array.");
    }

    @Test
    void newPlayer() {
        Game game = new Game(2, null, null);
        game.setController(new Controller(game));
        String nickname = "Alice";
        Player player = game.newPlayer(nickname);

        // Checks that the player was created correctly
        assertNotNull(player, "Player should not be null.");
        assertEquals(nickname, player.getNickname(), "Player's nickname should match the input.");
        assertNotNull(player.getMyRocket(), "Player's rocket should be initialized.");
        assertNotNull(player.getMyBoard(), "Player's board should be initialized.");
    }

    @Test
    void getAvailableColors() {
        Game game = new Game(2, null, null);
        game.setController(new Controller(game));
        game.newPlayer("Alice");
        Player p = game.getPlayerByNickname("Alice");

        // Checks that Alice's colour is no longer in the list of available colours
        System.out.println("Alice color: "+ p.getColor());
        List<String> availableColors = game.getAvailableColors();
        System.out.println("Available colors: "+ availableColors);
        assertFalse(availableColors.contains(p.getColor()));
        assertEquals(3, availableColors.size());
    }

    @Test
    void isNicknameTaken() {
        Game game = new Game(2, null, null);
        game.addToLobby("Alice");

        // Checks that "Alice" is a nickname already taken
        assertTrue(game.isNicknameTaken("Alice"), "The nickname Alice should be taken.");
        assertFalse(game.isNicknameTaken("Bob"), "The nickname Bob should not be taken.");
    }

    @Test
    void testAddFromLobbyToGame() throws Exception {
        Game game = new Game(2, null, null);
        game.setController(new Controller(game));
        game.setMaxPlayers(2);

        // Adds players to the lobby
        game.addToLobby("Alice");
        game.addToLobby("Bob");

        // Checks that the players move into the game
        game.addFromLobbyToGame();

        // Checks that the players are now in the game
        assertEquals(2, game.getPlayersList().size(), "There should be 2 players in the game.");
        assertTrue(game.getPlayersList().stream().anyMatch(p -> p.getNickname().equals("Alice")), "Alice should be in the game.");
        assertTrue(game.getPlayersList().stream().anyMatch(p -> p.getNickname().equals("Bob")), "Bob should be in the game.");
    }

    @Test
    void testAddFromLobbyToGame_LobbyNotFull() {
        Game game = new Game(2, null, null);

        // Adds only one player
        game.addToLobby("Alice");

        // Checks that an exception is thrown
        assertThrows(Exception.class, () -> game.addFromLobbyToGame(), "Exception should be thrown when the lobby is not full.");
    }

    @Test
    void isValidNickname() {
        // Checks that a valid nickname returns true
        assertTrue(Game.isValidNickname("ValidNick1"), "Valid nickname should return true.");

        // Checks that an invalid nickname returns false
        assertFalse(Game.isValidNickname("a"), "Nickname too short should return false.");
        assertFalse(Game.isValidNickname("!nv@l1d"), "Nickname with special characters should return false.");
    }
}