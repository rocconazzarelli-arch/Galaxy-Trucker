package View.GuiRunner.GUI.scene;

import Network.ClientConnection;
import Network.ConnectionFactory;
import View.GuiRunner.GUI.Gui;
import View.GuiRunner.GUI.SceneController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.VBox;
import javafx.scene.input.MouseEvent;
import observer.ViewObservable;

import java.net.URL;
import java.util.ResourceBundle;
//
public class RoomConfigurationSceneController extends ViewObservable implements Initializable {
//
    // Campi connessione server
    @FXML private TextField roomNameField;
    @FXML private TextField ipField;
    @FXML private TextField portField;
    @FXML private ChoiceBox<String> ConnectionTypeChoiceBox;

    // Configurazione stanza
    @FXML private RadioButton createRoomRadio;
    @FXML private RadioButton joinRoomRadio;
    @FXML private VBox playerConfigBox;
    @FXML private ComboBox<Integer> playerCountComboBox;
    @FXML private CheckBox trialModeCheckBox;
    @FXML private Button confirmRoomButton;

    private ToggleGroup roomOptionToggleGroup;
    private ClientConnection connection;
    private Gui myGui;
    private String nickname;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("✅ RoomConfigurationSceneController inizializzato");

        // Tipo connessione
        ConnectionTypeChoiceBox.getItems().addAll("RMI", "SOCKET");
        ConnectionTypeChoiceBox.setValue("RMI");

        // Radio create/join
        roomOptionToggleGroup = new ToggleGroup();
        createRoomRadio.setToggleGroup(roomOptionToggleGroup);
        joinRoomRadio.setToggleGroup(roomOptionToggleGroup);

        // ComboBox numero giocatori
        playerCountComboBox.getItems().addAll(2, 3, 4);
        playerCountComboBox.getSelectionModel().selectFirst();

        // Listener per mostrare/nascondere config giocatori
        roomOptionToggleGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            boolean creatingRoom = roomOptionToggleGroup.getSelectedToggle() == createRoomRadio;
            playerConfigBox.setVisible(creatingRoom);
            playerConfigBox.setManaged(creatingRoom);
        });

        // Pulsante conferma
        confirmRoomButton.addEventHandler(MouseEvent.MOUSE_CLICKED, this::onConfirmRoomClick);
    }

    private void onConfirmRoomClick(MouseEvent event) {
        String roomName = roomNameField.getText().trim();
        String ip = ipField.getText().trim();
        String portText = portField.getText().trim();
        String protocol = ConnectionTypeChoiceBox.getValue();
        boolean isCreatingRoom = createRoomRadio.isSelected();
        boolean isTrialMode = trialModeCheckBox.isSelected();

        if (roomName.isEmpty() || ip.isEmpty()) {
            showAlert("Room name and IP address are required.");
            return;
        }

        int port;
        try {
            port = Integer.parseInt(portText);
        } catch (NumberFormatException e) {
            showAlert("Port must be a valid number.");
            return;
        }

        int playerCount = isCreatingRoom ? playerCountComboBox.getValue() : -1;
        int connectionType = protocol.equalsIgnoreCase("SOCKET") ? 0 : 1;

        try {
            connection = ConnectionFactory.createConnection(connectionType, roomName, ip, port, myGui, "");
            System.out.println("✅ Connessione creata: " + protocol + " → " + ip + ":" + port + " (Room: " + roomName + ")");
        } catch (Exception e) {
            showAlert("Connection failed: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        // Output debug configurazione
        System.out.println("Room: " + roomName);
        System.out.println("Create Room: " + isCreatingRoom);
        System.out.println("Players: " + playerCount);
        System.out.println("Trial Mode: " + isTrialMode);

        // Qui puoi notificare i ViewObserver o passare alla prossima scena
        // Esempio:
        // notifyObserver(obs -> obs.onRoomConfigured(roomName, playerCount, isTrialMode));
    }

    private void showAlert(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void setGui(Gui gui) {
        this.myGui = gui;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    @FXML
    public void onConfirmRoom(ActionEvent actionEvent) {
        String roomName = roomNameField.getText().trim();
        String ip = ipField.getText().trim();
        String portText = portField.getText().trim();
        String protocol = ConnectionTypeChoiceBox.getValue();
        boolean isCreatingRoom = createRoomRadio.isSelected();
        boolean isTrialMode = trialModeCheckBox.isSelected();

        if (roomName.isEmpty() || ip.isEmpty()) {
            showAlert("Room name and IP address are required.");
            return;
        }

        int port;
        try {
            port = Integer.parseInt(portText);
        } catch (NumberFormatException e) {
            showAlert("Port must be a valid number.");
            return;
        }

        int playerCount = isCreatingRoom ? playerCountComboBox.getValue() : -1;
        int connectionType = protocol.equalsIgnoreCase("SOCKET") ? 0 : 1;

        try {
            connection = ConnectionFactory.createConnection(connectionType, roomName, ip, port, myGui, "");
            System.out.println("✅ Connessione creata: " + protocol + " → " + ip + ":" + port + " (Room: " + roomName + ")");
        } catch (Exception e) {
            showAlert("Connection failed: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        System.out.println("Room: " + roomName);
        System.out.println("Create Room: " + isCreatingRoom);
        System.out.println("Players: " + playerCount);
        System.out.println("Trial Mode: " + isTrialMode);

        // notifyObserver(obs -> obs.onRoomConfigured(...)); // eventuale uso
    }

}
