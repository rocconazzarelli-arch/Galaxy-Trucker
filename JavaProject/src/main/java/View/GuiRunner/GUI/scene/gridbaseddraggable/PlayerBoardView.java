package View.GuiRunner.GUI.scene.gridbaseddraggable;

import Model.Player;
import Model.PlayerBoard;
import Model.Tile;
import Model.TileInfo;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;

import java.util.HashSet;
import java.util.Set;

public class PlayerBoardView {
    private GridPane gridPane;
    //private PlayerBoard playerBoard;
    private Pane visualBoard;
    private Set<String> posVietate;
    private String playerName;
    private TileInfo[][] matrix;


    public PlayerBoardView(Pane visualBoard, String nickname, TileInfo[][]matrix) {
        this.gridPane = new GridPane();
        //this.playerBoard = playerBoard;
        this.visualBoard = visualBoard;
        this.posVietate = new HashSet<>(Set.of(
                "0,0", "0,1", "1,0", "0,3", "1,6", "4,3", "0,5", "0,6"
        ));

        this.playerName = nickname;
        this.matrix = matrix;

        gridPane.setHgap(5);
        gridPane.setVgap(5);
    }

    public GridPane getGridPane() {
        return gridPane;
    }

//    public PlayerBoard getPlayerBoard() {
//        return playerBoard;
//    }

    public void updateMatrix(TileInfo [][]matrix) {
        this.matrix = matrix;
    }

    public TileInfo[][] getMatrix() {
        return matrix;
    }

    public Pane getVisualBoard() {
        return visualBoard;
    }

    public void placeTile(ImageTile imageTile, int row, int col) {
//        gridPane.add(imageTile, col, row); // JavaFX usa col, row
//        Tile logicTile = imageTile.getLogicTile();
//        logicTile.setRow(row);
//        logicTile.setCol(col);
//        logicTile.setPlayerBoard(playerBoard);
//
//        playerBoard.addTile(logicTile, row, col);
    }

    public Pane getBoardPane() {
        return visualBoard;
    }
}

