package View.GuiRunner.GUI.scene;

import Controller.Controller;
import Message.DrawCardMessage;
import Model.*;
import View.GuiRunner.GUI.Gui;
import View.GuiRunner.GUI.PopUpManager;
import View.GuiRunner.GUI.SceneController;
import View.GuiRunner.GUI.scene.gridbaseddraggable.GameSceneBuilder;
import View.GuiRunner.GUI.scene.gridbaseddraggable.ImageTile;
import View.GuiRunner.GUI.scene.gridbaseddraggable.PlayerBoardView;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.util.*;
import java.util.function.Consumer;

public class FlightSceneController implements GenericSceneController {
    private static final int CELL_SIZE = 37;
    private final VBox root;
    private final Pane[] rocketSlots = new Pane[24];
    private final ImageView cardImageView;
    private static final List<FlowPane> playerReserves = new ArrayList<>();
    private static final Set<ImageTile> reserveTiles = new HashSet<>();
    private static final Set<ImageTile> lockedTiles = new HashSet<>();
    private static final List<AnchorPane> playerBoards = new ArrayList<>();
    private static final Map<String, PlayerBoardView> playerBoardViews = new HashMap<>();
    private static final Set<String> forbiddenCells = Set.of(
            "0,0", "0,1", "1,0", "0,3", "1,6", "4,3", "0,5", "0,6"
    );
    private static final Set<String> placedCells = new HashSet<>();
    private Gui gui;

    public FlightSceneController(Stage stage, Gui gui, List<String> players, Map<String, TileInfo[][]> matrix, Map<String, Integer> batteries, Map<String, Integer> cargo, Map<String, Integer> passengers, Map<String, Integer> aliens, Map<String, Double> points, boolean isLearningFlight) {
        SceneController.setActiveController(this);
        //String currentNickname = gui.getConnection().getNickname();
        String currentNickname= "Alice";

        root = new VBox(10);
        root.setStyle("-fx-padding: 10;");
        root.setAlignment(Pos.TOP_CENTER);

        BackgroundImage backgroundImage = new BackgroundImage(
                new Image(getClass().getResource("/Images/Polytechnic/background.jpg").toExternalForm(), 1500, 1500, false, true),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER, BackgroundSize.DEFAULT
        );
        root.setBackground(new Background(backgroundImage));

        String trackImagePath = isLearningFlight
                ? "/Images/Polytechnic/gameboardLF.png"
                : "/Images/GameBoard-FinalScore.png";

        ImageView trackImage = new ImageView(
                new Image(getClass().getResource(trackImagePath).toExternalForm())
        );

        trackImage.setFitWidth(600);
        trackImage.setFitHeight(400);
        trackImage.setPreserveRatio(false);

        Pane overlayPane = new Pane();
        overlayPane.setPrefSize(600, 400);

        double[][] positions = isLearningFlight
                ? new double[][] {
                {425, 77}, {475, 117}, {500, 192}, {470, 258},
                {420, 297}, {365, 317}, {310, 327}, {252, 327},
                {195, 317}, {140, 295}, {90, 255}, {62, 180},
                {93, 110}, {145, 78}, {200, 55}, {257, 47},
                {313, 47}, {370, 58}
        }
                : new double[][] {
                {440, 82}, {479, 112}, {507, 162}, {502, 218}, {471, 258}, {432, 288}, {392, 307},
                {345, 316}, {296, 321}, {253, 323}, {205, 314}, {165, 305}, {113, 280}, {79, 253},
                {54, 207}, {57, 150}, {86, 107}, {130, 74}, {172, 59}, {218, 50}, {262, 42},
                {308, 43}, {354, 49}, {396, 59}
    };

        for (int i = 0; i < positions.length; i++) {
            Pane slot = new Pane();
            slot.setPrefSize(33, 33);
            slot.setLayoutX(positions[i][0]);
            slot.setLayoutY(positions[i][1]);
            rocketSlots[i] = slot;
            overlayPane.getChildren().add(slot);
        }

        cardImageView = new ImageView();
        cardImageView.setFitWidth(98);
        cardImageView.setFitHeight(150);
        cardImageView.setLayoutX(251);
        cardImageView.setLayoutY(122);
        cardImageView.setPreserveRatio(true);
        overlayPane.getChildren().add(cardImageView);

        Group combinedGroup = new Group(trackImage, overlayPane);
        // Immagine retro mazzo
        ImageView deckBack;
        if (isLearningFlight) {
            // Retro blu delle carte del volo di prova
            deckBack = new ImageView(
                    new Image(getClass().getResource("/images/Polytechnic/cards/GT-cards_I_IT_0121.jpg").toExternalForm())
            );
        } else {
            // Retro normale delle carte (deck II, come stai usando ora)
            deckBack = new ImageView(
                    new Image(getClass().getResource("/Images/Polytechnic/cards/GT-cards_II_IT_0121.jpg").toExternalForm())
            );
        }
        deckBack.setFitHeight(150);
        deckBack.setPreserveRatio(true);

        deckBack.setFitHeight(150);
        deckBack.setPreserveRatio(true);

        VBox deckBox = new VBox(deckBack);
        deckBox.setAlignment(Pos.CENTER);
        deckBox.setSpacing(5);

        VBox drawnCardsBox = new VBox(5);
        drawnCardsBox.setAlignment(Pos.TOP_CENTER);
        drawnCardsBox.setStyle("-fx-background-color: rgba(0,0,0,0.4); -fx-padding: 5;");
        drawnCardsBox.setPrefWidth(100);

        //manda il messaggio
//        if (players.get(0).equals(currentNickname)) {
//            Platform.runLater(() -> {
//                PopUpManager.showYesNo(
//                        "Sei il primo nella corsa spaziale. Vuoi rivelare la prossima carta evento?",
//                        confirmed -> {
//                            if (confirmed) {
//                                gui.sendMessageGUI(new DrawCardMessage(currentNickname));
//                            }
//                        }
//                );
//            });
//        }


        HBox gameArea = new HBox(30);
        gameArea.setAlignment(Pos.CENTER);
        gameArea.getChildren().addAll(deckBox, combinedGroup);  // Mazzo a sinistra


        HBox playerBoardsBox = new HBox(20);
        playerBoardsBox.setAlignment(Pos.CENTER);

        //Metto la playerboard del giocatore della gui per primo
        players.sort((n1, n2) -> {
            if (n1.equals(currentNickname)) return -1;
            if (n2.equals(currentNickname)) return 1;
            return 0;
        });


        //non viene usata?
        List<CellPosition> player1ShipCells = new ArrayList<>();
        int gridOffsetX = 14;
        int gridOffsetY = 10;
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 7; col++) {
                String key = row + "," + col;
                if (!forbiddenCells.contains(key)) {
                    int x = gridOffsetX + col * CELL_SIZE;
                    int y = gridOffsetY + row * CELL_SIZE;
                    player1ShipCells.add(new CellPosition(row, col, x, y));
                }
            }
        }

        HBox playerBoardsPane = new HBox(10);
        playerBoardsPane.setStyle("-fx-alignment: center;");

        String[] fixedTilePaths = {
                "GT-new_tiles_16_for web33.jpg",
                "GT-new_tiles_16_for web34.jpg",
                "GT-new_tiles_16_for web52.jpg",
                "GT-new_tiles_16_for web61.jpg"
        };


        for (String player : players) {
            TileInfo[][] playerMatrix = matrix.get(player);
            StackPane shipPane = createShipPaneFromMatrix(playerMatrix, isLearningFlight);

            // Crea la view logica + visuale
            PlayerBoardView view = new PlayerBoardView((Pane) shipPane.getChildren().get(1), player, playerMatrix);
            playerBoardViews.put(player, view);

            // Label con il nome del giocatore
            Label name = new Label(player);
            name.setStyle("-fx-text-fill: black; -fx-font-size: 14;");

            // Statistiche
            Label stats = new Label(generatePlayerStats(
                    view,
                    new FlowPane(),
                    batteries.get(player),
                    cargo.get(player),
                    passengers.get(player),
                    aliens.get(player),
                    points.get(player)
            ));
            stats.setStyle("-fx-text-fill: white; -fx-font-size: 12;");

            // Colonna grafica per ogni giocatore
            VBox playerColumn = new VBox(5, name, shipPane, stats);
            playerColumn.setAlignment(Pos.CENTER);

            // Aggiungi al contenitore di tutte le board
            playerBoardsBox.getChildren().add(playerColumn);

        }

        root.getChildren().addAll(gameArea, playerBoardsBox);
    }

    public VBox getRoot() {
        return root;
    }

    public void updateRocketPositions(String[] pathArray) {
        System.out.println("updateRocketPositions in Flight SceneController è partito");
        Platform.runLater(() -> {
            for (int i = 0; i < pathArray.length; i++) {
                Pane slot = rocketSlots[i];
                if (slot != null) {
                    slot.getChildren().clear();
                }


                if (pathArray[i] != null) {
                    String color = pathArray[i].toLowerCase();
                    Image rocketImage = new Image(getClass().getResourceAsStream("/images/rocket_" + color + ".png"));
                    ImageView rocket = new ImageView(rocketImage);
                    rocket.setFitWidth(28);
                    rocket.setFitHeight(28);
                    rocket.setPreserveRatio(true);
                    slot.getChildren().add(rocket);
                }
            }
        });
    }

    public void showCard(String cardImageString, int cardID) {
        try {
            String path = cardImageString;
            if (path == null) {
                System.err.println("⚠️ Immagine non trovata per cardId: " + cardID);
                return;
            }
            String fullPath = "/Images/Polytechnic/cards/" + path;
            Image image = new Image(getClass().getResourceAsStream(fullPath));
            cardImageView.setImage(image);

            // ✨ ANIMAZIONE: fade-in
            cardImageView.setOpacity(0);
            javafx.animation.FadeTransition ft = new javafx.animation.FadeTransition(javafx.util.Duration.millis(500), cardImageView);
            ft.setFromValue(0);
            ft.setToValue(1);
            ft.play();

        } catch (Exception e) {
            System.err.println("Errore nel caricamento della carta: " + e.getMessage());
        }
    }


    public void askYesNoQuestion(String question, Consumer<Boolean> callback) {
        PopUpManager.showYesNo(question, callback);
    }


    private static class CellPosition {
        int row, col, x, y;

        public CellPosition(int row, int col, int x, int y) {
            this.row = row;
            this.col = col;
            this.x = x;
            this.y = y;
        }
    }

    private String generatePlayerStats(PlayerBoardView board, FlowPane reserve, int batteries, int cargo, int passengers, int aliens, double points) {

        double reserved = reserve.getChildren().size() + points;

        return String.format("🔋 %d   📦 %d   👨‍ %d   👽 %d   ⭐ %.1f",
                batteries, cargo, passengers, aliens, reserved);
    }

    private void showDrawnCardPopup(Card card) {
        Stage popup = new Stage();
        popup.setTitle("Carta pescata");

        String imagePath = "/Images/Polytechnic/cards/" + card.getImagePath();

        ImageView cardImage = new ImageView(
                new Image(getClass().getResource(imagePath).toExternalForm())
        );

        cardImage.setFitHeight(400);
        cardImage.setPreserveRatio(true);

        VBox box = new VBox(cardImage);
        box.setStyle("-fx-background-color: black; -fx-padding: 10;");
        box.setAlignment(Pos.CENTER);

        Scene scene = new Scene(box);
        popup.setScene(scene);
        popup.show();
    }

    private void populateBoardVisualsFromLogic(Pane container, TileInfo[][] matrix) {

        for (int row = 0; row < matrix.length; row++) {
            for (int col = 0; col < matrix[0].length; col++) {
                TileInfo info = matrix[row][col];
                if (info != null && info.getImageId() != null && !info.getImageId().isEmpty()) {
                    String imagePath = "/Images/Polytechnic/tiles/" + info.getImageId();
                    if (getClass().getResource(imagePath) == null) {
                        System.err.println("⚠️ Immagine non trovata: " + imagePath + " alla posizione [" + row + "," + col + "]");
                        continue;
                    }

                    ImageTile guiTile = new ImageTile(imagePath);
                    guiTile.reveal();
                    guiTile.setFitWidth(37);
                    guiTile.setFitHeight(37);

                    int degrees = (info.getRotations() % 4) * 90;
                    guiTile.setRotate(degrees);

                    int x = 10 + (col - 4) * 37;
                    int y = 8 + (row - 5) * 37;

                    guiTile.setLayoutX(x);
                    guiTile.setLayoutY(y);
                    guiTile.setDisable(true);

                    container.getChildren().add(guiTile);
                }
            }
        }
    }

    private StackPane createShipPaneFromMatrix(TileInfo[][] matrix, boolean isLearningFlight) {
        double tileSize = 40;
        Pane visualLayer = new Pane(); // Dove metti le ImageTile
        visualLayer.setPrefSize(7 * tileSize, 5 * tileSize);

        // Popola con le tile visive
        populateBoardVisualsFromLogic(visualLayer, matrix);

        // Sfondo visivo
        AnchorPane boardBackgroundPane = new AnchorPane();
        boardBackgroundPane.setPrefSize(7 * tileSize, 5 * tileSize);

        String imagePath = isLearningFlight
                ? "/Images/Polytechnic/cardboard/cardboard-1.jpg"
                : "/Images/Polytechnic/cardboard/cardboard-1b.jpg";

        BackgroundImage boardBackground = new BackgroundImage(
                new Image(getClass().getResource(imagePath).toExternalForm()),
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(7 * tileSize, 5 * tileSize, false, false, false, false)
        );
        boardBackgroundPane.setBackground(new Background(boardBackground));

        StackPane shipStack = new StackPane();
        shipStack.setPrefSize(7 * tileSize, 5 * tileSize);
        shipStack.getChildren().addAll(boardBackgroundPane, visualLayer);
        return shipStack;
    }




    public void refreshPlayerView(List<String>players, Map<String, TileInfo[][]> matrix, Map<String, Integer> batteries, Map<String, Integer> cargo, Map<String, Integer> passengers, Map<String, Integer> aliens, Map<String, Double> points) {

        System.out.println("Inizia refresh playerview");
        Platform.runLater(() -> {
            for (String nickname : players) {
                PlayerBoardView view = playerBoardViews.get(nickname);
                if (view == null) {
                    System.err.println("⚠️ Nessuna PlayerBoardView trovata per: " + nickname);
                    return;
                }

                Pane visualBoard = view.getVisualBoard();

                visualBoard.getChildren().removeIf(node -> node instanceof ImageTile);

                populateBoardVisualsFromLogic(visualBoard, matrix.get(nickname));

                VBox playerColumn = null;
                for (Node node : ((HBox) root.getChildren().get(1)).getChildren()) {
                    if (node instanceof VBox column) {
                        for (Node child : column.getChildren()) {
                            if (child instanceof Label label && label.getText().equals(nickname)) {
                                playerColumn = column;
                                break;
                            }
                        }
                    }
                }

                if (playerColumn != null && playerColumn.getChildren().size() >= 3) {
                    Label statsLabel = (Label) playerColumn.getChildren().get(2); // stats sono in fondo
                    statsLabel.setText(generatePlayerStats(view, new FlowPane(), batteries.get(nickname), cargo.get(nickname), passengers.get(nickname), aliens.get(nickname), points.get(nickname)));
                }
            }
        });
    }

    //Generic confirmation/error message
    public void showConfirmation(String message){
        Platform.runLater(() -> PopUpManager.showToast(root, message, false));
    }

    public void showError(String message){
        Platform.runLater(() -> PopUpManager.showToast(root, message, true));
    }

}








