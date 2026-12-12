package Model;

import Controller.Controller;
import Message.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Meteors against shields and cannons, from every side (1 = left, 2 = up, 3 = right, 4 = down).
 */
class MeteorShootTest {

    private static final int SMALL = 1, LARGE = 2;

    private PlayerBoard board;
    private Controller controller;
    private int shieldQuestions;

    @BeforeEach
    void newShip() {
        shieldQuestions = 0;
        Game game = new Game(0, null, null);
        game.setGameState(GameState.FLIGHT);
        controller = new Controller(game) {
            @Override
            public void update(Message message) {
            }

            @Override
            public CompletableFuture<Boolean> askUseShieldAsync(String name, int direction) {
                shieldQuestions++;
                return CompletableFuture.completedFuture(false);
            }
        };
        Rocket rocket = new Rocket(null);
        Player player = new Player("Vega", 0.0, "GREEN", null, rocket);
        board = new PlayerBoard(player, controller);
        player.setMyBoard(board);
        rocket.setRocketPlayer(player);
        for (int[] cell : new int[][]{{7, 6}, {7, 8}, {6, 7}, {8, 7}}) {
            put(new Pipe(new int[]{3, 3, 3, 3}, cell[0], cell[1], board, null), cell[0], cell[1], 0);
        }
        put(new PowerCenter(new int[]{3, 3, 3, 3}, 8, 8, board, null, 2), 8, 8, 0);
        board.setNumberBatteries();
    }

    private void put(Tile tile, int row, int col, int rotations) {
        for (int i = 0; i < rotations; i++) tile.rotate();
        board.getMatrixBoard()[row][col] = tile;
    }

    private int tiles() {
        return board.getAllTiles().size();
    }

    /** A new shield covers up and right; two rotations make it cover down and left. */
    @ParameterizedTest
    @CsvSource({"1,0,0", "2,0,1", "3,0,1", "4,0,0", "1,2,1", "2,2,0", "3,2,0", "4,2,1"})
    void onlyAShieldOnThatSideIsOffered(int direction, int rotations, int questions) {
        put(new Shield(new int[]{3, 3, 3, 3}, 6, 6, board, null), 6, 6, rotations);
        board.meteorShoot(SMALL, direction, 7, controller);
        assertEquals(questions, shieldQuestions);
    }

    /** The cannon is in the lane next to the one of the meteor, where the first tile is not a cannon. */
    @ParameterizedTest
    @CsvSource({"1,6,6,3", "1,8,6,3", "3,6,8,1", "3,8,8,1", "4,8,6,2", "4,8,8,2"})
    void aCannonInTheNextLaneDestroysALargeMeteor(int direction, int row, int col, int rotations) {
        put(new Drill(new int[]{3, 3, 3, 3}, row, col, board, null, 1), row, col, rotations);
        int before = tiles();
        board.meteorShoot(LARGE, direction, 7, controller);
        assertEquals(before, tiles());
    }

    @ParameterizedTest
    @CsvSource({"1,6,6,7,6", "3,6,8,7,8", "4,8,6,8,7"})
    void aCannonFacingElsewhereDoesNotHelp(int direction, int row, int col, int hitRow, int hitCol) {
        put(new Drill(new int[]{3, 3, 3, 3}, row, col, board, null, 1), row, col, 0); // fires up
        board.meteorShoot(LARGE, direction, 7, controller);
        assertNull(board.getMatrixTile(hitRow, hitCol));
    }

    /** From the front only a cannon in the same column counts. */
    @Test
    void fromTheFrontTheNextLaneDoesNotCount() {
        put(new Drill(new int[]{3, 3, 3, 3}, 6, 6, board, null, 1), 6, 6, 0);
        board.meteorShoot(LARGE, 2, 7, controller);
        assertNull(board.getMatrixTile(6, 7));
    }
}
