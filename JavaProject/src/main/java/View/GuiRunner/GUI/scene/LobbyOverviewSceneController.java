package View.GuiRunner.GUI.scene;

import Message.JoinGameMessage;
import Network.ClientConnection;
import Network.ConnectionFactory;
import Network.Rmi.GameServerImpl;
import Network.Rmi.GameServerInterface;
import Network.Rmi.RmiClientConnection;
import Network.RoomManager;
import Network.Socket.SocketClientConnection;
import View.GuiRunner.GUI.Gui;
import View.GuiRunner.GUI.PopUpManager;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import observer.ViewObservable;

import java.net.URL;
import java.util.*;

public class LobbyOverviewSceneController extends ViewObservable implements Initializable, GenericSceneController {

    @FXML private TextField ipField;
    @FXML private TextField portField;
    @FXML private ChoiceBox<String> ConnectionTypeChoiceBox;
    @FXML private CheckBox trialModeCheckBox;
    @FXML private Button confirmRoomButton;
    @FXML private VBox lobbyListContainer;
    @FXML private Button refreshButton;
    private Gui gui;

    public void setGui(Gui gui) {
        this.gui = gui;

    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("✅ LobbyOverViewSceneController inizializzato");
        //initializeButtons();
    }
    /*
    private void initializeButtons() {
        if (refreshButton != null) {
            refreshButton.setOnAction(event -> {
                System.out.println("🔁 Refresh button clicked");
                updateLobbyPlayers();
            });
        }
    }

     */
    /*
    public void updateLobbyPlayers(List<String> persons) {
        Platform.runLater(() -> {
        VBox roomsBox = new VBox();
        roomsBox.setStyle("-fx-border-color: black; -fx-background-color: lightgray; -fx-padding: 10;");
        roomsBox.setSpacing(10);
        roomsBox.setPadding(new Insets(10));

        ClientConnection connection = gui.getConnection();

        if (connection == null) {
            System.out.println("❌ Connessione non trovata.");
            return;
        }

        RoomManager roomManager;
        if (connection instanceof RmiClientConnection) {
            roomManager = GameServerInterface.roomManager;
            System.out.println("RoomManager per RMI.");
        } else {
            roomManager = ((SocketClientConnection) connection).getServer().roomManager;
            System.out.println("RoomManager per Socket.");
        }

        if (roomManager == null) {
            System.out.println("❌ RoomManager non disponibile.");
            return;
        }

        Map<String, List<String>> rooms = roomManager.listRooms();

        for (Map.Entry<String, List<String>> entry : rooms.entrySet()) {

            VBox roomBox = new VBox();
            roomBox.setStyle("-fx-border-color: black; -fx-background-color: lightgray; -fx-padding: 10;");
            roomBox.setSpacing(5);

            Label roomName = new Label("Room: " + entry.getKey());
            roomName.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");
            roomBox.getChildren().add(roomName);

            for (String player : entry.getValue()) {
                Label playerLabel = new Label("👤 "  + player);
                roomBox.getChildren().add(playerLabel);
            }

            roomsBox.getChildren().add(roomBox);
        }

        // Inserisci roomsBox nel contenitore della lobby
        lobbyListContainer.getChildren().add(roomsBox);
        });
    }


     */







    public void updateSingleLobbyPlayers(List<String> players) {
        Platform.runLater(() -> {
            lobbyListContainer.getChildren().clear();

            VBox playersBox = new VBox(5);
            playersBox.setPadding(new Insets(10));
            playersBox.setStyle("-fx-border-color: darkgray; -fx-background-color: #e8f4ff;");

            Label title = new Label("Players in lobby:");
            title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

            playersBox.getChildren().add(title);

            String room = this.gui.getConnection().getRoomName();
            Label roomName = new Label("Room: " + room);
            roomName.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");
            playersBox.getChildren().add(roomName);

            for (String player : players) {
                Label playerLabel = new Label("👤 " + player);
                playersBox.getChildren().add(playerLabel);
            }

            lobbyListContainer.getChildren().add(playersBox);
        });
    }


}