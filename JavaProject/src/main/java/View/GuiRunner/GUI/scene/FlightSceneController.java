package View.GuiRunner.GUI.scene;

import Model.*;
import View.GuiRunner.GUI.Gui;
import View.GuiRunner.GUI.PopUpManager;
import View.GuiRunner.GUI.SceneController;
import View.GuiRunner.GUI.scene.gridbaseddraggable.ImageTile;
import View.GuiRunner.GUI.scene.gridbaseddraggable.PlayerBoardView;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.*;
import java.util.function.Consumer;

/**
 * Controller for the flight phase scene.
 * Displays all player ships, the game board with rocket positions, and event cards.
 * Supports real-time updates of ship states, card reveals, and UI notifications.
 */
public class FlightSceneController implements GenericSceneController {
    private static final int CELL_SIZE = 37;
    private final VBox root;
    private final Pane[] rocketSlots = new Pane[24];
    private final ImageView cardImageView;
    private static final Map<String, PlayerBoardView> playerBoardViews = new HashMap<>();
    private static final Set<String> forbiddenCells = Set.of(
            "0,0", "0,1", "1,0", "0,3", "1,6", "4,3", "0,5", "0,6"
    );

    /**
     * Constructs the flight phase scene with full player data.
     *
     * @param stage the primary JavaFX stage
     * @param gui the GUI reference
     * @param players list of player nicknames
     * @param matrix map of each player's ship grid
     * @param batteries map of battery counts
     * @param cargo map of cargo counts
     * @param passengers map of passenger counts
     * @param aliens map of alien counts
     * @param points map of score values
     * @param isLearningFlight true if in learning mode
     */
    public FlightSceneController(Stage stage, Gui gui, List<String> players, Map<String, TileInfo[][]> matrix, Map<String, Integer> batteries, Map<String, Integer> cargo, Map<String, Integer> passengers, Map<String, Integer> aliens, Map<String, Double> points, boolean isLearningFlight) {
        SceneController.setActiveController(this);
        String currentNickname = gui.getConnection().getNickname();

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
        ImageView deckBack;
        if (isLearningFlight) {
            deckBack = new ImageView(
                    new Image(getClass().getResource("/images/Polytechnic/cards/GT-cards_I_IT_0121.jpg").toExternalForm())
            );
        } else {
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


        HBox gameArea = new HBox(30);
        gameArea.setAlignment(Pos.CENTER);
        gameArea.getChildren().addAll(deckBox, combinedGroup);


        HBox playerBoardsBox = new HBox(20);
        playerBoardsBox.setAlignment(Pos.CENTER);

        players.sort((n1, n2) -> {
            if (n1.equals(currentNickname)) return -1;
            if (n2.equals(currentNickname)) return 1;
            return 0;
        });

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


        for (String player : players) {
            TileInfo[][] playerMatrix = matrix.get(player);
            StackPane shipPane = createShipPaneFromMatrix(playerMatrix, isLearningFlight);

            PlayerBoardView view = new PlayerBoardView((Pane) shipPane.getChildren().get(1), player, playerMatrix);
            playerBoardViews.put(player, view);

            Label name = new Label(player);
            name.setStyle("-fx-text-fill: black; -fx-font-size: 14;");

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

            VBox playerColumn = new VBox(5, name, shipPane, stats);
            playerColumn.setAlignment(Pos.CENTER);

            playerBoardsBox.getChildren().add(playerColumn);

        }

        root.getChildren().addAll(gameArea, playerBoardsBox);
    }

    /**
     * Returns the root layout of the scene.
     *
     * @return the VBox containing all UI elements
     */
    public VBox getRoot() {
        return root;
    }

    /**
     * Updates the position of the rockets on the board.
     *
     * @param pathArray array of player colors by position index
     */
    public void updateRocketPositions(String[] pathArray) {
        Platform.runLater(() -> {
            for (int i = 0; i < pathArray.length; i++) {
                Pane slot = rocketSlots[i];
                slot.getChildren().clear();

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

    /**
     * Shows a card image in the UI with a fade-in animation.
     *
     * @param cardImageString the relative path to the card image
     * @param cardID the card's ID (used for fallback or debugging)
     */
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

            cardImageView.setOpacity(0);
            javafx.animation.FadeTransition ft = new javafx.animation.FadeTransition(javafx.util.Duration.millis(500), cardImageView);
            ft.setFromValue(0);
            ft.setToValue(1);
            ft.play();

        } catch (Exception e) {
            System.err.println("Errore nel caricamento della carta: " + e.getMessage());
        }
    }

    /**
     * Asks the player a yes/no question using a popup.
     *
     * @param question the question to ask
     * @param callback the response handler
     */
    public void askYesNoQuestion(String question, Consumer<Boolean> callback) {
        PopUpManager.showYesNo(question, callback);
    }

    /**
     * Represents a cell position with its grid coordinates and pixel coordinates.
     */
    private static class CellPosition {
        int row, col, x, y;

        /**
         * Constructs a new cell position.
         *
         * @param row the row index
         * @param col the column index
         * @param x the x pixel coordinate
         * @param y the y pixel coordinate
         */
        public CellPosition(int row, int col, int x, int y) {
            this.row = row;
            this.col = col;
            this.x = x;
            this.y = y;
        }
    }

    /**
     * Generates a formatted string of stats for a player's ship.
     *
     * @param board the player's board view
     * @param reserve the tile reserve (used to count reserved tiles)
     * @param batteries number of batteries
     * @param cargo number of cargo units
     * @param passengers number of passengers
     * @param aliens number of aliens
     * @param points score points
     * @return formatted string of stats
     */
    private String generatePlayerStats(PlayerBoardView board, FlowPane reserve, int batteries, int cargo, int passengers, int aliens, double points) {

        double reserved = reserve.getChildren().size() + points;

        return String.format("🔋 %d   📦 %d   👨‍ %d   👽 %d   ⭐ %.1f",
                batteries, cargo, passengers, aliens, reserved);
    }

    /**
     * Renders all tiles from a tile matrix onto the given container pane.
     *
     * @param container the pane to render onto
     * @param matrix the tile matrix representing the ship layout
     */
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

    /**
     * Creates a graphical ship pane from a tile matrix.
     *
     * @param matrix the logical ship structure
     * @param isLearningFlight true if in learning mode (affects background)
     * @return a StackPane combining background and visual tiles
     */
    private StackPane createShipPaneFromMatrix(TileInfo[][] matrix, boolean isLearningFlight) {
        double tileSize = 40;
        Pane visualLayer = new Pane();
        visualLayer.setPrefSize(7 * tileSize, 5 * tileSize);

        populateBoardVisualsFromLogic(visualLayer, matrix);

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



    /**
     * Refreshes the view of each player's board and stats based on updated game state.
     *
     * @param players list of player nicknames
     * @param matrix updated tile matrices per player
     * @param batteries updated battery counts
     * @param cargo updated cargo counts
     * @param passengers updated passenger counts
     * @param aliens updated alien counts
     * @param points updated point totals
     */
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
                System.out.println("Rimosse tutte le tile");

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

    /**
     * Displays a confirmation toast message at the bottom of the scene.
     *
     * @param message the message to display
     */
    //Generic confirmation/error message
    public void showConfirmation(String message){
        Platform.runLater(() -> PopUpManager.showToast(root, message, false));
    }

}








