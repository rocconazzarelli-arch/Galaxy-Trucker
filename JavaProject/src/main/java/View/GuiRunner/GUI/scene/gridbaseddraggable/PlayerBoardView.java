package View.GuiRunner.GUI.scene.gridbaseddraggable;

import Model.TileInfo;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;

import java.util.HashSet;
import java.util.Set;

/**
 * Represents the visual and logical structure of a player's board.
 * Holds a matrix of tiles and a pane for rendering the ship.
 */
public class PlayerBoardView {
    private GridPane gridPane;
    private Pane visualBoard;
    private Set<String> posVietate;
    private String playerName;
    private TileInfo[][] matrix;

    /**
     * Constructs a PlayerBoardView with a visual pane, player name, and tile matrix.
     *
     * @param visualBoard the pane where tiles are displayed
     * @param nickname the name of the player
     * @param matrix the logical structure of the player's ship
     */
    public PlayerBoardView(Pane visualBoard, String nickname, TileInfo[][]matrix) {
        this.gridPane = new GridPane();
        this.visualBoard = visualBoard;
        this.posVietate = new HashSet<>(Set.of(
                "0,0", "0,1", "1,0", "0,3", "1,6", "4,3", "0,5", "0,6"
        ));

        this.playerName = nickname;
        this.matrix = matrix;

        gridPane.setHgap(5);
        gridPane.setVgap(5);
    }

    /**
     * Returns the matrix of tiles representing the player's ship.
     *
     * @return the tile matrix
     */
    public TileInfo[][] getMatrix() {
        return matrix;
    }

    /**
     * Returns the visual pane where the ship is rendered.
     *
     * @return the JavaFX Pane for this board
     */
    public Pane getVisualBoard() {
        return visualBoard;
    }

}

