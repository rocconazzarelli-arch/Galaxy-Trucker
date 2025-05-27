package Model;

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

        // Verifica che la tile pescata non sia nulla
        assertNotNull(drawnTile);

        System.out.println("After) size: "+ game.getFaceDownTiles().size());
    }

    @Test
    void testGetPlayerByNickname_Found() {
        // Creiamo un oggetto Game e aggiungiamo due giocatori
        Game game = new Game(2, null, null);

        game.newPlayer("Alice");
        game.newPlayer("Bob");

        // Testa se il metodo restituisce correttamente Alice
        Player foundPlayer = game.getPlayerByNickname("Alice");
        assertEquals("Alice", foundPlayer.getNickname(), "The player should be Alice");
    }

    @Test
    void testGetPlayerByNickname_NotFound() throws NoSuchElementException {
        // Creiamo un oggetto Game ma senza aggiungere giocatori
        Game game = new Game(2, null, null);

        // Testa se il metodo solleva un'eccezione per un nickname inesistente
        assertThrows(NoSuchElementException.class, () -> {
            game.getPlayerByNickname("Alice");
        }, "Expected to throw NoSuchElementException when player is not found");
    }

    @Test
    void initializeGameBoard() {
        Game game = new Game(2, null, null);
        game.newPlayer("Alice");
        game.newPlayer("Bob");

        // Inizializza la board
        game.initializeGameBoard();

        // Verifica che la board sia stata inizializzata correttamente
        assertNotNull(game.getBoard(), "Game board should be initialized.");
        assertEquals(2, game.getBoard().getRocketArray().size(), "There should be 2 rockets in the rocket array.");
    }

    @Test
    void newPlayer() {
        Game game = new Game(2, null, null);
        String nickname = "Alice";
        Player player = game.newPlayer(nickname);

        // Verifica che il giocatore sia stato creato correttamente
        assertNotNull(player, "Player should not be null.");
        assertEquals(nickname, player.getNickname(), "Player's nickname should match the input.");
        assertNotNull(player.getMyRocket(), "Player's rocket should be initialized.");
        assertNotNull(player.getMyBoard(), "Player's board should be initialized.");
    }

    @Test
    void getAvailableColors() {
        Game game = new Game(2, null, null);
        game.newPlayer("Alice");
        Player p = game.getPlayerByNickname("Alice");

        // Verifica che il colore di "Alice" sia escluso dalla lista dei colori disponibili
        System.out.println("Alice color: "+ p.getColor());
        List<String> availableColors = game.getAvailableColors();
        System.out.println("Available colors: "+ availableColors);
    }

    @Test
    void isNicknameTaken() {
        Game game = new Game(2, null, null);
        game.addToLobby("Alice");

        // Verifica che "Alice" sia un nickname già preso
        assertTrue(game.isNicknameTaken("Alice"), "The nickname Alice should be taken.");
        assertFalse(game.isNicknameTaken("Bob"), "The nickname Bob should not be taken.");
    }

    @Test
    void testAddFromLobbyToGame() throws Exception {
        Game game = new Game(2, null, null);
        game.setMaxPlayers(2);

        // Aggiungi giocatori alla lobby
        game.addToLobby("Alice");
        game.addToLobby("Bob");

        // Verifica che i giocatori vengano spostati nel gioco
        game.addFromLobbyToGame();

        // Verifica che i giocatori siano ora nel gioco
        assertEquals(2, game.getPlayersList().size(), "There should be 2 players in the game.");
        assertTrue(game.getPlayersList().stream().anyMatch(p -> p.getNickname().equals("Alice")), "Alice should be in the game.");
        assertTrue(game.getPlayersList().stream().anyMatch(p -> p.getNickname().equals("Bob")), "Bob should be in the game.");
    }

    @Test
    void testAddFromLobbyToGame_LobbyNotFull() {
        Game game = new Game(2, null, null);

        // Aggiungi solo un giocatore
        game.addToLobby("Alice");

        // Verifica che un'eccezione venga sollevata
        assertThrows(Exception.class, () -> game.addFromLobbyToGame(), "Exception should be thrown when the lobby is not full.");
    }

    @Test
    void isValidNickname() {
        // Verifica che il nickname valido restituisca true
        assertTrue(Game.isValidNickname("ValidNick1"), "Valid nickname should return true.");

        // Verifica che il nickname non valido restituisca false
        assertFalse(Game.isValidNickname("a"), "Nickname too short should return false.");
        assertFalse(Game.isValidNickname("!nv@l1d"), "Nickname with special characters should return false.");
    }
}