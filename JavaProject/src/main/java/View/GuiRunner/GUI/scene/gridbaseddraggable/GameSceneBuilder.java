package View.GuiRunner.GUI.scene.gridbaseddraggable;

import Message.*;
import Model.*;

import Controller.Controller;
import View.GuiRunner.GUI.Gui;
import View.GuiRunner.GUI.PopUpManager;
import View.GuiRunner.GUI.SceneController;
import View.GuiRunner.GUI.scene.GenericSceneController;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.scene.shape.Rectangle;

import java.net.URL;
import java.util.*;

import static View.GuiRunner.GUI.SceneController.mainStage;
import static javafx.scene.paint.Color.YELLOW;

public class GameSceneBuilder implements GenericSceneController{

    public static FlowPane tilePoolPane = new FlowPane(5, 5);
    private static final int CELL_SIZE = 37;
    private static final Set<ImageTile> lockedTiles = new HashSet<>();
    private static final Set<ImageTile> reserveTiles = new HashSet<>();
    private static final List<String> players = new ArrayList<>();
    private static final Map<String, PlayerBoardView> playerBoardViews = new HashMap<>();
    private static ImageTile activeTile = null;
    private static final Set<String> forbiddenCells = Set.of(
            "0,0", "0,1", "1,0", "0,3", "1,6", "4,3", "0,5", "0,6"
    );
    private static final Set<String> placedCells = new HashSet<>();
    private static Deck internalDeck = null;
    private static boolean buildPhaseEnded = false;
    private static Label countdownLabel = new Label("⏳ 90");
    private static boolean hourglassRunning = false;
    private static int hourglassUsedCount = 0;
    private static final int MAX_HOURGLASS_USES = 2;
    private static List<boolean[]> runningFlags = new ArrayList<>();
    private static int hourglassFinishedCount = 0;  // conta quante clessidre sono terminate
    private static final Map<String, AnchorPane> playerBoardMap = new HashMap<>();
    private static List<CellPosition> player1ShipCells = new ArrayList<>();
    private static Gui guiRef;
    private static final Map<String, FlowPane> playerReserveMap = new HashMap<>();
    private static Button hourglassButtonRef;
    private static StackPane root;

    public GameSceneBuilder(Stage stage, Gui gui, List<String> faceDownTiles, List<String>playerString, String playerColor, boolean isLearningFlight) {
        Scene buildScene = createMultiplayerScene(stage, gui, faceDownTiles, playerString, playerColor, isLearningFlight);
        SceneController.getMainStage().setScene(buildScene);
    }

    public static void setRoot(StackPane r){
    root = r;
    }


    public static Scene createMultiplayerScene(Stage stage, Gui gui, List<String> faceDownTiles, List<String>playerString, String playerColor, boolean isLearningFlight) {

        guiRef = gui;

        // inizializzazione deck locale
        if (internalDeck == null) {
            internalDeck = new Deck();
            internalDeck.create4SubDecks();
        }

        VBox root = new VBox(10);
        root.setStyle("-fx-padding: 10;");

        StackPane root1 = new StackPane(root);
        setRoot(root1);

        BackgroundImage backgroundImage = new BackgroundImage(
                new Image(GameSceneBuilder.class.getResource("/Images/Polytechnic/background.jpg").toExternalForm(), 1500, 1500, false, true),
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                BackgroundSize.DEFAULT);
        root.setBackground(new Background(backgroundImage));

        tilePoolPane.setPrefWrapLength(1000);
        tilePoolPane.setPrefHeight(280);
        tilePoolPane.setStyle("-fx-background-color: rgba(46,46,46,0.8); -fx-border-color: white;");
        Platform.runLater(() -> {
            System.out.println("📦 Created tilePoolPane hash: " + System.identityHashCode(tilePoolPane));
            addTileToFaceUp("/Images/Polytechnic/tiles/GT-new_tiles_16_for web99.jpg");
        });


        int gridOffsetX = 14;
        int gridOffsetY = 10;
//        for (int row = 0; row < 5; row++) {
//            for (int col = 0; col < 7; col++) {
//                String key = row + "," + col;
//                if (!forbiddenCells.contains(key)) {
//                    int x = gridOffsetX + col * CELL_SIZE;
//                    int y = gridOffsetY + row * CELL_SIZE;
//                    player1ShipCells.add(new CellPosition(row, col, x, y));
//                }
//            }
//        }

        for (String imagename : faceDownTiles) {
            String imagePath = "/Images/Polytechnic/tiles/" + imagename;
            ImageTile tile = new ImageTile(imagePath);
            tile.setFitWidth(CELL_SIZE);
            tile.setFitHeight(CELL_SIZE);


            tile.setOnMouseClicked(event -> {

                if (buildPhaseEnded) {
                    Alert alert = new Alert(Alert.AlertType.WARNING);
                    alert.setTitle("Building phase ended");
                    alert.setHeaderText("You can't select any more tiles.");
                    alert.setContentText("Building phase time is up.");
                    alert.showAndWait();
                    return;
                }

                // Only rotate if it's already placed and locked
                if (lockedTiles.contains(tile)) {
                    rotateTile(tile);
                    tile.add1Rotation();
                    return;
                }

                if (activeTile != null) {
                    boolean isLocked = lockedTiles.contains(activeTile);
                    boolean isInReserve = reserveTiles.contains(activeTile);

                    if (!isLocked) {
                        Alert warn = new Alert(Alert.AlertType.WARNING);
                        warn.setTitle("Place current tile first");
                        warn.setHeaderText("You already selected a tile.");
                        warn.setContentText("Please place or return the current tile before selecting a new one.");
                        warn.showAndWait();
                        return;
                    }
                    // If it was already snapped into a cell but not fully locked, lock it now
                    activeTile.setOnMousePressed(null);
                    activeTile.setOnMouseDragged(null);
                    activeTile.setOnMouseReleased(null);
                    activeTile.setOnScroll(null);
                    activeTile.setOnMouseClicked(null); // disables rotation too
                    activeTile.setDisable(true);

                    lockedTiles.add(activeTile);
                    activeTile = null;
                }

                tilePoolPane.getChildren().remove(tile);
                //aggiorno faceDown nel controller
                System.out.println("[GUI] Tile Removed: " + tile.getImagePath());
                gui.sendMessageGUI(new TileDrawnMessage(gui.getConnection().getNickname(), tile.getImagePath()));

                tile.reveal();
                ImageTile placedTile = new ImageTile(imagePath);
                placedTile.reveal();
                placedTile.setFitWidth(CELL_SIZE);
                placedTile.setFitHeight(CELL_SIZE);
                activeTile = placedTile;
                placedTile.setLayoutX(300); // o dove vogliamo che appaia temporaneamente
                placedTile.setLayoutY(200);
                String myNickname = gui.getConnection().getNickname();
//                String myNickname = "Player_RED";
                AnchorPane targetBoard = playerBoardMap.get(myNickname);
                targetBoard.getChildren().add(placedTile);

                // Permetti rotazione della tile attiva (prima di essere piazzata)
                placedTile.setOnMouseClicked(ev -> {
                    if (placedTile.equals(activeTile)) {
                        rotateTile(placedTile);
                        placedTile.add1Rotation();
                    }
                });

                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Tile Placement");
                alert.setHeaderText("What do you want to do with this tile?");
                alert.setContentText("Choose an option:");

                ButtonType place = new ButtonType("Place on board");
                ButtonType reserve = new ButtonType("Put in reserve");
                ButtonType cancel = new ButtonType("Return to tile pool");

                alert.getButtonTypes().setAll(place, reserve, cancel);

                Optional<ButtonType> result = alert.showAndWait();
                if (result.isPresent()) {
                    if (result.get() == reserve) {
                        FlowPane playerReserve = playerReserveMap.get(guiRef.getConnection().getNickname());
                        if (playerReserve.getChildren().size() < 2) {
                            //activeTile = null;
                            //placedTile.setDisable(true);
                            reserveTiles.add(placedTile);
                            playerReserve.getChildren().add(placedTile);
                            setupReserveTileInteraction(placedTile, playerReserve, player1ShipCells);
                            activeTile = null;

                        } else {
                            Alert full = new Alert(Alert.AlertType.WARNING);
                            full.setTitle("Reserve full");
                            full.setHeaderText("No more reserve space");
                            full.setContentText("Maximum 2 tiles allowed in reserve.");
                            full.showAndWait();

                            targetBoard.getChildren().remove(placedTile);
                            placedTile.setDisable(true);
                            tilePoolPane.getChildren().add(tile);
                            activeTile = null;
                        }

                    } else if (result.get() == cancel) {
                        // Torna alla tile pool
                        targetBoard.getChildren().remove(placedTile);
                        tilePoolPane.getChildren().add(tile);

                        //segnalo al controller una nuova tile nelle faceUp
                        System.out.println("[GUI] Tile faceUp: " + tile.getImagePath());
                        gui.sendMessageGUI(new TileUpMessage(gui.getConnection().getNickname(), tile.getImagePath()));

                        activeTile = null;
                    } else if (result.get() == place) {
                        final double[] mouseOffsetX = new double[1];
                        final double[] mouseOffsetY = new double[1];
                        final boolean[] isDragging = {false};

                        placedTile.setOnMousePressed(e -> {
                            if (placedTile.isDisabled()) return;
                            mouseOffsetX[0] = e.getSceneX() - placedTile.getLayoutX();
                            mouseOffsetY[0] = e.getSceneY() - placedTile.getLayoutY();
                            isDragging[0] = false;
                        });

                        placedTile.setOnMouseDragged(e -> {
                            if (placedTile.isDisabled()) return;
                            placedTile.setLayoutX(e.getSceneX() - mouseOffsetX[0]);
                            placedTile.setLayoutY(e.getSceneY() - mouseOffsetY[0]);
                            isDragging[0] = true;
                        });

                        placedTile.setOnMouseReleased(e -> {
                            if (placedTile.isDisabled() || !isDragging[0]) return;
                            CellPosition nearest = null;
                            double minDist = Double.MAX_VALUE;
                            for (CellPosition cell : player1ShipCells) {
                                String key = cell.row + "," + cell.col;
                                if (placedCells.contains(key)) continue;


                                boolean adjacent = placedCells.contains((cell.row - 1) + "," + cell.col) ||
                                        placedCells.contains((cell.row + 1) + "," + cell.col) ||
                                        placedCells.contains(cell.row + "," + (cell.col - 1)) ||
                                        placedCells.contains(cell.row + "," + (cell.col + 1));
                                if (!placedCells.isEmpty() && !adjacent) continue;

                                double dx = placedTile.getLayoutX() - cell.x;
                                double dy = placedTile.getLayoutY() - cell.y;
                                double dist = dx * dx + dy * dy;
                                if (dist < minDist) {
                                    minDist = dist;
                                    nearest = cell;
                                }
                            }

                            if (nearest != null) {
                                String key = nearest.row + "," + nearest.col;
                                double dx = placedTile.getLayoutX() - nearest.x;
                                double dy = placedTile.getLayoutY() - nearest.y;
                                double snapThreshold = CELL_SIZE / 2.0;

                                boolean closeEnough = Math.sqrt(dx * dx + dy * dy) < snapThreshold;

                                if (closeEnough && !placedCells.contains(key)) {
                                    placedTile.setLayoutX(nearest.x);
                                    placedTile.setLayoutY(nearest.y);
                                    placedCells.add(key);
                                    //inviare messaggio al model
                                    System.out.println("[GUI] Placed tile: " + tile.getImagePath());

                                    int logicRow = nearest.row + 5;
                                    int logicCol = nearest.col + 4;
                                    String imageId = placedTile.getImagePath().substring(placedTile.getImagePath().lastIndexOf("/") + 1);

                                    gui.sendMessageGUI(new PlacedTileGuiMessage(gui.getConnection().getNickname(), placedTile.getImagePath(), logicRow , logicCol, placedTile.getNumberOfRotation()));


                                    placedTile.setOnMousePressed(null);
                                    placedTile.setOnMouseDragged(null);
                                    placedTile.setOnMouseReleased(null);
                                    placedTile.setOnScroll(null);
                                    placedTile.setDisable(true);
                                    lockedTiles.add(placedTile);

                                }
                                activeTile = null;
                            }

                        });
                    }
                }
            });

            tilePoolPane.getChildren().add(tile);
        }

        Button peekCardButton = new Button("\uD83D\uDD0D Sbircia carta");
        peekCardButton.setStyle("-fx-font-size: 16; -fx-background-color: #00695C; -fx-text-fill: white;");
        peekCardButton.setOnAction(e -> {
            if (activeTile != null) {
                Alert warn = new Alert(Alert.AlertType.WARNING);
                warn.setTitle("Action not allowed");
                warn.setHeaderText("Tile not yet placed");
                warn.setContentText("Before you can peek a card, place or discard the active tile.");
                warn.showAndWait();
                return;
            }

            List<ButtonType> choices = List.of(
                    new ButtonType("Deck 1"),
                    new ButtonType("Deck 2"),
                    new ButtonType("Deck 3"),
                    new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE)
            );

            Alert chooser = new Alert(Alert.AlertType.CONFIRMATION);
            chooser.setTitle("Peek a deck");
            chooser.setHeaderText("Select a deck to peek from");
            chooser.getButtonTypes().setAll(choices);

            Optional<ButtonType> result = chooser.showAndWait();
            if (result.isPresent()) {
                int deckIndex = choices.indexOf(result.get()) + 1;
                if (deckIndex >= 1 && deckIndex <= 3) {
                    Card peeked = internalDeck.pickCardFrom(deckIndex);
                    if (peeked != null) {
                        showCardPreview(peeked);
                    } else {
                        showInfoPopup("Mazzo vuoto", "Non ci sono carte accessibili in questo mazzo.");
                    }
                }
            }
        });

        Button hourglassButton = new Button("⏳ Hourglass");
        hourglassButton.setStyle("-fx-font-size: 16; -fx-background-color: #F57C00; -fx-text-fill: white;");
        hourglassButtonRef = hourglassButton;


        hourglassButton.setOnAction(e -> {
            if (!hourglassRunning && hourglassUsedCount < MAX_HOURGLASS_USES) {
                System.out.println("[GUI] messaggio per girare la clessidra");
                gui.sendMessageGUI(new FlipHourglassMessage(gui.getConnection().getNickname()));
                startHourglassTimer(hourglassButton);
            }
        });


        Button checkBoardButton = new Button("Finished Building");
                checkBoardButton.setStyle("-fx-font-size: 16; -fx-background-color: #558B2F; -fx-text-fill: white;");

                HBox playerBoardsPane = new HBox(10);
                playerBoardsPane.setStyle("-fx-alignment: center;");

                String[] fixedTilePaths = {
                        "GT-new_tiles_16_for web33.jpg",
                        "GT-new_tiles_16_for web34.jpg",
                        "GT-new_tiles_16_for web52.jpg",
                        "GT-new_tiles_16_for web61.jpg"
                };

        String currentNickname = gui.getConnection().getNickname();
//        String currentNickname= "Player_RED";
        playerString.sort((p1, p2) -> {
            if (p1.equals(currentNickname)) return -1;
            if (p2.equals(currentNickname)) return 1;
            return 0;
        });

        // Mostra solo la board del player corrente
        String currentPlayer = null;

        for (String p : playerString) {
            if (p.equals(currentNickname)) {
                currentPlayer = p;
                break;
            }
        }

        if (currentPlayer == null) {
            System.err.println("❌ Player corrente non trovato nella lista!");
            return new Scene(new VBox(new Label("Errore: player non trovato")), 400, 200);
        }

        VBox playerColumn = new VBox(5);
        playerColumn.setStyle("-fx-alignment: center;");

        FlowPane playerReserve = new FlowPane(5, 5);
        playerReserve.setPrefWrapLength(80);
        playerReserve.setPrefHeight(60);
        playerReserve.setStyle("-fx-background-color: rgba(128,0,128,0.3); -fx-border-color: purple; -fx-border-width: 2;");
        playerReserveMap.put(currentNickname, playerReserve);

        AnchorPane boardPane = new AnchorPane();
        boardPane.setPrefSize(260, 200);
        boardPane.setStyle("-fx-background-color: #444444; -fx-border-color: white;");

        String boardImagePath = isLearningFlight
                ? "/Images/Polytechnic/cardboard/cardboard-1.jpg"
                : "/Images/Polytechnic/cardboard/cardboard-1b.jpg";
        ImageView boardImage = new ImageView(new Image(GameSceneBuilder.class.getResource(boardImagePath).toExternalForm()));
        boardImage.setFitWidth(285);
        boardImage.setFitHeight(205);
        AnchorPane.setTopAnchor(boardImage, 0.0);
        AnchorPane.setLeftAnchor(boardImage, 0.0);
        AnchorPane.setBottomAnchor(boardImage, 0.0);
        AnchorPane.setRightAnchor(boardImage, 0.0);
        boardPane.getChildren().add(boardImage);
        boardImage.toBack();

        Text label = new Text(currentPlayer);
        label.setFill(Color.WHITE);
        label.setStyle("-fx-font-size: 14;");
        AnchorPane.setTopAnchor(label, 3.0);
        AnchorPane.setLeftAnchor(label, 3.0);
        boardPane.getChildren().add(label);

        //Grid delle tile (sopra l'immagine)new CellPosition
        if (isLearningFlight) {
            addLearningBoardCells(gridOffsetX, gridOffsetY, boardPane);
        } else {
            addStandardBoardCells(gridOffsetX, gridOffsetY, boardPane);
        }

//        for (int row = 0; row < 5; row++) {
//            for (int col = 0; col < 7; col++) {
//                String key = row + "," + col;
//                if (!forbiddenCells.contains(key)) {
//                    int x = gridOffsetX + col * CELL_SIZE;
//                    int y = gridOffsetY + row * CELL_SIZE;
//                    Rectangle rect = new Rectangle(CELL_SIZE, CELL_SIZE);
//                    rect.setLayoutX(x);
//                    rect.setLayoutY(y);
//                    rect.setFill(Color.TRANSPARENT);
//                    rect.setStroke(Color.WHITE);
//                    boardPane.getChildren().add(rect);
//                }
//            }
//        }

        int i = switch (playerColor) {
            case "RED" -> 2;
            case "YELLOW" -> 3;
            case "BLUE" -> 0;
            case "GREEN" -> 1;
            default -> -1;
        };

        ImageTile fixedTile = new ImageTile( "/Images/Polytechnic/tiles/" + fixedTilePaths[i]);

        fixedTile.reveal();
        fixedTile.setFitWidth(CELL_SIZE);
        fixedTile.setFitHeight(CELL_SIZE);
        fixedTile.setLayoutX(gridOffsetX + 3 * CELL_SIZE);
        fixedTile.setLayoutY(gridOffsetY + 2 * CELL_SIZE);
        fixedTile.setDisable(true);
        boardPane.getChildren().add(fixedTile);
        placedCells.add("2,3");

// 🔸 Aggiunta finale
        playerColumn.getChildren().addAll(playerReserve, boardPane);
        playerBoardsPane.getChildren().add(playerColumn);
        playerBoardMap.put(currentNickname, boardPane);
        players.add(currentPlayer);
        playerBoardMap.put(currentNickname, boardPane);
        System.out.println("✅ [put] Salvo SOLO la board di " + currentNickname + " → hash=" + System.identityHashCode(boardPane));


        checkBoardButton.setOnAction(e -> {
            if (lockedTiles.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("No tiles were places");
                alert.setHeaderText("⚠️ You need to place at leat one tile before checking the board");
                alert.setContentText("Place a tile on the board to check connections.");
                alert.showAndWait();
                return;
            }

            if (!buildPhaseEnded) {
                buildPhaseEnded = true; // <--- blocca subito
                //manda il messaggio finished building che gestisce anche la clessidra
                internalDeck.initializeGameDeck();
                System.out.println("[GUI] Finished building for "+ gui.getConnection().getNickname());
                gui.sendMessageGUI(new FinishedBuildingMessage(gui.getConnection().getNickname()));
            }

            // Crea mappa da coordinate (row,col) alla tile
            Map<String, ImageTile> positionMap = new HashMap<>();
            for (ImageTile tile : lockedTiles) {
                positionMap.put(tile.getRow() + "," + tile.getCol(), tile);
            }

            for (ImageTile tile : lockedTiles) {
//                Tile current = tile.getLogicTile();
//                int row = tile.getRow();
//                int col = tile.getCol();
//                int[] connectors = tile.getConnectors();
//                boolean error = false;
//
//                Tile left = positionMap.get((row) + "," + (col - 1));
//                Tile right = positionMap.get((row) + "," + (col + 1));
//                Tile up = positionMap.get((row - 1) + "," + col);
//                Tile down = positionMap.get((row + 1) + "," + col);
//
//                if (left != null && connectors[0] != left.getConnectors()[2]) {
//                    System.out.println("❌ Connessione errata tra (" + row + "," + col + ") ←→ (" + row + "," + (col - 1) + ")");
//                    error = true;
//                }
//                if (right != null && connectors[2] != right.getConnectors()[0]) {
//                    System.out.println("❌ Connessione errata tra (" + row + "," + col + ") ←→ (" + row + "," + (col + 1) + ")");
//                    error = true;
//                }
//                if (up != null && connectors[1] != up.getConnectors()[3]) {
//                    System.out.println("❌ Connessione errata tra (" + row + "," + col + ") ↑↓ (" + (row - 1) + "," + col + ")");
//                    error = true;
//                }
//                if (down != null && connectors[3] != down.getConnectors()[1]) {
//                    System.out.println("❌ Connessione errata tra (" + row + "," + col + ") ↓↑ (" + (row + 1) + "," + col + ")");
//                    error = true;
//                }
//
//                if (!error) {
//                    System.out.println("✅ Tile in (" + row + "," + col + ") è connessa correttamente.");
//                }

//                else {
//                    Platform.runLater(() -> {
//                        // Rimuovi dalla board
//                        AnchorPane board = playerBoards.get(0); // Se hai gestione per più giocatori, cambia dinamicamente
//                        board.getChildren().remove(tile);
//
//                        // Rimuovi da strutture di tracciamento
//                        String key = row + "," + col;
//                        placedCells.remove(key);
//                        lockedTiles.remove(tile);
//
//                        // Ripristina interazioni
//                        tile.setDisable(false);
//                        tile.setOnMouseClicked(ev -> {
//                            if (tile.equals(activeTile)) {
//                                tile.rotateTile();
//                            }
//                        });
//
//                        // Rimetti in riserva
//                        FlowPane reserve = playerReserves.get(0); // anche qui, usa indice giusto se multigiocatore
//                        reserve.getChildren().add(tile);
//                        reserveTiles.add(tile);
//                        setupReserveTileInteraction(tile, reserve, player1ShipCells);
//
//                    });
//                }

            }

            //perchè?
            if (hourglassFinishedCount == 2 && !buildPhaseEnded) {
                if (!isLearningFlight) {
                    startHourglassTimer(hourglassButton);
                }
            }
        });

        HBox buttonRow = new HBox(20);
        buttonRow.setStyle("-fx-alignment: center;");
        if (!isLearningFlight) {
            buttonRow.getChildren().addAll(peekCardButton, hourglassButton);
        }
        buttonRow.getChildren().add(checkBoardButton);


        countdownLabel.setStyle("-fx-font-size: 18; -fx-text-fill: white;");
        HBox topRow = new HBox(20);
        topRow.setStyle("-fx-alignment: center;");
        topRow.getChildren().add(tilePoolPane);
        if (!isLearningFlight) {
            topRow.getChildren().add(countdownLabel);
        }


        //va bene?
        root.getChildren().addAll(topRow, playerBoardsPane, buttonRow);



        Scene scene = new Scene(root1, 1300, 700);
        stage.setScene(scene);

        stage.show();
        if (!isLearningFlight) {
            startHourglassTimer(hourglassButton);
        }
        return scene;
    }

    private static void setupReserveTileInteraction(ImageTile t, FlowPane reserve, List<CellPosition> shipCells) {
        t.setOnMouseClicked(e -> {

            if (buildPhaseEnded) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Build phase ended");
                alert.setHeaderText("⏳ You can't select tiles anymore");
                alert.setContentText("The build phase has ended.");
                alert.showAndWait();
                return;
            }

            if (activeTile != null) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Tile already selected");
                alert.setHeaderText("You have to place the selected tile first");
                alert.setContentText("You have to place the active tile on the ship first.");
                alert.showAndWait();
                return;
            }

            reserve.getChildren().remove(t);
            playerBoardMap.get(guiRef.getConnection().getNickname()).getChildren().add(t);
            t.setDisable(false);
            activeTile = t;

            // Abilita rotazione solo mentre è attiva
            t.setOnMouseClicked(ev -> {
                if (t.equals(activeTile)) {
                    rotateTile(t);
                    t.add1Rotation();
                }
            });

            final double[] mouseOffsetX = new double[1];
            final double[] mouseOffsetY = new double[1];
            final boolean[] isDragging = {false};

            t.setOnMousePressed(e2 -> {
                if (t.isDisabled()) return;
                mouseOffsetX[0] = e2.getSceneX() - t.getLayoutX();
                mouseOffsetY[0] = e2.getSceneY() - t.getLayoutY();
                isDragging[0] = false;
            });

            t.setOnMouseDragged(e2 -> {
                if (t.isDisabled()) return;
                t.setLayoutX(e2.getSceneX() - mouseOffsetX[0]);
                t.setLayoutY(e2.getSceneY() - mouseOffsetY[0]);
                isDragging[0] = true;
            });

            t.setOnMouseReleased(e2 -> {
                if (t.isDisabled() || !isDragging[0]) return;

                CellPosition nearest = null;
                double minDist = Double.MAX_VALUE;
                for (CellPosition cell : shipCells) {
                    String key = cell.row + "," + cell.col;
                    if (placedCells.contains(key)) continue;

                    boolean adjacent = placedCells.contains((cell.row - 1) + "," + cell.col) ||
                            placedCells.contains((cell.row + 1) + "," + cell.col) ||
                            placedCells.contains(cell.row + "," + (cell.col - 1)) ||
                            placedCells.contains(cell.row + "," + (cell.col + 1));
                    if (!placedCells.isEmpty() && !adjacent) continue;

                    double dx = t.getLayoutX() - cell.x;
                    double dy = t.getLayoutY() - cell.y;
                    double dist = dx * dx + dy * dy;
                    if (dist < minDist) {
                        minDist = dist;
                        nearest = cell;
                    }
                }

                if (nearest != null) {
                    String key = nearest.row + "," + nearest.col;
                    double dx = t.getLayoutX() - nearest.x;
                    double dy = t.getLayoutY() - nearest.y;
                    double snapThreshold = CELL_SIZE / 2.0;

                    boolean closeEnough = Math.sqrt(dx * dx + dy * dy) < snapThreshold;

                    if (closeEnough && !placedCells.contains(key)) {
                        t.setLayoutX(nearest.x);
                        t.setLayoutY(nearest.y);
                        placedCells.add(key);

                        // Blocca la tile: niente più drag, click o scroll
                        t.setOnMousePressed(null);
                        t.setOnMouseDragged(null);
                        t.setOnMouseReleased(null);
                        t.setOnScroll(null);
                        t.setOnMouseClicked(null); // 🔒 disattiva rotazione
                        t.setDisable(true);
                        lockedTiles.add(t);
                        reserveTiles.remove(t);
                        activeTile = null;

                    }
                }
            });
        });
    }

    //Boolean è true se devo toglierla dalle face down, false s edalle face up
    public static void removeTileFromPool(String imageId) {
        Platform.runLater(() -> {
            // Rimuovi dal pool grafico, se presente
            for (Node node : new ArrayList<>(tilePoolPane.getChildren())) {
                if (node instanceof ImageTile imageTile) {
                    if (imageTile.getImagePath().endsWith(imageId)) {
                        tilePoolPane.getChildren().remove(imageTile);
                        break;
                    }
                }
            }
        });
    }

    private static void addStandardBoardCells(int offsetX, int offsetY, AnchorPane boardPane) {
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 7; col++) {
                String key = row + "," + col;
                if (!forbiddenCells.contains(key)) {
                    int x = offsetX + col * CELL_SIZE;
                    int y = offsetY + row * CELL_SIZE;

                    Rectangle rect = new Rectangle(CELL_SIZE, CELL_SIZE);
                    rect.setLayoutX(x);
                    rect.setLayoutY(y);
                    rect.setFill(Color.TRANSPARENT);
                    rect.setStroke(Color.WHITE);
                    boardPane.getChildren().add(rect);

                    player1ShipCells.add(new CellPosition(row, col, x, y));
                }
            }
        }
    }

    private static void addLearningBoardCells(int offsetX, int offsetY, AnchorPane boardPane) {
        int[][] validCells = {
                {0, 3},
                {1, 2}, {1, 3}, {1, 4},
                {2, 1}, {2, 2}, {2, 3}, {2, 4}, {2, 5},
                {3, 1}, {3, 2}, {3, 3}, {3, 4}, {3, 5},
                {4, 1}, {4, 2}, {4, 4}, {4, 5},
        };

        for (int[] pos : validCells) {
            int row = pos[0];
            int col = pos[1];
            int x = offsetX + col * CELL_SIZE;
            int y = offsetY + row * CELL_SIZE;

            Rectangle rect = new Rectangle(CELL_SIZE, CELL_SIZE);
            rect.setLayoutX(x);
            rect.setLayoutY(y);
            rect.setFill(Color.TRANSPARENT);
            rect.setStroke(Color.WHITE);
            boardPane.getChildren().add(rect);

            player1ShipCells.add(new CellPosition(row, col, x, y));
        }
    }

    private static void showCardPreview(Card card) {
        Stage popup = new Stage();
        popup.setTitle("Peeked card");
        String imagePath = "/Images/Polytechnic/cards/" + card.getImagePath();
        URL resource = GameSceneBuilder.class.getResource(imagePath);
        if (resource == null) {
            showInfoPopup("Error", "Image not found: " + imagePath);
            return;
        }
        ImageView imageView = new ImageView(new Image(GameSceneBuilder.class.getResource(imagePath).toExternalForm()));
        imageView.setFitHeight(400);
        imageView.setPreserveRatio(true);
        VBox box = new VBox(imageView);
        box.setStyle("-fx-background-color: black; -fx-padding: 10;");
        Scene scene = new Scene(box);
        popup.setScene(scene);
        popup.show();
    }

    private static void showInfoPopup(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static List<String> getPlayers() {
        return players;
    }

    public static Map<String, PlayerBoardView> getPlayerBoardViews() {
        return playerBoardViews;
    }

    public static PlayerBoardView getPlayerBoardView(String nickname) {
        return playerBoardViews.get(nickname);
    }

    public static void updatePlayerBoardTileGui(String nickname, String tileToAdd, int row, int column) {
        AnchorPane board = playerBoardMap.get(nickname);
        System.out.println("✅ [update] Sto usando board hash=" + System.identityHashCode(board));

        if (board == null) {
            System.err.println("❌ Board GUI non trovata per " + nickname);
            return;
        }

        System.out.println("🎯 Board trovata → hash=" + System.identityHashCode(board));

        Tile tile = TileFactory.createTile(tileToAdd, row, column, null);
        if (tile == null) return;

        String imagePath = "/Images/Polytechnic/tiles/" + tileToAdd;
        ImageTile guiTile = new ImageTile( imagePath);
        guiTile.reveal();
        guiTile.setFitWidth(37);
        guiTile.setFitHeight(37);

        int x = 14 + (column - 4) * 37;
        int y = 10 + (row - 5) * 37;

        guiTile.setLayoutX(x);
        guiTile.setLayoutY(y);
        guiTile.setDisable(true);

        Platform.runLater(() -> {
            System.out.println("🧩 Aggiunta tile: " + tileToAdd + " per " + nickname + " @ " + x + "," + y);
            System.out.println("🧾 Prima dell'aggiunta: board children = " + board.getChildren().size());
            guiTile.toFront();
            board.getChildren().add(guiTile);
            board.requestLayout();
            System.out.println("🧾 Dopo l'aggiunta: board children = " + board.getChildren().size());
        });
    }

    public static void addTileToFaceUp(String tilePath) {
        String imageId = tilePath.substring(tilePath.lastIndexOf('/') + 1);
        if (hasTileInPool(imageId)) {
            System.out.println("⛔ Tile già nella tile pool → skip");
            return;
        }
        Platform.runLater(() -> {
            System.out.println("[addTileToFaceUp] Provo ad aggiungere tile face-up: " + tilePath);

            Tile logicTile = TileFactory.createTile(imageId, -1, -1, null);
            if (logicTile == null) {
                System.err.println("❌ [addTileToFaceUp] Impossibile creare Tile logica per " + imageId);
                return;
            }

            ImageTile tile = new ImageTile( "/Images/Polytechnic/tiles/" +tilePath);
            tile.reveal(); // mostra faccia visibile
            tile.setFitWidth(37);
            tile.setFitHeight(37);

            tile.setOnMouseClicked(e -> {
                if (buildPhaseEnded) return;

                if (activeTile != null) {
                    Alert warn = new Alert(Alert.AlertType.WARNING);
                    warn.setTitle("Already selected tile");
                    warn.setHeaderText("You already have a tile selected.");
                    warn.setContentText("Place or discard it before selecting another.");
                    warn.showAndWait();
                    return;
                }

                // Rimuovi la tile attuale dalla tilePoolPane
                tilePoolPane.getChildren().remove(tile);

                // Invia messaggio al controller → farà rimuovere anche negli altri client
                guiRef.sendMessageGUI(new TileDrawnMessage(guiRef.getConnection().getNickname(), tile.getImagePath()));

                // Crea una nuova istanza logica e grafica
                ImageTile newTile = new ImageTile( tile.getImagePath());
                newTile.reveal();
                newTile.setFitWidth(CELL_SIZE);
                newTile.setFitHeight(CELL_SIZE);
                newTile.setLayoutX(300);
                newTile.setLayoutY(200);
                newTile.setDisable(false);
                activeTile = newTile;

                // Aggiungi alla propria board
                AnchorPane myBoard = playerBoardMap.get(guiRef.getConnection().getNickname());
                myBoard.getChildren().add(newTile);

                // Abilita rotazione
                newTile.setOnMouseClicked(ev -> {
                    if (newTile.equals(activeTile)) {
                        rotateTile(newTile);
                        newTile.add1Rotation();
                    }
                });

                // Abilita drag & drop
                setupTileDragAndDrop(newTile, imageId);

                System.out.println("🟦 Tile face-up selezionata e aggiunta alla board");
            });


            tilePoolPane.getChildren().add(tile);
            System.out.println("✅ [addTileToFaceUp] Tile aggiunta graficamente a tilePoolPane: " + imageId);
            System.out.println("📦 tilePoolPane hash: " + System.identityHashCode(tilePoolPane));
        });
    }

    private static void setupTileDragAndDrop(ImageTile tile, String imageId) {
        final double[] mouseOffsetX = new double[1];
        final double[] mouseOffsetY = new double[1];
        final boolean[] isDragging = {false};

        tile.setOnMousePressed(e -> {
            if (tile.isDisabled()) return;
            mouseOffsetX[0] = e.getSceneX() - tile.getLayoutX();
            mouseOffsetY[0] = e.getSceneY() - tile.getLayoutY();
            isDragging[0] = false;
        });

        tile.setOnMouseDragged(e -> {
            if (tile.isDisabled()) return;
            tile.setLayoutX(e.getSceneX() - mouseOffsetX[0]);
            tile.setLayoutY(e.getSceneY() - mouseOffsetY[0]);
            isDragging[0] = true;
        });

        tile.setOnMouseReleased(e -> {
            if (tile.isDisabled() || !isDragging[0]) return;

            CellPosition nearest = null;
            double minDist = Double.MAX_VALUE;
            for (CellPosition cell : player1ShipCells) {
                String key = cell.row + "," + cell.col;
                if (placedCells.contains(key)) continue;

                boolean adjacent = placedCells.contains((cell.row - 1) + "," + cell.col) ||
                        placedCells.contains((cell.row + 1) + "," + cell.col) ||
                        placedCells.contains(cell.row + "," + (cell.col - 1)) ||
                        placedCells.contains(cell.row + "," + (cell.col + 1));
                if (!placedCells.isEmpty() && !adjacent) continue;

                double dx = tile.getLayoutX() - cell.x;
                double dy = tile.getLayoutY() - cell.y;
                double dist = dx * dx + dy * dy;
                if (dist < minDist) {
                    minDist = dist;
                    nearest = cell;
                }
            }

            if (nearest != null) {
                String key = nearest.row + "," + nearest.col;
                double dx = tile.getLayoutX() - nearest.x;
                double dy = tile.getLayoutY() - nearest.y;
                double snapThreshold = CELL_SIZE / 2.0;

                boolean closeEnough = Math.sqrt(dx * dx + dy * dy) < snapThreshold;

                if (closeEnough && !placedCells.contains(key)) {
                    tile.setLayoutX(nearest.x);
                    tile.setLayoutY(nearest.y);
                    placedCells.add(key);

                    tile.setOnMousePressed(null);
                    tile.setOnMouseDragged(null);
                    tile.setOnMouseReleased(null);
                    tile.setOnScroll(null);
                    tile.setOnMouseClicked(null);
                    tile.setDisable(true);
                    lockedTiles.add(tile);
                    activeTile = null;

                    guiRef.sendMessageGUI(new PlacedTileGuiMessage(
                            guiRef.getConnection().getNickname(),
                            imageId,
                            nearest.row + 5,
                            nearest.col + 4, tile.getNumberOfRotation()
                    ));
                }
            }
        });
    }


    public static boolean hasTileInPool(String imageId) {
        for (Node node : tilePoolPane.getChildren()) {
            if (node instanceof ImageTile tile) {
                if (tile.getImagePath().endsWith(imageId)) return true;
            }
        }
        return false;
    }

    public static Button getHourglassButton() {
        return hourglassButtonRef;
    }



    public static void rotateTile(ImageTile guiTile) {
        guiTile.setRotate((guiTile.getRotate() + 90) % 360);
    }

    public static void startHourglassTimer(Button hourglassButton) {
        System.out.println("[startHourglassTimer] Clessidra locale");

        if (hourglassRunning || hourglassUsedCount >= MAX_HOURGLASS_USES) {
            System.out.println("⛔ Clessidra già in esecuzione o terminata");
            return;
        }

        hourglassUsedCount++;
        hourglassRunning = true;

        Platform.runLater(() -> {
            hourglassButton.setText("⏳ Hourglass (" + (MAX_HOURGLASS_USES - hourglassUsedCount) + ")");
            hourglassButton.setDisable(hourglassUsedCount >= MAX_HOURGLASS_USES);
        });

        hourglassButton.setOnAction(e -> {
            if (!hourglassRunning && hourglassUsedCount < MAX_HOURGLASS_USES) {
                System.out.println("[GUI] Clessidra: invio messaggio al server");
                guiRef.sendMessageGUI(new FlipHourglassMessage(guiRef.getConnection().getNickname()));

                // Disattiva localmente subito
                hourglassButton.setDisable(true);
            }
        });


        startCommonHourglassCountdown();
    }

    public static void startHourglassTimerFromServer(Button hourglassButton) {
        System.out.println("⏳ Avvio clessidra da MESSAGGIO SERVER (ignora flag hourglassRunning)");

        hourglassUsedCount++;
        hourglassRunning = true;

        Platform.runLater(() -> {
            hourglassButton.setText("⏳ Hourglass (" + (MAX_HOURGLASS_USES - hourglassUsedCount) + ")");
            hourglassButton.setDisable(hourglassUsedCount >= MAX_HOURGLASS_USES);
            countdownLabel.setText("⏳ 90");
        });

        startCommonHourglassCountdown();
    }


    private static void startCommonHourglassCountdown() {
        boolean[] thisTimerActive = {true};
        runningFlags.forEach(flag -> flag[0] = false);
        runningFlags.add(thisTimerActive);

        new Thread(() -> {
            int timeLeft = 90;
            while (timeLeft >= 0) {
                if (!thisTimerActive[0]) return;

                final int displayTime = timeLeft;
                Platform.runLater(() -> countdownLabel.setText("⏳ " + displayTime));

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    return;
                }
                timeLeft--;
            }

            if (thisTimerActive[0]) {
                hourglassFinishedCount++;

                Platform.runLater(() -> {
                    countdownLabel.setText("⏳ Time is up!");
                    hourglassRunning = false;
                });
            }
        }).start();
    }

    //Generic Confirmation/error Message
    public void showConfirmation(String message){
        Platform.runLater(() -> PopUpManager.showToast(root, message, false));
    }

    public void showError(String message){
        Platform.runLater(() -> PopUpManager.showToast(root, message, true));
    }

    public StackPane getRoot() {
        return this.root;
    }
}

