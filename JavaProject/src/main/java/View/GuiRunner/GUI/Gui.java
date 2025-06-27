package View.GuiRunner.GUI;

import Controller.Controller;
import Message.*;
import Model.*;
import Network.ClientConnection;
import View.GuiRunner.GUI.scene.gridbaseddraggable.GameSceneBuilder;
import View.TUI.GalaxyTruckersPrintStream;
import View.View;
import View.GuiRunner.GUI.scene.*;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import observer.ViewObservable;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.*;

//import static View.GuiRunner.GUI.scene.gridbaseddraggable.GameSceneBuilder.startHourglassTimer;

public class Gui extends ViewObservable implements View, Serializable {
    private ClientConnection connection;
    private List<Player> currentPlayers;
    private FlightSceneController flightController;
    private static final Set<String> addedFaceUpTiles = new HashSet<>();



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
        Platform.runLater(() -> SceneController.changeRootPane(observers, "Insert_Nickname1.fxml" ));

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
                System.out.println("❗ LobbyOverviewSceneController non disponibile.");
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
    public void showGenericMessage(String genericMessage) {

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
            System.out.println("Controller attivo: " + (generic != null ? generic.getClass().getName() : "null"));

            if (generic instanceof FlightSceneController flightController) {
                flightController.showCard(cardImagePath, cardID);
            } else {
                System.err.println("❌ La scena attiva non è FlightSceneController, cambio scena...");

                FlightSceneController newFlightController = SceneController.switchToFlightScene(this);

                newFlightController.showCard(cardImagePath, cardID);

                // Aggiorna il riferimento locale (opzionale, se usi flightController)
                this.flightController = newFlightController;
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

    }

    @Override
    public void startBuildPhase(int hourglassTime, int maxFlips, List<String> faceDownTiles, List<Player> playerArray) {
        this.currentPlayers = playerArray;
        Platform.runLater(() -> SceneController.switchToBuildScene(this, faceDownTiles, playerArray));
    }

    @Override
    public void updateFaceTileLists(String tilePath) {
        String imageId = tilePath.substring(tilePath.lastIndexOf("/") + 1);
        System.out.println("🔄 [updateFaceTileLists] Tile ricevuta da altro client: " + tilePath);

        if (GameSceneBuilder.hasTileInPool(imageId)) {
            System.out.println("❌ [updateFaceTileLists] Tile già presente, la rimuovo");
            GameSceneBuilder.removeTileFromPool(imageId);
            addedFaceUpTiles.remove(imageId);  // per sicurezza
        } else if (!addedFaceUpTiles.contains(imageId)) {
            System.out.println("➕ [addTileToFaceUp] Provo ad aggiungere tile face-up: " + tilePath);
            GameSceneBuilder.addTileToFaceUp(tilePath);
            addedFaceUpTiles.add(imageId);
        } else {
            System.out.println("🔁 [updateFaceTileLists] Tile già aggiunta precedentemente → ignoro");
        }
    }



    @Override
    public void updatePlayerBoardTileGui(String nickname, String tileToAdd, int row, int column){
        if (nickname.equals(this.connection.getNickname())) return;

        System.out.println("🛰 Messaggio ricevuto per " + nickname + " → [" + row + "," + column + "]");
        System.out.println("⛵ Update per " + nickname + ": " + tileToAdd + " at [" + row + "," + column + "]");

        GameSceneBuilder.updatePlayerBoardTileGui(nickname, tileToAdd, row, column);
    }



    @Override
    public void startGuiHourglassTimer() {
        System.out.println("[CLIENT] Ricevuto FLIP_HOURGLASS → startGuiHourglassTimer()");
        GameSceneBuilder.startHourglassTimerFromServer(GameSceneBuilder.getHourglassButton());
    }





    @Override
    public void startFlightPhase(String[] pathArray) {
        Platform.runLater(() -> {
            FlightSceneController controller = SceneController.switchToFlightScene(this);
            this.flightController = controller;
            controller.updateRocketPositions(pathArray);
        });
    }

    public void refreshGuiBoard(String nickname) {
        if (flightController != null) {
            Platform.runLater(() -> flightController.refreshPlayerView(nickname));
        }
    }


    @Override
    public void showModelUpdate() {

    }

    @Override
    public void askReEnterGame(String nickname) {

    }

    @Override
    public void updatePosition(String[] pathArray){
        ((FlightSceneController) SceneController.getActiveController()).updateRocketPositions(pathArray);
    }

    @Override
    public void showFirstPlayerMessage(String message) {
        //Platform.runLater(() -> PopUpManager.showInfoPopup("First Player", message));

    }

    @Override
    public void showWinner(String winnerName, double score, List<Player> players) {
        Platform.runLater(() -> SceneController.switchToEndGameScene(this, players));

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
    public void updateShip(String nickname, String[][] updatedMatrix ) {

        //non va bene così

//        Player player = getPlayerByNickname(nickname);
//        if (player == null) {
//            System.err.println("❌ Player non trovato: " + nickname);
//            return;
//        }
//
//        player.getMyBoard().updateFromMatrix(updatedMatrix);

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

    private Player getPlayerByNickname(String nickname) {
        if (currentPlayers == null) return null;

        for (Player p : currentPlayers) {
            if (p.getNickname().equals(nickname)) {
                return p;
            }
        }
        return null;
    }

    @Override
    public void addFaceUpTile(String tilePath) {
        Platform.runLater(() -> GameSceneBuilder.addTileToFaceUp(tilePath));
    }




}
