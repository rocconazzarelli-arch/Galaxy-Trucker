package View.GuiRunner.GUI.scene;

import Message.AskMaxPlayersMessage;
import Message.FirstPlayerMessage;
import Message.JoinGameMessage;
import Network.ClientConnection;
import Network.ConnectionFactory;
import View.GuiRunner.GUI.PopUpManager;
import View.GuiRunner.GUI.SceneController;
import View.GuiRunner.GUI.scene.AppState;
import View.GuiRunner.GUI.Gui;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import observer.ViewObservable;

import java.io.Serializable;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

public class RoomConfigurationSceneController extends ViewObservable implements Initializable, GenericSceneController {

    @FXML private TextField ipField;
    @FXML private TextField portField;
    @FXML private ChoiceBox<String> ConnectionTypeChoiceBox;
    @FXML private CheckBox trialModeCheckBox;
    @FXML private Button confirmRoomButton;

    private Gui gui;

    public void setGui(Gui gui) {
        this.gui = gui;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("✅ RoomConfigurationSceneController inizializzato");

        ConnectionTypeChoiceBox.getItems().addAll("RMI", "SOCKET");
        ConnectionTypeChoiceBox.setValue("RMI");
    }

    @FXML
    public void onConfirmRoom(ActionEvent actionEvent) {
        String nickname = AppState.getNickname();
        if (nickname == null || nickname.isEmpty()) {
            showAlert("Nickname non valido. Torna indietro e inseriscilo.");
            return;
        }

        String ip = ipField.getText().trim();
        String portText = portField.getText().trim();
        String protocol = ConnectionTypeChoiceBox.getValue();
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
                        this.gui.askPlayersNumber();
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
            ClientConnection connection = ConnectionFactory.createConnection(
                    connectionType, nickname, ip, port, gui, roomName
            );
            gui.setConnection(connection);

            gui.sendMessageGUI(new JoinGameMessage(nickname, roomName));

            System.out.println("✅ Connessione a " + ip + ":" + port + " con room: " + roomName);

            // Vai subito alla scena della lobby
            SceneController.changeRootPane(observers, confirmRoomButton.getScene(), "LobbyOverview.fxml");

        } catch (Exception e) {
            showAlert("Errore durante la connessione: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Errore");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
