package View.GuiRunner.GUI;

import Controller.Controller;
import Message.*;
import Model.*;
import Network.ClientConnection;
import Network.GameRoom;
import Network.Rmi.RmiClientConnection;
import Network.Socket.SocketClientConnection;
import View.GuiRunner.GUI.scene.gridbaseddraggable.GameSceneBuilder;
import View.TUI.GalaxyTruckersPrintStream;
import View.View;
import View.GuiRunner.GUI.scene.*;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import observer.ViewObservable;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.*;

import static View.GuiRunner.GUI.PopUpManager.showToast;
import static java.lang.System.out;

//import static View.GuiRunner.GUI.scene.gridbaseddraggable.GameSceneBuilder.startHourglassTimer;

public class Gui extends ViewObservable implements View, Serializable {
    private ClientConnection connection;
    private List<String> currentPlayers;
    private FlightSceneController flightController;
    private static final Set<String> addedFaceUpTiles = new HashSet<>();


    @Override
    public void maxPlayerReached(String message)
    {
        Platform.runLater(() -> {
            PopUpManager.showTextPopup(message);
        });
    }

    @Override
    public void setNicknameConnection(String new_nickname)
    {
        Platform.runLater(() -> {
            PopUpManager.showTextPopup("Il tuo nickname di gioco sarà: " + new_nickname + " (se diverso da quello inserito, vuol dire che è già stato selezionato!)");
        });
        this.connection.setNickname(new_nickname);
    }

    public Gui( ClientConnection connection) {
        this.connection = connection;
    }

    public void sendMessageGUI(Message message) {
        this.connection.sendMessageToServer(message);
    }
    public ClientConnection getConnection(){
        return this.connection;
    }


    /**
     * Message to open insert nickname page.
     */
    public String askNickname() {
//        Platform.runLater(() -> SceneController.changeRootPane(observers, "Insert_Nickname1.fxml" ));
//
        return "";
    }

    public void setConnection( ClientConnection connection) {
        this.connection = connection;
    }

    @Override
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
    public void playersLobbyUpdate(List<String> users) {
        Platform.runLater(() -> {
            LobbyOverviewSceneController controller = (LobbyOverviewSceneController) SceneController.getActiveController();
            if (controller != null) {
                controller.updateSingleLobbyPlayers(users);
            } else {
                out.println("❗ LobbyOverviewSceneController non disponibile.");
            }
        });

    }

    @Override
    public void showLoginResponse(boolean validNickname, boolean connectionEstablished) {

    }

    @Override
    public void askWhichPlanet(String sender, List<Integer> availablePlanets, List<List<Integer>> planetCargo) {
        Platform.runLater(() ->
                PopUpManager.showPlanetChoice("Choose a Planet",
                        sender + ", choose a planet from the list:",
                        availablePlanets,
                        chosenPlanet -> sendMessageGUI(new WhichPlanetResponseMessage(sender, chosenPlanet)))
        );
    }

    @Override
    public void askCargoPlacement(String sender, int cargo) {
        Platform.runLater(() ->
                PopUpManager.showRowColPopup("Place Cargo",
                        sender + ", you received cargo with value: " + cargo + ". Choose a storage tile:",
                        (row, col) -> sendMessageGUI(new TileToDeleteFromResponse(sender, row, col)))
        );
    }


    @Override
    public void showPlayersList(List<String> players) {

    }

    @Override
    public void showScoreBoard(Map<String, Integer> scoreBoardMap) {

    }

    @Override
    public void askTileDecision(String sender, String tile, int[] connectors) {

    }

    @Override
    public void askTilePlacement(String sender, String tile, int[] connectors) {

    }

    @Override
    public void askDrawCard(String sender) {
        Platform.runLater(() -> PopUpManager.showDrawCardPopup(sender, (nickname) ->
                sendMessageGUI(new DrawCardMessage(nickname))
        ));
    }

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
            out.println("🔁 [updateFaceTileLists] Tile già aggiunta precedentemente → ignoro");
        }
    }



    @Override
    public void updatePlayerBoardTileGui(String nickname, String tileToAdd, int row, int column){
        if (nickname.equals(this.connection.getNickname())) return;

        out.println("🛰 Messaggio ricevuto per " + nickname + " → [" + row + "," + column + "]");
        out.println("⛵ Update per " + nickname + ": " + tileToAdd + " at [" + row + "," + column + "]");

        GameSceneBuilder.updatePlayerBoardTileGui(nickname, tileToAdd, row, column);
    }



    @Override
    public void startGuiHourglassTimer() {
        out.println("[CLIENT] Ricevuto FLIP_HOURGLASS → startGuiHourglassTimer()");
        GameSceneBuilder.startHourglassTimerFromServer(GameSceneBuilder.getHourglassButton());
    }





    @Override
    public void startFlightPhase(String[] pathArray, List<String> players, Map<String, TileInfo[][]> matrix, Map<String, Integer> batteries, Map<String, Integer> cargo, Map<String, Integer> passengers, Map<String, Integer> aliens, Map<String, Double> points, boolean isLearningFlight) {
        Platform.runLater(() -> {
            FlightSceneController controller = SceneController.switchToFlightScene( this, players,  matrix,  batteries,  cargo,  passengers,  aliens, points,  isLearningFlight);
            this.flightController = controller;
            controller.updateRocketPositions(pathArray);
        });
    }


    @Override
    public void showModelUpdate() {

    }

    @Override
    public void askReEnterGame(String nickname) {

    }

    @Override
    public void updatePosition(String[] pathArray){
        out.println("Update position arrivato alla gui, lo mando al FlightSceneController");
        Platform.runLater(() -> {
            FlightSceneController controller = (FlightSceneController) SceneController.getActiveController();
            if (controller != null) {
                controller.updateRocketPositions(pathArray);
            }
        });
    }

    @Override
    public void showFirstPlayerMessage(String message) {
        //Platform.runLater(() -> PopUpManager.showInfoPopup("First Player", message));

    }

    @Override
    public void showWinner(String winnerName, double score, Map<String, Double> finalScores)  {
        Platform.runLater(() -> SceneController.switchToEndGameScene(this, finalScores));

    }


    @Override
    public void askLearningFlight() {
    }

    @Override
    public void askNicknameControl() {
    }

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

    @Override
    public void firstPlayerCommunication(String sender) {
    }

    @Override
    public void updateShip(List<String> nickname, Map<String, TileInfo[][]> matrix, Map<String, Integer>  batteries, Map<String, Integer>  cargo, Map<String, Integer>  passengers, Map<String, Integer>  aliens, Map<String, Double> points) {
        out.println("update ship arriva alla gui e sto per chiamare refreshPlayerView");
        if (flightController != null) {
            Platform.runLater(() -> flightController.refreshPlayerView(nickname,matrix,batteries,cargo,passengers,aliens, points));
        }
    }


    @Override
    public void printShipRepresentation(String shipRepresentation) {
    }

    @Override
    public void askStockIndex(){

    }
    @Override
    public void askFaceUpIndex(){

    }

    @Override
    public void simulateBuildingPhaseActions(boolean isLearningFlight) {

    }

    @Override
    public void askPassengerTile(String sender) {
        Platform.runLater(() ->
                PopUpManager.showRowColPopup("Remove Passenger",
                        sender + ", choose a tile to remove a passenger from:",
                        (row, col) -> sendMessageGUI(new TileToDeleteFromResponse(sender, row, col)))
        );
    }

    @Override
    public void askBatteryTile(String sender) {
        Platform.runLater(() ->
                PopUpManager.showRowColPopup("Remove Battery",
                        sender + ", choose a tile to remove a battery from:",
                        (row, col) -> sendMessageGUI(new TileToDeleteFromResponse(sender, row, col)))
        );
    }


    @Override
    public void addFaceUpTile(String tilePath) {
        Platform.runLater(() -> GameSceneBuilder.addTileToFaceUp(tilePath));
    }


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
                out.println("⚠️ Nessun controller valido per showConfirmation per il messaggio: " + message);
            }
        });
    }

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
                out.println("⚠️ Nessun controller valido per showConfirmation per il messaggio: " + message);
            }
        });
    }

}
