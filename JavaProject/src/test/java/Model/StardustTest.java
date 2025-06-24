package Model;

import Controller.Controller;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StardustTest {


    @Test
    void testPlayCardMovesRocketsAndSendsMessages() {
        Game game = new Game(2, null, null);
        Controller controller = new Controller(game);
        game.setController(controller);
        game.newPlayer("Alice");
        Player Alice = game.getPlayerByNickname("Alice");
        game.newPlayer("Bob");
        Player Bob = game.getPlayerByNickname("Bob");
        game.initializeGameBoard();
        game.initializeDeck();
        game.getBoard().setController(controller);

        controller.preparePlayerForGame(Alice);
        controller.preparePlayerForGame(Bob);

        Stardust card = new Stardust(null, 0, 0, 1, 42);
        card.playCard( game.getBoard(), controller);


        // Verifica movimento dei razzi (all'indietro)
        assertEquals(18, game.getRockets().get(0).getBoardLocation());
        assertEquals(15, game.getRockets().get(1).getBoardLocation());
    }
    @Test
    public void accept() {
    }
}