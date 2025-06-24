package View.GuiRunner.GUI.scene.gridbaseddraggable;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.*;

public class Controller1 {

    @FXML
    private AnchorPane rootPane;

    @FXML
    public void initialize() {
        // 1. Sfondo plancia
        ImageView board = new ImageView(new Image(getClass().getResource("/Images/Polytechnic/cardboard/cardboard-1b.jpg").toExternalForm()));
        board.setFitWidth(937);
        board.setFitHeight(679);
        rootPane.getChildren().add(board);

        // 2. Celle valide
        int CELL_SIZE = 125;
        int[] xs = new int[7];
        int[] ys = new int[5];

        for (int i = 0; i < 7; i++) {
            xs[i] = 33 + i * CELL_SIZE;
        }
        for (int j = 0; j < 5; j++) {
            ys[j] = 28 + j * CELL_SIZE;
        }
        // -20 on each

        Set<String> blocked = Set.of(
                "0,0",
                "0,1",
                "1,0",
                "0,3",
                "1,6",
                "4,3"
        );

        List<CellPosition> shipCells = new ArrayList<>();

        for (int row = 0; row < ys.length; row++) {
            for (int col = 0; col < xs.length; col++) {
                String key = row + "," + col;

                Rectangle rect = new Rectangle(CELL_SIZE, CELL_SIZE);
                rect.setLayoutX(xs[col]);
                rect.setLayoutY(ys[row]);

                if (blocked.contains(key)) {
                    rect.setFill(Color.color(1, 0, 0, 0.2)); // 🔴 red = unavailable
                } else {
                    rect.setFill(Color.TRANSPARENT);
                    shipCells.add(new CellPosition(row, col, xs[col], ys[row]));
                }

                rect.setStroke(Color.TRANSPARENT);
                rootPane.getChildren().add(rect);
            }
        }



        // 3. Griglia visiva
        for (CellPosition cell : shipCells) {
            Rectangle rect = new Rectangle(CELL_SIZE, CELL_SIZE);
            rect.setLayoutX(cell.x);
            rect.setLayoutY(cell.y);
            rect.setStroke(Color.TRANSPARENT);
            rect.setFill(Color.TRANSPARENT);
            rootPane.getChildren().add(rect);
        }

        // 4. Snapper
        CustomGridSnapper snapper = new CustomGridSnapper(rootPane, shipCells, CELL_SIZE);


        CellPosition centerCell = null;
        for (CellPosition cell : shipCells) {
            if (cell.row == 2 && cell.col == 3) {
                centerCell = cell;
                break;
            }
        }
        String centerTilePath = "/Images/Polytechnic/tiles/GT-new_tiles_16_for web33.jpg";
        GuiTile centerTile = new GuiTile(centerTilePath);
        centerTile.reveal();
        centerTile.setLayoutX(centerCell.x);
        centerTile.setLayoutY(centerCell.y);
        centerTile.setFitWidth(CELL_SIZE);
        centerTile.setFitHeight(CELL_SIZE);
        centerTile.freeze();
        centerTile.setDisable(true);
        rootPane.getChildren().add(centerTile);

        // --- Fine aggiunta tile centrale ---

        // 5. Etichetta di stato
        Label statusLabel = new Label("Seleziona una tile da piazzare");
        statusLabel.setLayoutX(20);
        statusLabel.setLayoutY(10);
        statusLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: white; -fx-background-color: rgba(0,0,0,0.6); -fx-padding: 5;");
        rootPane.getChildren().add(statusLabel);

        // 6. Pool tile scrollabile
        FlowPane tileFlow = new FlowPane(10, 10);
        tileFlow.setPrefWrapLength(120);
        tileFlow.setPrefWidth(150);

        ScrollPane scrollPane = new ScrollPane(tileFlow);
        scrollPane.setPrefWidth(180);
        scrollPane.setPrefHeight(679);
        scrollPane.setLayoutX(937);
        scrollPane.setLayoutY(0);
        scrollPane.setFitToWidth(true);
        rootPane.getChildren().add(scrollPane);

        // 7. Lista nomi tile
        String[] tileFilenamesArray = new String[150];
        for (int i = 0; i < 150; i++) {
            tileFilenamesArray[i] = (i == 0) ? "GT-new_tiles_16_for web.jpg" : "GT-new_tiles_16_for web" + (i + 1) + ".jpg";
        }

        // 8. Gestione selezione tile
        final boolean[] tileSelected = {false};
        List<String> tileFilenames = new ArrayList<>(Arrays.asList(tileFilenamesArray));
        Collections.shuffle(tileFilenames);

        for (String filename : tileFilenames) {
            // Salta la tile già posizionata al centro
            if (filename.equals("GT-new_tiles_16_for web33.jpg")) {
                continue;
            }

            String path = "/Images/Polytechnic/tiles/" + filename;
            GuiTile previewTile = new GuiTile(path);
            previewTile.setFitWidth(CELL_SIZE);
            previewTile.setFitHeight(CELL_SIZE);

            previewTile.setOnMouseClicked(event -> {
                if (tileSelected[0]) {
                    statusLabel.setText("Posiziona prima la tile selezionata!");
                    return;
                }

                if (!previewTile.isRevealed()) {
                    previewTile.reveal();
                    statusLabel.setText("Tile rivelata! Vuoi piazzarla o tenerla in riserva?");
                } else {
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                    alert.setTitle("Seleziona azione");
                    alert.setHeaderText("Hai rivelato la tile");
                    alert.setContentText("Vuoi piazzarla o metterla in riserva?");

                    ButtonType place = new ButtonType("Piazza");
                    ButtonType reserve = new ButtonType("Metti in riserva");
                    alert.getButtonTypes().setAll(place, reserve);

                    Optional<ButtonType> result = alert.showAndWait();

                    if (result.isPresent() && result.get() == place) {
                        tileFlow.getChildren().remove(previewTile);
                        GuiTile draggedTile = new GuiTile(path);
                        draggedTile.reveal();
                        draggedTile.setLayoutX(100);
                        draggedTile.setLayoutY(100 + Math.random() * 300);
                        draggedTile.setFitWidth(CELL_SIZE);
                        draggedTile.setFitHeight(CELL_SIZE);
                        snapper.makeDraggable(draggedTile);
                        rootPane.getChildren().add(draggedTile);
                        tileSelected[0] = true;
                        statusLabel.setText("Trascina la tile sulla nave...");

                        draggedTile.setOnMouseReleased(e -> {
                            CellPosition nearest = snapper.getNearestCell(draggedTile.getLayoutX(), draggedTile.getLayoutY());
                            if (nearest != null) {
                                tileSelected[0] = false;
                                draggedTile.setOnMouseReleased(null);
                                statusLabel.setText("Seleziona una nuova tile da piazzare");
                                draggedTile.freeze();
                                draggedTile.setDisable(true);
                            }
                        });
                    } else {
                        statusLabel.setText("Tile mantenuta in riserva");
                    }
                }
            });

            tileFlow.getChildren().add(previewTile);
        }
    }
}






