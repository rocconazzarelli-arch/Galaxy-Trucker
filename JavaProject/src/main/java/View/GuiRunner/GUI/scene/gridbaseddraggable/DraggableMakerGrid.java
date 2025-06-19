package View.GuiRunner.GUI.scene.gridbaseddraggable;

import javafx.scene.Node;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;

import java.util.HashSet;
import java.util.Set;

public class DraggableMakerGrid {
    private final int cellSize;
    private final int offsetX;
    private final int offsetY;
    private final Pane parentPane;
    private final Set<String> occupiedCells = new HashSet<>();

    public DraggableMakerGrid(Pane parentPane, int cellSize, int offsetX, int offsetY) {
        this.parentPane = parentPane;
        this.cellSize = cellSize;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
    }

    public void makeDraggable(Node node) {
        final Delta dragDelta = new Delta();

        final double[] startX = new double[1];
        final double[] startY = new double[1];

        node.setOnMousePressed(event -> {
            startX[0] = node.getLayoutX();
            startY[0] = node.getLayoutY();
            dragDelta.x = event.getSceneX() - node.getLayoutX();
            dragDelta.y = event.getSceneY() - node.getLayoutY();
        });

        node.setOnMouseDragged(event -> {
            node.setLayoutX(event.getSceneX() - dragDelta.x);
            node.setLayoutY(event.getSceneY() - dragDelta.y);
        });

        node.setOnMouseReleased((MouseEvent event) -> {
            double x = node.getLayoutX();
            double y = node.getLayoutY();

            int col = (int) Math.round((x - offsetX) / cellSize);
            int row = (int) Math.round((y - offsetY) / cellSize);
            String cellKey = row + "," + col;

            if (occupiedCells.contains(cellKey)) {
                // Se occupata, torna indietro
                node.setLayoutX(startX[0]);
                node.setLayoutY(startY[0]);
                return;
            }

            // Snappa
            double snappedX = offsetX + col * cellSize;
            double snappedY = offsetY + row * cellSize;
            node.setLayoutX(snappedX);
            node.setLayoutY(snappedY);

            // Segna la cella come occupata
            occupiedCells.add(cellKey);

            // Rimuovi tutti gli eventi → blocca definitivamente
            node.setOnMousePressed(null);
            node.setOnMouseDragged(null);
            node.setOnMouseReleased(null);
        });
    }

    private static class Delta {
        double x, y;
    }
}

