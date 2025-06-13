package View.GuiRunner.GUI.scene.gridbaseddraggable;

import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.List;

public class GridHandler {
    private final GridPane gridPane;

    public GridHandler(List<CellPosition> shipCells, int cellSize) {
        gridPane = new GridPane();

        for (CellPosition cell : shipCells) {
            Rectangle rect = new Rectangle(cellSize, cellSize);
            rect.setFill(Color.TRANSPARENT);
            rect.setStroke(Color.LIGHTGRAY);
            gridPane.add(rect, cell.getCol(), cell.getRow());
        }

        gridPane.setGridLinesVisible(false); // true for debugging
        gridPane.setLayoutX(0);
        gridPane.setLayoutY(0);
    }

    public GridPane getGridPane() {
        return gridPane;
    }
}

