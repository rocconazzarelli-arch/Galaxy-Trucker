package View.GuiRunner.GUI.scene;

import Message.JoinGameMessage;
import Network.ClientConnection;
import Network.ConnectionFactory;
import View.GuiRunner.GUI.PopUpManager;
import View.GuiRunner.GUI.SceneController;
import View.GuiRunner.GUI.Gui;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import observer.ViewObservable;

import java.io.Serializable;
import java.net.URL;
import java.rmi.RemoteException;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controller for the room configuration scene.
 * Allows the player to enter connection details, choose protocol, and optionally create or join a room.
 */
public class RoomConfigurationSceneController extends ViewObservable implements GenericSceneController {

    private TextField ipField;
    private TextField portField;
    private ChoiceBox<String> connectionTypeChoiceBox;
    private CheckBox trialModeCheckBox;
    private Button confirmRoomButton;
    private Gui gui;

    /**
     * Sets the GUI instance used by this controller.
     *
     * @param gui the Gui reference
     */
    public void setGui(Gui gui) {
        this.gui = gui;
    }

    /**
     * Creates and returns the scene for configuring room and connection options.
     *
     * @return the configuration scene
     */
    public Scene createScene() {
        SceneController.setActiveController(this);
        ImageView background = new ImageView(
                new Image(RoomConfigurationSceneController.class.getResource("/Images/start_screen.PNG").toExternalForm()));
        background.setFitWidth(1477);
        background.setFitHeight(930);

        VBox contentBox = new VBox(20);
        contentBox.setMaxWidth(900);
        contentBox.setStyle("-fx-background-color: rgba(0,0,0,0.35);");
        contentBox.setPadding(new Insets(30));
        contentBox.setLayoutY(30);
        contentBox.setAlignment(javafx.geometry.Pos.TOP_CENTER);

        Label titleLabel = new Label("Room Setup");
        titleLabel.setFont(Font.font("Orbitron", 32));
        titleLabel.setTextFill(Color.GOLD);
        titleLabel.setStyle("-fx-font-weight: bold;");

        Label ipLabel = createLabel("IP Address:");
        ipField = new TextField();
        ipField.setMaxWidth(300);
        ipField.setStyle("-fx-font-size: 14px;");

        Label portLabel = createLabel("Port:");
        portField = new TextField();
        portField.setPromptText("2728");
        portField.setMaxWidth(300);
        portField.setStyle("-fx-font-size: 14px;");

        Label connLabel = createLabel("Connection Type:");
        connectionTypeChoiceBox = new ChoiceBox<>();
        connectionTypeChoiceBox.getItems().addAll("RMI", "SOCKET");
        connectionTypeChoiceBox.setValue("Socket");
        connectionTypeChoiceBox.setMaxWidth(300);
        connectionTypeChoiceBox.setStyle("-fx-font-size: 14px;");

        trialModeCheckBox = new CheckBox("🧪 Trial Flight mode");
        trialModeCheckBox.setStyle("-fx-text-fill: white; -fx-font-size: 16px;");

        confirmRoomButton = new Button("Confirm");
        confirmRoomButton.setStyle("-fx-background-color: #DAA520; -fx-text-fill: white; -fx-font-size: 16px;");
        confirmRoomButton.setMaxWidth(200);
        confirmRoomButton.setOnAction(this::onConfirmRoom);

        contentBox.getChildren().addAll(
                titleLabel,
                ipLabel, ipField,
                portLabel, portField,
                connLabel, connectionTypeChoiceBox,
                trialModeCheckBox,
                confirmRoomButton
        );

        StackPane root = new StackPane(background, contentBox);
        return new Scene(root, 1477, 930);
    }

    /**
     * Creates a styled label used in the form.
     *
     * @param text the label text
     * @return the styled label
     */
    private Label createLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial Black", 18));
        label.setTextFill(Color.WHITE);
        return label;
    }

    /**
     * Handles the "Confirm" button click.
     * Validates the form, asks whether to create or join a room, and then starts the connection process.
     *
     * @param actionEvent the button click event
     */
    public void onConfirmRoom(ActionEvent actionEvent) {

          String nickname = AppState.getNickname();
          if (nickname == null || nickname.isEmpty()) {
              showAlert("Nickname non valido. Torna indietro e inseriscilo.");
              return;
          }

          String ip = ipField.getText().trim();
          String portText = portField.getText().trim();
          String protocol = connectionTypeChoiceBox.getValue();
          boolean isTrialMode = trialModeCheckBox.isSelected();

          if (ip.isEmpty() || portText.isEmpty()) {
              showAlert("IP e porta sono obbligatori.");
              return;
          }

          int port;
          try {
              port = Integer.parseInt(portText);
          } catch (NumberFormatException e) {
              showAlert("La porta deve essere un numero valido.");
              return;
          }

          int connectionType = protocol.equalsIgnoreCase("SOCKET") ? 0 : 1;

        PopUpManager.showYesNo(
                "Do you want to create a new room?",
                isCreating -> {
                    if (isCreating) {
                        PopUpManager.showTextInputPopup("Room Name", "Insert the name of the room:", "room", roomName -> {
                            connectAndSendMessages(roomName, nickname, ip, port, connectionType, true);
                        });
                    } else {
                        PopUpManager.showTextInputPopup("Room Name", "Insert the name of the room:", "room", roomName -> {
                            connectAndSendMessages(roomName, nickname, ip, port, connectionType, false);
                        });

                    }
                }
        );
    }

    /**
     * Connects to the server using the provided data, sets the GUI connection, and switches to the lobby scene.
     *
     * @param roomName the name of the room
     * @param nickname the nickname of the player
     * @param ip the server IP
     * @param port the server port
     * @param connectionType 0 for SOCKET, 1 for RMI
     * @param isFirstPlayer whether this client is the room creator
     */
    private void connectAndSendMessages(String roomName, String nickname, String ip, int port, int connectionType, boolean isFirstPlayer) {
        try {
            ConnectionFactory connectionFactory = new ConnectionFactory();
            ClientConnection connection = connectionFactory.createConnection(
                    connectionType, nickname, ip, port, gui, roomName
            );

            gui.setConnection(connection);
            gui.sendMessageGUI(new JoinGameMessage(nickname, roomName));

            System.out.println("✅ Connessione a " + ip + ":" + port + " con room: " + roomName);

            LobbyOverviewSceneController lobbyController = new LobbyOverviewSceneController();
            lobbyController.setGui(gui);
            lobbyController.addAllObservers(observers);

            Scene lobbyScene = lobbyController.createScene();
            SceneController.getMainStage().setScene(lobbyScene);
        } catch (Exception e) {
            showAlert("Errore durante la connessione: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Displays an error popup with the given message.
     *
     * @param message the message to show
     */
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Errore");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
