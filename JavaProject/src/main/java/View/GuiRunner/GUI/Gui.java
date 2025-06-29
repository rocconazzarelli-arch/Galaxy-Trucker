package View.GuiRunner.GUI;

import Message.*;
import Model.*;
import Network.ClientConnection;
import View.GuiRunner.GUI.scene.gridbaseddraggable.GameSceneBuilder;
import View.View;
import View.GuiRunner.GUI.scene.*;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import observer.ViewObservable;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.*;

/**
 * Main JavaFX-based GUI view for the client.
 * Handles user interaction, scene transitions, and communication with the server.
 */
public class Gui extends ViewObservable implements View, Serializable {
    private ClientConnection connection;
    private List<String> currentPlayers;
    private FlightSceneController flightController;
    private static final Set<String> addedFaceUpTiles = new HashSet<>();

    @Override
    /**
     * Sets the nickname for the player and shows a confirmation popup.
     *
     * @param new_nickname the nickname assigned or confirmed by the server
     */
    public void setNicknameConnection(String new_nickname)
    {
        Platform.runLater(() -> {
            PopUpManager.showTextPopup("Il tuo nickname di gioco sarà: " + new_nickname + " (se diverso da quello inserito, vuol dire che è già stato selezionato!)");
        });
        this.connection.setNickname(new_nickname);
    }

    /**
     * Constructs the GUI with a given client connection.
     *
     * @param connection the connection to use
     */
    public Gui( ClientConnection connection) {
        this.connection = connection;
    }

    /**
     * Sends a message to the server via the current connection.
     *
     * @param message the message to send
     */
    public void sendMessageGUI(Message message) {
        this.connection.sendMessageToServer(message);
    }

    /**
     * Returns the current client connection.
     *
     * @return the connection
     */
    public ClientConnection getConnection(){
        return this.connection;
    }


    /**
     * Opens the nickname insertion scene (currently unused).
     *
     * @return an empty string
     */
    public String askNickname() {
        return "";
    }

    /**
     * Constructs the GUI with a given client connection.
     *
     * @param connection the connection to use
     */
    public void setConnection( ClientConnection connection) {
        this.connection = connection;
    }

    @Override
    /**
     * Asks the first player to choose the total number of players for the game.
     */
    public void askPlayersNumber() {
        Platform.runLater(() -> {
            List<Integer> options = List.of(2, 3, 4); // o quello che desideri
            PopUpManager.showChoicePopup(
                    "Choose Players Number",
                    "You are the first player. Choose the total number of players:",
                    options,
                    number -> sendMessageGUI(new MaxPlayersMessage(connection.getNickname(), number))
            );
        });
    }

    @Override
    /**
     * Updates the lobby view with the current list of connected players.
     *
     * @param users the nicknames of players in the lobby
     */
    public void playersLobbyUpdate(List<String> users) {
        Platform.runLater(() -> {
            LobbyOverviewSceneController controller = (LobbyOverviewSceneController) SceneController.getActiveController();
            if (controller != null) {
                controller.updateSingleLobbyPlayers(users);
            } else {
                System.out.println("❗ LobbyOverviewSceneController non disponibile.");
            }
        });

    }

    @Override
    /**
     * Handles the result of the login attempt.
     *
     * @param validNickname true if the nickname was accepted
     * @param connectionEstablished true if the connection to the server was successful
     */
    public void showLoginResponse(boolean validNickname, boolean connectionEstablished) {
    }

    @Override
    /**
     * Asks the player to choose a planet from a list.
     *
     * @param sender the player making the choice
     * @param availablePlanets list of available planet IDs
     * @param planetCargo cargo contents per planet
     */
    public void askWhichPlanet(String sender, List<Integer> availablePlanets, List<List<Integer>> planetCargo) {
        Platform.runLater(() ->
                PopUpManager.showPlanetChoice("Choose a Planet",
                        sender + ", choose a planet from the list:",
                        availablePlanets,
                        chosenPlanet -> sendMessageGUI(new WhichPlanetResponseMessage(sender, chosenPlanet)))
        );
    }

    @Override
    /**
     * Asks the player to place a cargo on a specific storage tile.
     *
     * @param sender the player placing the cargo
     * @param cargo the cargo value received
     */
    public void askCargoPlacement(String sender, int cargo) {
        Platform.runLater(() ->
                PopUpManager.showRowColPopup("Place Cargo",
                        sender + ", you received cargo with value: " + cargo + ". Choose a storage tile:",
                        (row, col) -> sendMessageGUI(new TileToDeleteFromResponse(sender, row, col)))
        );
    }


    @Override
    /**
     * Displays the full list of players (e.g. in lobby or in-game).
     *
     * @param players list of player nicknames
     */
    public void showPlayersList(List<String> players) {}

    @Override
    /**
     * Displays the final or current scoreboard.
     *
     * @param scoreBoardMap map of players and their scores
     */
    public void showScoreBoard(Map<String, Integer> scoreBoardMap) {}

    /**
     * Asks the player what to do with a drawn tile (e.g., place, reserve, discard).
     *
     * @param sender the player making the decision
     * @param tile the tile identifier
     * @param connectors the tile's connectors
     */
    @Override
    public void askTileDecision(String sender, String tile, int[] connectors) {

    }

    /**
     * Asks the player to choose a position to place the given tile.
     *
     * @param sender the player placing the tile
     * @param tile the tile identifier
     * @param connectors the tile's connectors
     */
    @Override
    public void askTilePlacement(String sender, String tile, int[] connectors) {

    }

    /**
     * Asks the player to draw the next event card.
     *
     * @param sender the player who must draw the card
     */
    @Override
    public void askDrawCard(String sender) {
        Platform.runLater(() -> PopUpManager.showDrawCardPopup(sender, (nickname) ->
                sendMessageGUI(new DrawCardMessage(nickname))
        ));
    }

    /**
     * Displays a card to the player during the flight phase.
     *
     * @param sender the player viewing the card
     * @param cardString the card's textual description
     * @param cardImagePath the path to the card image
     * @param cardID the ID of the card
     */
    @Override
    public void askShowCard(String sender, String cardString, String cardImagePath, int cardID){
        Platform.runLater(() -> {
            GenericSceneController generic = SceneController.getActiveController();

            if (generic instanceof FlightSceneController flightController) {
                flightController.showCard(cardImagePath, cardID);
            } else {
                System.err.println("❌ La scena attiva non è FlightSceneController, cambio scena...");

//                FlightSceneController newFlightController = SceneController.switchToFlightScene(this);

                ((FlightSceneController)generic).showCard(cardImagePath, cardID);

            }
        });
    }

    /**
     * Asks the player if they want to explore (yes/no).
     *
     * @param sender the player receiving the question
     */
    @Override
    public void askExplore(String sender) {
        Platform.runLater(() -> {
            String question = sender + ", do you want to explore?";
            ((FlightSceneController) SceneController.getActiveController())
                    .askYesNoQuestion(question, response -> {
                        sendMessageGUI(new BooleanResponseMessage(sender, response));
                    });
        });
    }

    /**
     * Asks the player if they want to use a battery to activate the shield in a specific direction.
     *
     * @param sender the player receiving the request
     * @param direction the direction of the incoming meteor (0 = up, 1 = right, 2 = down, 3 = left)
     */
    @Override
    public void askUseBatteryShield(String sender, int direction) {
        Platform.runLater(() -> {
            String dirText = switch (direction) {
                case 0 -> "up";
                case 1 -> "right";
                case 2 -> "down";
                case 3 -> "left";
                default -> "unknown";
            };

            String question = sender + ", a meteor is coming from " + dirText + ". Use a battery to activate shield?";
            ((FlightSceneController) SceneController.getActiveController())
                    .askYesNoQuestion(question, response -> {
                        sendMessageGUI(new BooleanResponseMessage(this.connection.getNickname(), response));
                    });
        });
    }

    /**
     * Asks the player if they want to use a battery to power the drill.
     *
     * @param sender the player receiving the request
     */
    @Override
    public void askUseBatteryDrill(String sender) {
        Platform.runLater(() -> {
            String question = sender + ", do you want to use a battery to power the drill?";
            ((FlightSceneController) SceneController.getActiveController())
                    .askYesNoQuestion(question, response -> {
                        sendMessageGUI(new BooleanResponseMessage(this.connection.getNickname(), response));
                    });
        });
    }

    /**
     * Asks the player if they want to use a battery to power the heater.
     *
     * @param sender the player receiving the request
     */
    @Override
    public void askUseBatteryHeater(String sender) {
        Platform.runLater(() -> {
            String question = sender + ", do you want to use a battery to power the heater?";
            ((FlightSceneController) SceneController.getActiveController())
                    .askYesNoQuestion(question, response -> {
                        sendMessageGUI(new BooleanResponseMessage(this.connection.getNickname(), response));
                    });
        });
    }

    /**
     * Asks the player to choose a passenger type to place on a tile.
     *
     * @param sender the player making the choice
     * @param row the row of the tile
     * @param col the column of the tile
     */
    @Override
    public void askPassengerType(String sender, int row, int col) {
        Platform.runLater(() -> {
            // Messaggio al giocatore
            String message = sender + ", choose the type of passenger to add at (" + row + "," + col + "):";

            // Crea pulsanti
            ButtonType astronautBtn = new ButtonType("Astronaut");
            ButtonType brownBtn = new ButtonType("Brown Alien");
            ButtonType purpleBtn = new ButtonType("Purple Alien");

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Passenger Selection");
            alert.setHeaderText(message);
            alert.getButtonTypes().setAll(astronautBtn, brownBtn, purpleBtn);

            Optional<ButtonType> result = alert.showAndWait();
            String choice = "ASTRONAUT"; // default

            if (result.isPresent()) {
                if (result.get() == brownBtn) {
                    choice = "BROWN";
                } else if (result.get() == purpleBtn) {
                    choice = "PURPLE";
                }
            }

            sendMessageGUI(new PassengerTypeStringMessage(getConnection().getNickname(), choice, row, col));
        });
    }

    @Override
    /**
     * Starts the build phase scene for the current player.
     *
     * @param hourglassTime total time for the hourglass (0 if trial flight)
     * @param maxFlips maximum allowed flips of the hourglass
     * @param faceDownTiles list of face-down tile image paths
     * @param playerArray list of all player nicknames
     * @param playerColor the color assigned to the current player
     */
    public void startBuildPhase(int hourglassTime, int maxFlips, List<String> faceDownTiles, List<String> playerArray, String playerColor) {
        this.currentPlayers = playerArray;
        boolean isLearningFlight;
        if(hourglassTime !=0) {
            isLearningFlight = false;
        }else {
            isLearningFlight = true;
        }
        Platform.runLater(() -> SceneController.switchToBuildScene(this, faceDownTiles, playerArray,  playerColor, isLearningFlight));


    }

    /**
     * Updates the pool of face-up tiles in the GUI based on tile ID.
     *
     * @param tilePath the full path to the tile image
     */
    @Override
    public void updateFaceTileLists(String tilePath) {
        String imageId = tilePath.substring(tilePath.lastIndexOf("/") + 1);
        if (GameSceneBuilder.hasTileInPool(imageId)) {
            GameSceneBuilder.removeTileFromPool(imageId);
            addedFaceUpTiles.remove(imageId);  // per sicurezza
        } else if (!addedFaceUpTiles.contains(imageId)) {
            GameSceneBuilder.addTileToFaceUp(tilePath);
            addedFaceUpTiles.add(imageId);
        } else {
            System.out.println("🔁 [updateFaceTileLists] Tile già aggiunta precedentemente → ignoro");
        }
    }

    /**
     * Updates the board of another player in the GUI.
     *
     * @param nickname the name of the player whose board to update
     * @param tileToAdd the ID of the tile to place
     * @param row the row of placement
     * @param column the column of placement
     */
    @Override
    public void updatePlayerBoardTileGui(String nickname, String tileToAdd, int row, int column){
        if (nickname.equals(this.connection.getNickname())) return;

        System.out.println("🛰 Messaggio ricevuto per " + nickname + " → [" + row + "," + column + "]");
        System.out.println("⛵ Update per " + nickname + ": " + tileToAdd + " at [" + row + "," + column + "]");

        GameSceneBuilder.updatePlayerBoardTileGui(nickname, tileToAdd, row, column);
    }

    /**
     * Starts the hourglass countdown in the GUI, triggered by the server.
     */
    @Override
    public void startGuiHourglassTimer() {
        System.out.println("[CLIENT] Ricevuto FLIP_HOURGLASS → startGuiHourglassTimer()");
        GameSceneBuilder.startHourglassTimerFromServer(GameSceneBuilder.getHourglassButton());
    }


    /**
     * Starts the flight phase scene with full game state for all players.
     *
     * @param pathArray the sequence of event card IDs
     * @param players list of players
     * @param matrix tile matrix for each player's ship
     * @param batteries battery count per player
     * @param cargo cargo count per player
     * @param passengers passenger count per player
     * @param aliens alien count per player
     * @param points point total per player
     * @param isLearningFlight true if this is a trial/learning flight
     */
    @Override
    public void startFlightPhase(String[] pathArray, List<String> players, Map<String, TileInfo[][]> matrix, Map<String, Integer> batteries, Map<String, Integer> cargo, Map<String, Integer> passengers, Map<String, Integer> aliens, Map<String, Double> points, boolean isLearningFlight) {
        Platform.runLater(() -> {
            FlightSceneController controller = SceneController.switchToFlightScene( this, players,  matrix,  batteries,  cargo,  passengers,  aliens, points,  isLearningFlight);
            this.flightController = controller;
            controller.updateRocketPositions(pathArray);
        });
    }


    /**
     * Called when the game model is updated (not yet implemented).
     */
    @Override
    public void showModelUpdate() {

    }

    /**
     * Asks the player if they want to re-enter an ongoing game (not yet implemented).
     *
     * @param nickname the nickname of the reconnecting player
     */
    @Override
    public void askReEnterGame(String nickname) {}

    /**
     * Updates the positions of rockets on the flight track.
     *
     * @param pathArray updated path containing rocket positions
     */
    @Override
    public void updatePosition(String[] pathArray){
        Platform.runLater(() -> {
            FlightSceneController controller = (FlightSceneController) SceneController.getActiveController();
            if (controller != null) {
                controller.updateRocketPositions(pathArray);
            }
        });
    }

    /**
     * Shows a message to the first player (not implemented).
     *
     * @param message the message to display
     */
    @Override
    public void showFirstPlayerMessage(String message) {
    }

    /**
     * Switches to the end game scene and shows final scores.
     *
     * @param winnerName name of the winning player
     * @param score the winner's score
     * @param finalScores map of all players and their final scores
     */
    @Override
    public void showWinner(String winnerName, double score, Map<String, Double> finalScores)  {
        Platform.runLater(() -> SceneController.switchToEndGameScene(this, finalScores));

    }

    /**
     * Asks if the player wants to play a learning flight (not implemented).
     */
    @Override
    public void askLearningFlight() {
    }

    /**
     * Asks the player to confirm or re-enter their nickname (not implemented).
     */
    @Override
    public void askNicknameControl() {
    }

    /**
     * Asks the player whether to keep a specific type of cargo.
     *
     * @param sender the player being asked
     * @param cargoType the type of cargo
     */
    @Override
    public void askKeepCargo(String sender, int cargoType) {
        Platform.runLater(() -> {
            String question = sender + ", do you want to keep the cargo: " + cargoType + "?";
            ((FlightSceneController) SceneController.getActiveController())
                    .askYesNoQuestion(question, response -> {
                        sendMessageGUI(new BooleanResponseMessage(this.connection.getNickname(), response));
                    });
        });
    }

    /**
     * Asks the player whether they want to retire from the game.
     *
     * @param sender the player being asked
     */
    @Override
    public void askRetire(String sender) {
        Platform.runLater(() -> {
            String question = sender + ", do you want to retire?";
            ((FlightSceneController) SceneController.getActiveController())
                    .askYesNoQuestion(question, response -> {
                        sendMessageGUI(new BooleanResponseMessage(this.connection.getNickname(), response));
                    });
        });
    }

    /**
     * Informs the first player that they are the host (not implemented).
     *
     * @param sender the player being notified
     */
    @Override
    public void firstPlayerCommunication(String sender) {
    }

    /**
     * Updates the GUI with the latest ship status for all players.
     *
     * @param nickname list of player nicknames
     * @param matrix ship layout for each player
     * @param batteries battery count per player
     * @param cargo cargo count per player
     * @param passengers passenger count per player
     * @param aliens alien count per player
     * @param points score per player
     */
    @Override
    public void updateShip(List<String> nickname, Map<String, TileInfo[][]> matrix, Map<String, Integer>  batteries, Map<String, Integer>  cargo, Map<String, Integer>  passengers, Map<String, Integer>  aliens, Map<String, Double> points) {
        if (flightController != null) {
            Platform.runLater(() -> flightController.refreshPlayerView(nickname,matrix,batteries,cargo,passengers,aliens, points));
        }
    }

    /**
     * Prints a text-based representation of the player's ship (not implemented).
     *
     * @param shipRepresentation the formatted ship layout
     */
    @Override
    public void printShipRepresentation(String shipRepresentation) {
    }

    /**
     * Asks the player to select a tile from their cargo stock (not implemented).
     */
    @Override
    public void askStockIndex(){}

    /**
     * Asks the player to select a face-up tile (not implemented).
     */
    @Override
    public void askFaceUpIndex(){}

    /**
     * Simulates a full building phase (used in test/trial mode).
     *
     * @param isLearningFlight true if in learning mode
     */
    @Override
    public void simulateBuildingPhaseActions(boolean isLearningFlight) {}

    /**
     * Asks the player to choose a tile from which to remove a passenger.
     *
     * @param sender the player making the choice
     */
    @Override
    public void askPassengerTile(String sender) {
        Platform.runLater(() ->
                PopUpManager.showRowColPopup("Remove Passenger",
                        sender + ", choose a tile to remove a passenger from:",
                        (row, col) -> sendMessageGUI(new TileToDeleteFromResponse(sender, row, col)))
        );
    }

    /**
     * Asks the player to choose a tile from which to remove a battery.
     *
     * @param sender the player making the choice
     */
    @Override
    public void askBatteryTile(String sender) {
        Platform.runLater(() ->
                PopUpManager.showRowColPopup("Remove Battery",
                        sender + ", choose a tile to remove a battery from:",
                        (row, col) -> sendMessageGUI(new TileToDeleteFromResponse(sender, row, col)))
        );
    }

    /**
     * Adds a tile to the list of face-up tiles in the shared pool.
     *
     * @param tilePath the image path of the tile
     */
    @Override
    public void addFaceUpTile(String tilePath) {
        Platform.runLater(() -> GameSceneBuilder.addTileToFaceUp(tilePath));
    }


    /**
     * Displays a confirmation message in the current scene.
     *
     * @param gui true if the GUI is active
     * @param message the message to show
     */
    @Override
    public void genericConfirmation(boolean gui, String message){
        if (!gui) return;
        Platform.runLater(() -> {
            Object controller = SceneController.getActiveController();

            if (controller instanceof GameSceneBuilder) {
                ((GameSceneBuilder) controller).showConfirmation(message);
            } else if (controller instanceof FlightSceneController) {
                ((FlightSceneController) controller).showConfirmation(message);
            } else if (controller instanceof EndGameSceneBuilder) {
                ((EndGameSceneBuilder) controller).showConfirmation(message);
            } else {
                System.out.println("⚠️ Nessun controller valido per showConfirmation per il messaggio: " + message);
            }
        });
    }

    /**
     * Displays an error message in the current scene.
     *
     * @param gui true if the GUI is active
     * @param message the error message to show
     */
    @Override
    public void genericError(boolean gui, String message){
        if (!gui) return;
        Platform.runLater(() -> {
            Object controller = SceneController.getActiveController();

            if (controller instanceof GameSceneBuilder) {
                ((GameSceneBuilder) controller).showConfirmation(message);
            } else if (controller instanceof FlightSceneController) {
                ((FlightSceneController) controller).showConfirmation(message);
            } else if (controller instanceof EndGameSceneBuilder) {
                ((EndGameSceneBuilder) controller).showConfirmation(message);
            } else {
                System.out.println("⚠️ Nessun controller valido per showConfirmation per il messaggio: " + message);
            }
        });
    }

}
