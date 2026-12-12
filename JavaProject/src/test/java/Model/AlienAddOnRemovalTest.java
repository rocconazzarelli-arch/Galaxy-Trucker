package Model;

import Controller.Controller;
import Message.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * An alien lives as long as its cabin touches an add-on of its color, on any side and at the edge of the board too.
 */
class AlienAddOnRemovalTest {

    private PlayerBoard board;
    private Controller controller;

    @BeforeEach
    void newShip() {
        Game game = new Game(0, null, null);
        game.setGameState(GameState.FLIGHT);
        controller = new Controller(game) {
            @Override
            public void update(Message message) {
            }
        };
        Rocket rocket = new Rocket(null);
        Player player = new Player("Vega", 0.0, "GREEN", null, rocket);
        board = new PlayerBoard(player, controller);
        player.setMyBoard(board);
        rocket.setRocketPlayer(player);
        for (int row = 7; row <= 9; row++) {
            for (int col = 7; col <= 10; col++) {
                if (board.getMatrixTile(row, col) == null) put(new Pipe(new int[]{3, 3, 3, 3}, row, col, board, null));
            }
        }
    }

    private void put(Tile tile) {
        board.getMatrixBoard()[tile.getRow()][tile.getCol()] = tile;
    }

    private void addOn(int row, int col, AlienColor color) {
        put(new AlienAddOn(new int[]{3, 3, 3, 3}, row, col, board, null, color));
    }

    private HousingUnit cabin(int row, int col) {
        HousingUnit unit = new HousingUnit(new int[]{3, 3, 3, 3}, row, col, board, null);
        put(unit);
        return unit;
    }

    /** The add-on is left, right, above and below the cabin; then both are on the edges of the board. */
    @ParameterizedTest
    @CsvSource({"8,8,8,9", "8,9,8,8", "8,8,9,8", "9,8,8,8", "9,8,9,9", "9,9,9,8", "8,10,9,10", "9,10,8,10"})
    void theAlienDiesWithItsAddOn(int addOnRow, int addOnCol, int row, int col) {
        addOn(addOnRow, addOnCol, AlienColor.PURPLE);
        HousingUnit unit = cabin(row, col);
        unit.addAlien(AlienColor.PURPLE, controller);
        assertTrue(unit.hasAlien());
        board.resetPassengers();
        int before = board.getPassengersPower();

        board.deleteTile(addOnRow, addOnCol);

        assertNull(board.getMatrixTile(addOnRow, addOnCol));
        assertFalse(unit.hasAlien());
        assertEquals(before - 2, board.getPassengersPower());
        assertEquals(board.checkPassengersPower(), board.getPassengersPower());
    }

    @Test
    void theAlienSurvivesIfAnotherAddOnOfItsColorIsLeft() {
        addOn(8, 8, AlienColor.BROWN);
        addOn(8, 10, AlienColor.BROWN);
        HousingUnit unit = cabin(8, 9);
        unit.addAlien(AlienColor.BROWN, controller);

        board.deleteTile(8, 8);
        assertTrue(unit.hasAlien());
        board.deleteTile(8, 10);
        assertFalse(unit.hasAlien());
    }

    @Test
    void theOtherColorAndTheAstronautsAreNotTouched() {
        addOn(8, 8, AlienColor.BROWN);
        addOn(8, 10, AlienColor.PURPLE);
        HousingUnit alien = cabin(8, 9), astronauts = cabin(9, 8);
        alien.addAlien(AlienColor.PURPLE, controller);
        astronauts.addAstronauts();

        board.deleteTile(8, 8);

        assertTrue(alien.hasAlien());
        assertEquals(2, astronauts.countPassengers());
    }

    @Test
    void aCabinInTheCornerFindsItsAddOn() {
        addOn(9, 9, AlienColor.PURPLE);
        assertEquals(List.of(AlienColor.PURPLE), cabin(9, 10).checkAlienAddOn());
    }
}
