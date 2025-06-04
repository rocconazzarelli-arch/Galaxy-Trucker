package View.GuiRunner.GUI.scene.gridbaseddraggable;

import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class GridHandler {
    private final GridPane gridPane;

    public GridHandler(int rows, int cols, int cellSize) {
        gridPane = new GridPane();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                Rectangle cell = new Rectangle(cellSize, cellSize);
                cell.setFill(Color.TRANSPARENT);
                cell.setStroke(Color.LIGHTGRAY);
                gridPane.add(cell, j, i);
            }
        }
        gridPane.setLayoutX(0);
        gridPane.setLayoutY(0);
    }

    public GridPane getGridPane() {
        return gridPane;
    }
}

