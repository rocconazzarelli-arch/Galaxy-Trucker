package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RocketTest {
    private Player player;
    private Rocket rocket;

    @BeforeEach
    void setUp() {
        Player newPlayer = new Player("Alice",0.0, null,null,null);
        rocket = new Rocket(player);
    }

    @Test
    void getRocketPlayer() {
    }

    @Test
    void setRocketPlayer() {
        Player newPlayer = new Player("Bob",0.0, null,null,null);
        rocket.setRocketPlayer(newPlayer);
        assertEquals(newPlayer, rocket.getRocketPlayer(), "Rocket player should be updated to Bob");

    }

    @Test
    void getNumRounds() {
    }

    @Test
    void setNumRounds() {
        rocket.setNumRounds(2);
        assertEquals(2, rocket.getNumRounds(), "Number of rounds should be updated to 2");
    }

    @Test
    void getBoardLocation() {
    }

    @Test
    void setBoardLocation() {
    }
}