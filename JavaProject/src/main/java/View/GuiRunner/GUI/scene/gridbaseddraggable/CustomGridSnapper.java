package View.GuiRunner.GUI.scene.gridbaseddraggable;

import javafx.scene.Node;
import javafx.scene.layout.Pane;

import java.util.List;

public class CustomGridSnapper {
    private final Pane parentPane;
    private final List<CellPosition> validCells;

    public CustomGridSnapper(Pane parentPane, List<CellPosition> validCells) {
        this.parentPane = parentPane;
        this.validCells = validCells;
    }

    public void makeDraggable(Node node) {
        final Delta dragDelta = new Delta();
        final double[] startX = new double[1];
        final double[] startY = new double[1];

        node.setOnMousePressed(event -> {
            if (node instanceof Tile tile && tile.isFrozen()) {
                event.consume();
                System.out.println("Drag blocked: tile frozen");
                return;
            }
            startX[0] = node.getLayoutX();
            startY[0] = node.getLayoutY();
            dragDelta.x = event.getSceneX() - node.getLayoutX();
            dragDelta.y = event.getSceneY() - node.getLayoutY();
        });

        node.setOnMouseDragged(event -> {
            if (node instanceof Tile tile && tile.isFrozen()) {
                event.consume();
                System.out.println("Drag blocked: tile frozen");
                return;
            }
            node.setLayoutX(event.getSceneX() - dragDelta.x);
            node.setLayoutY(event.getSceneY() - dragDelta.y);
        });

        node.setOnMouseReleased(event -> {
            if (node instanceof Tile tile && tile.isFrozen()) {
                event.consume();
                System.out.println("Release blocked: tile frozen");
                return;
            }

            CellPosition nearest = getNearestCell(node.getLayoutX(), node.getLayoutY());

            if (nearest == null) {
                node.setLayoutX(startX[0]);
                node.setLayoutY(startY[0]);
                System.out.println("No snap: revert to start");
                return;
            }

            node.setLayoutX(nearest.x);
            node.setLayoutY(nearest.y);

            if (node instanceof Tile tile2) {
                tile2.freeze();
                System.out.println("Tile frozen after snap");
            }

            startX[0] = nearest.x;
            startY[0] = nearest.y;

            node.setOnMousePressed(null);
            node.setOnMouseDragged(null);
            node.setOnMouseReleased(null);
        });
    }

    public CellPosition getNearestCell(double x, double y) {
        CellPosition nearest = null;
        double minDistance = Double.MAX_VALUE;

        for (CellPosition cell : validCells) {
            double dist = Math.hypot(cell.x - x, cell.y - y);
            if (dist < minDistance && dist < 50) {
                minDistance = dist;
                nearest = cell;
            }
        }

        return nearest;
    }

    private static class Delta {
        double x, y;
    }
}





