package Controller;

import junit.framework.TestCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import Model.*;
import Message.*;
import RMI.*;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class ControllerTest extends TestCase {
    /**
     * Test that...
     */
    public void testStartBuildPhase() {
        // Preparo un Game vuoto per ogni test
        Gameboard gameboard = new Gameboard(new ArrayList<Rocket>(), null);
        Deck deck = new Deck();
        Game game = new Game(4, deck, gameboard); // Esempio: 4 giocatori
        Controller controller = new Controller(game);

        // Preparo dei Player fittizi
        Player p1 = new Player("Alice", 0.0, "Red", null, null);
        Player p2 = new Player("Bob", 0.0, "Blue", null, null);
        Player p3 = new Player("Charlie", 0.0, "Yellow", null, null);
        Player p4 = new Player("Dana", 0.0, "Green", null, null);

        game.getBoard().addRocket(new Rocket(p1,0,0) );
        game.getBoard().addRocket(new Rocket(p2,0,0));
        game.getBoard().addRocket(new Rocket(p3,0,0));
        game.getBoard().addRocket(new Rocket(p4,0,0));



        controller.startBuildPhase();

        // Chiamo il metodo
        controller.startBuildPhase();

        // Verifico lo stato del gioco a mano
        if (game.getGameState() == GameState.BUILDING) {
            System.out.println("✅ Test Passed: Game is in BUILDING state.");
        } else {
            System.out.println("❌ Test Failed: Game is NOT in BUILDING state.");
        }
    }

}