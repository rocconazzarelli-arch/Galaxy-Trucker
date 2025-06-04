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

public class Controller {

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
        List<CellPosition> shipCells = List.of(
                new CellPosition(0, 2, 487, 81),
                new CellPosition(1, 1, 397, 171),
                new CellPosition(1, 2, 487, 171),
                new CellPosition(1, 3, 577, 171),
                new CellPosition(2, 0, 307, 261),
                new CellPosition(2, 1, 397, 261),
                new CellPosition(2, 2, 487, 261),
                new CellPosition(2, 3, 577, 261),
                new CellPosition(2, 4, 667, 261),
                new CellPosition(3, 1, 397, 351),
                new CellPosition(3, 2, 487, 351),
                new CellPosition(3, 3, 577, 351),
                new CellPosition(4, 2, 487, 441)
        );

        // 3. Griglia visiva
        for (CellPosition cell : shipCells) {
            Rectangle rect = new Rectangle(90, 90);
            rect.setLayoutX(cell.x);
            rect.setLayoutY(cell.y);
            rect.setStroke(Color.WHITE);
            rect.setFill(Color.color(1, 1, 1, 0.15));
            rootPane.getChildren().add(rect);
        }

        // 4. Snapper
        CustomGridSnapper snapper = new CustomGridSnapper(rootPane, shipCells);

        // --- Aggiunta tile centrale subito posizionata ---

        CellPosition centerCell = shipCells.get(shipCells.size() / 2);
        String centerTilePath = "/Images/Polytechnic/tiles/GT-new_tiles_16_for web33.jpg";
        Tile centerTile = new Tile(centerTilePath);
        centerTile.reveal();
        centerTile.setLayoutX(centerCell.x);
        centerTile.setLayoutY(centerCell.y);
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
            Tile previewTile = new Tile(path);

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
                        Tile draggedTile = new Tile(path);
                        draggedTile.reveal();
                        draggedTile.setLayoutX(100);
                        draggedTile.setLayoutY(100 + Math.random() * 300);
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






