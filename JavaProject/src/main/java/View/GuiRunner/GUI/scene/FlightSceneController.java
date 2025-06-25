package View.GuiRunner.GUI.scene;

import Controller.Controller;
import Message.DrawCardMessage;
import Model.*;
import View.GuiRunner.GUI.Gui;
import View.GuiRunner.GUI.PopUpManager;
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
    private static final List<Player> players = new ArrayList<>();
    private static final Map<String, PlayerBoardView> playerBoardViews = new HashMap<>();
    private static final Set<String> forbiddenCells = Set.of(
            "0,0", "0,1", "1,0", "0,3", "1,6", "4,3", "0,5", "0,6"
    );
    private static final Set<String> placedCells = new HashSet<>();
    private Gui gui;

    public FlightSceneController(Stage stage, Gui gui, List<Player> playerArray) {


        root = new VBox(10);
        root.setStyle("-fx-padding: 10;");
        root.setAlignment(Pos.TOP_CENTER);

        BackgroundImage backgroundImage = new BackgroundImage(
                new Image(getClass().getResource("/Images/Polytechnic/background.jpg").toExternalForm(), 1500, 1500, false, true),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER, BackgroundSize.DEFAULT
        );
        root.setBackground(new Background(backgroundImage));

        ImageView trackImage = new ImageView(
                new Image(getClass().getResource("/Images/GameBoard-FinalScore.png").toExternalForm())
        );
        trackImage.setFitWidth(600);
        trackImage.setFitHeight(400);
        trackImage.setPreserveRatio(false);

        Pane overlayPane = new Pane();
        overlayPane.setPrefSize(600, 400);

        double[][] positions = {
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
        // 📦 Immagine retro mazzo
        ImageView deckBack = new ImageView(
                new Image(getClass().getResource("/Images/Polytechnic/cards/GT-cards_II_IT_0121.jpg").toExternalForm())
        );
        deckBack.setFitHeight(150);
        deckBack.setPreserveRatio(true);

        VBox deckBox = new VBox(deckBack);
        deckBox.setAlignment(Pos.CENTER);
        deckBox.setSpacing(5);

        VBox drawnCardsBox = new VBox(5);
        drawnCardsBox.setAlignment(Pos.TOP_CENTER);
        drawnCardsBox.setStyle("-fx-background-color: rgba(0,0,0,0.4); -fx-padding: 5;");
        drawnCardsBox.setPrefWidth(100);

        Platform.runLater(() -> {
            PopUpManager.showYesNo(
                    "Sei il primo nella corsa spaziale. Vuoi rivelare la prossima carta evento?",
                    confirmed -> {
                        if (confirmed) {
                            gui.sendMessageGUI(new DrawCardMessage(gui.getConnection().getNickname()));
                        }
                    }
            );
        });


        HBox gameArea = new HBox(30);
        gameArea.setAlignment(Pos.CENTER);
        gameArea.getChildren().addAll(deckBox, combinedGroup);  // Mazzo a sinistra


        HBox playerBoardsBox = new HBox(20);
        playerBoardsBox.setAlignment(Pos.CENTER);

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

        String currentNickname = gui.getConnection().getNickname();
        playerArray.sort((p1, p2) -> {
            if (p1.getNickname().equals(currentNickname)) return -1;
            if (p2.getNickname().equals(currentNickname)) return 1;
            return 0;
        });

        /**
        for (Player player : playerArray) {
            VBox playerColumn = new VBox(5); // riserva sopra, board sotto
            playerColumn.setStyle("-fx-alignment: center;");

            // 🔸 Riserva personale del giocatore i
            FlowPane playerReserve = new FlowPane(5, 5);
            playerReserve.setPrefWrapLength(80);
            playerReserve.setPrefHeight(60);
            playerReserve.setStyle("-fx-background-color: rgba(128,0,128,0.3); -fx-border-color: purple; -fx-border-width: 2;");
            playerReserves.add(playerReserve); // salva nella lista globale

            // 🔸 Board personale
            AnchorPane boardPane = new AnchorPane();
            boardPane.setPrefSize(220, 160);
            boardPane.setStyle("-fx-background-color: #444444; -fx-border-color: white;");

            Text label = new Text(player.getNickname());
            label.setFill(Color.WHITE);
            label.setStyle("-fx-font-size: 14;");
            AnchorPane.setTopAnchor(label, 3.0);
            AnchorPane.setLeftAnchor(label, 3.0);
            boardPane.getChildren().add(label);

            ImageView boardImage = new ImageView(new Image(GameSceneBuilder.class.getResource("/Images/Polytechnic/cardboard/cardboard-1b.jpg").toExternalForm()));
            boardImage.setFitWidth(285);
            boardImage.setFitHeight(205);
            AnchorPane.setTopAnchor(boardImage, 0.0);
            AnchorPane.setLeftAnchor(boardImage, 0.0);
            AnchorPane.setBottomAnchor(boardImage, 0.0);
            AnchorPane.setRightAnchor(boardImage, 0.0);
            boardPane.getChildren().add(boardImage);

            for (CellPosition cell : player1ShipCells) {
                Rectangle rect = new Rectangle(CELL_SIZE, CELL_SIZE);
                rect.setLayoutX(cell.x);
                rect.setLayoutY(cell.y);
                rect.setFill(Color.TRANSPARENT);
                rect.setStroke(Color.WHITE);
                boardPane.getChildren().add(rect);
            }

            int centerX = gridOffsetX + 3 * CELL_SIZE;
            int centerY = gridOffsetY + 2 * CELL_SIZE;

            int i = switch (player.getColor()) {
                case "RED" -> 2;
                case "YELLOW" -> 3;
                case "BLUE" -> 0;
                case "GREEN" -> 1;
                default -> -1;
            };

            Model.Tile logicFixedTile = TileFactory.createTile(fixedTilePaths[i], 2, 3, null);
            ImageTile fixedTile = new ImageTile(logicFixedTile, "/Images/Polytechnic/tiles/" + fixedTilePaths[i]);
            fixedTile.reveal();
            fixedTile.setFitWidth(CELL_SIZE);
            fixedTile.setFitHeight(CELL_SIZE);
            fixedTile.setLayoutX(centerX);
            fixedTile.setLayoutY(centerY);
            fixedTile.setDisable(true);
            boardPane.getChildren().add(fixedTile);
            placedCells.add("2,3");


            playerColumn.getChildren().addAll(playerReserve, boardPane);
            playerBoardsPane.getChildren().add(playerColumn);
            playerBoards.add(boardPane);

            Player player1 = new Player(player.getNickname(), 0.0, "red", null, null);  // esempio colore e punteggio
            Controller dummyController = new Controller(); // o un tuo mock / istanza corretta
            PlayerBoard playerBoardLogic = new PlayerBoard(player1, dummyController);
            playerBoardLogic.setPosVietate(false);

            player.setMyBoard(playerBoardLogic);  // collega la board al player
            players.add(player1);  // salva il player per usarlo dopo

            Label stats = new Label();
            stats.setStyle("-fx-text-fill: white; -fx-font-size: 12;");
            stats.setText(generatePlayerStats(playerBoardLogic, playerReserve));

            playerColumn.getChildren().addAll(playerReserve, boardPane, stats);
            playerBoardsPane.getChildren().add(playerColumn);
            playerBoards.add(boardPane);

            playerBoardViews.put(player.getNickname(), new PlayerBoardView(playerBoardLogic, boardPane));

            Label name = new Label(player.getNickname());
            name.setStyle("-fx-text-fill: white; -fx-font-size: 12;");
            playerColumn.getChildren().add(0, name); // aggiungi sopra la riserva

            playerBoardsBox.getChildren().add(playerColumn);

        }

        root.getChildren().addAll(gameArea, playerBoardsBox); **/

        for (Player player : playerArray) {
            PlayerBoard board = player.getMyBoard(); // logica già presente
            AnchorPane boardPane = new AnchorPane();
            boardPane.setPrefSize(220, 160);
            boardPane.setStyle("-fx-background-color: #444444; -fx-border-color: white;");

            // Crea la view logica + visuale
            PlayerBoardView view = new PlayerBoardView(board, boardPane);
            playerBoardViews.put(player.getNickname(), view);

            // Ricostruisci graficamente la board con le tile piazzate
            populateBoardVisualsFromLogic(view);

            // 📛 Label con il nome del giocatore
            Label name = new Label(player.getNickname());
            name.setStyle("-fx-text-fill: white; -fx-font-size: 14;");

            // 🧮 (Opzionale) Statistiche
            Label stats = new Label(generatePlayerStats(board, new FlowPane())); // se non hai riserve in volo
            stats.setStyle("-fx-text-fill: white; -fx-font-size: 12;");

            // 📦 Colonna grafica per ogni giocatore
            VBox playerColumn = new VBox(5, name, boardPane, stats);
            playerColumn.setAlignment(Pos.CENTER);

            // Aggiungi al contenitore di tutte le board
            playerBoardsBox.getChildren().add(playerColumn);
        }


    }

    public VBox getRoot() {
        return root;
    }

    public void updateRocketPositions(String[] pathArray) {
        for (int i = 0; i < rocketSlots.length; i++) {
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
    }

    public void showCard(Card card) {
        try {
            String path = card.getImagePath();
            if (path == null) {
                System.err.println("⚠️ Immagine non trovata per cardId: " + card.getCardId());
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

    @Override
    public void setGui(Gui gui) {
        this.gui = gui;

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

    private String generatePlayerStats(PlayerBoard board, FlowPane reserve) {
        int batteries = board.getNumberBatteries();
        int cargo = board.countTotalCargo();
        int passengers = board.checkPassengersPower(); // già esistente
        int aliens = 0;

        for (Tile[] row : board.getMatrixBoard()) {
            for (Tile tile : row) {
                if (tile instanceof HousingUnit unit && unit.hasAlien()) {
                    aliens++;
                }
            }
        }

        int reserved = reserve.getChildren().size();

        return String.format("🔋 %d   📦 %d   👨‍🚀 %d   👽 %d   🧩 %d",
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

    private void populateBoardVisualsFromLogic(PlayerBoardView view) {
        AnchorPane visualBoard = view.getVisualBoard();
        PlayerBoard logicBoard = view.getPlayerBoard();
        Tile[][] matrix = logicBoard.getMatrixBoard();

        for (int row = 0; row < matrix.length; row++) {
            for (int col = 0; col < matrix[0].length; col++) {
                Tile logicTile = matrix[row][col];
                if (logicTile != null) {
                    String imageId = logicTile.getImageId();
                    String imagePath = "/Images/Polytechnic/tiles/" + imageId;

                    if (getClass().getResource(imagePath) == null) {
                        System.err.println("⚠️ Immagine non trovata: " + imagePath + " per tile: " + logicTile.getClass().getSimpleName());
                        continue;
                    }

                    ImageTile guiTile = new ImageTile(logicTile, imagePath);
                    guiTile.reveal();
                    guiTile.setFitWidth(37);
                    guiTile.setFitHeight(37);

                    int x = 14 + (col - 4) * 37;
                    int y = 10 + (row - 5) * 37;

                    guiTile.setLayoutX(x);
                    guiTile.setLayoutY(y);
                    guiTile.setDisable(true);

                    visualBoard.getChildren().add(guiTile);
                }
            }
        }
    }


    public void refreshPlayerView(String nickname) {
        PlayerBoardView view = playerBoardViews.get(nickname);
        if (view == null) {
            System.err.println("⚠️ Nessuna PlayerBoardView trovata per: " + nickname);
            return;
        }

        AnchorPane visualBoard = view.getVisualBoard();

        visualBoard.getChildren().removeIf(node -> node instanceof ImageTile);

        populateBoardVisualsFromLogic(view);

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
            statsLabel.setText(generatePlayerStats(view.getPlayerBoard(), new FlowPane()));
        }
    }

}








