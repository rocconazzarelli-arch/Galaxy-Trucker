package View.GuiRunner.GUI.scene;

import Message.AskMaxPlayersMessage;
import Message.FirstPlayerMessage;
import Message.JoinGameMessage;
import Network.ClientConnection;
import Network.ConnectionFactory;
import Network.Rmi.RmiClientConnection;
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
import java.util.Optional;
import java.util.ResourceBundle;

public class RoomConfigurationSceneController extends ViewObservable implements GenericSceneController {

    private TextField ipField;
    private TextField portField;
    private ChoiceBox<String> connectionTypeChoiceBox;
    private CheckBox trialModeCheckBox;
    private Button confirmRoomButton;
    private Gui gui;

    public void setGui(Gui gui) {
        this.gui = gui;
    }

    public Scene createScene() {
        SceneController.setActiveController(this);
        // Background
        ImageView background = new ImageView(
                new Image(RoomConfigurationSceneController.class.getResource("/Images/start_screen.PNG").toExternalForm()));
        background.setFitWidth(1477);
        background.setFitHeight(930);

        // VBox centrale
        VBox contentBox = new VBox(20);
        contentBox.setMaxWidth(900);
        contentBox.setStyle("-fx-background-color: rgba(0,0,0,0.35);");
        contentBox.setPadding(new Insets(30));
        contentBox.setLayoutY(30);
        contentBox.setAlignment(javafx.geometry.Pos.TOP_CENTER);

        // Titolo
        Label titleLabel = new Label("Room Setup");
        titleLabel.setFont(Font.font("Orbitron", 32));
        titleLabel.setTextFill(Color.GOLD);
        titleLabel.setStyle("-fx-font-weight: bold;");

        // IP input
        Label ipLabel = createLabel("IP Address:");
        ipField = new TextField();
        ipField.setMaxWidth(300);
        ipField.setStyle("-fx-font-size: 14px;");

        // Port input
        Label portLabel = createLabel("Port:");
        portField = new TextField();
        portField.setPromptText("2728");
        portField.setMaxWidth(300);
        portField.setStyle("-fx-font-size: 14px;");

        // Connection type
        Label connLabel = createLabel("Connection Type:");
        connectionTypeChoiceBox = new ChoiceBox<>();
        connectionTypeChoiceBox.getItems().addAll("RMI", "SOCKET");
        connectionTypeChoiceBox.setValue("Socket");
        connectionTypeChoiceBox.setMaxWidth(300);
        connectionTypeChoiceBox.setStyle("-fx-font-size: 14px;");

        // Trial mode
        trialModeCheckBox = new CheckBox("🧪 Trial Flight mode");
        trialModeCheckBox.setStyle("-fx-text-fill: white; -fx-font-size: 16px;");

        // Confirm button
        confirmRoomButton = new Button("Confirm");
        confirmRoomButton.setStyle("-fx-background-color: #DAA520; -fx-text-fill: white; -fx-font-size: 16px;");
        confirmRoomButton.setMaxWidth(200);
        confirmRoomButton.setOnAction(this::onConfirmRoom);

        // Aggiunta elementi al VBox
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

    private Label createLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial Black", 18));
        label.setTextFill(Color.WHITE);
        return label;
    }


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

        // Mostra popup: vuoi creare una nuova room?
        PopUpManager.showYesNo(
                "Do you want to create a new room?",
                isCreating -> {
                    if (isCreating) {
                        // YES → chiedi nome stanza
                        PopUpManager.showTextInputPopup("Room Name", "Insert the name of the room:", "room", roomName -> {
                            connectAndSendMessages(roomName, nickname, ip, port, connectionType, true);
                        });
                    } else {
                        // NO → unisciti ad una room esistente
                        PopUpManager.showTextInputPopup("Room Name", "Insert the name of the room:", "room", roomName -> {
                            connectAndSendMessages(roomName, nickname, ip, port, connectionType, false);
                        });

                    }
                }
        );
    }

    private void connectAndSendMessages(String roomName, String nickname, String ip, int port, int connectionType, boolean isFirstPlayer) {
        try {
            ConnectionFactory connectionFactory = new ConnectionFactory();
            ClientConnection connection = connectionFactory.createConnection(
                    connectionType, nickname, ip, port, gui, roomName
            );

            //connection.setNickname(nickname); // <-- FUNZIONA per ogni tipo di connessione ora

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

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Errore");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
