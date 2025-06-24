package View.GuiRunner.GUI.scene;

import Network.ClientConnection;
import Network.ConnectionFactory;
import View.GuiRunner.GUI.Gui;
import View.GuiRunner.GUI.SceneController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import observer.ViewObservable;

import java.net.URL;
import java.util.ResourceBundle;

public class ServerInformationSceneController extends ViewObservable implements GenericSceneController, Initializable {

    @FXML private TextField roomField;
    @FXML private TextField ipField;
    @FXML private TextField portField;
    @FXML private ChoiceBox<String> ConnectionTypeChoiceBox;
    @FXML private Button proceedButton;

    private ClientConnection connection;
    private String nickname;
    private Gui myGui;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("✅ ServerInformationSceneController loaded correttamente");
        ConnectionTypeChoiceBox.getItems().addAll("RMI", "SOCKET");
        ConnectionTypeChoiceBox.setValue("RMI");

        proceedButton.addEventHandler(MouseEvent.MOUSE_CLICKED, this::onProceedClick);
    }

    @FXML
    public void onConfirmConnection(ActionEvent actionEvent) {
        connectToServer(null);
    }

    private void onProceedClick(MouseEvent event) {
        connectToServer(event);
    }

    private void connectToServer(MouseEvent event) {
        String room = roomField.getText().trim();
        String ip = ipField.getText().trim();
        String portText = portField.getText().trim();
        String protocol = ConnectionTypeChoiceBox.getValue();

        if (room.isEmpty() || ip.isEmpty()) {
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

        int connectionType = protocol.equalsIgnoreCase("SOCKET") ? 0 : 1;
        try {
            connection = ConnectionFactory.createConnection(connectionType, room, ip, port, myGui, new String(""));
            System.out.println("✅ Connessione stabilita: " + protocol + " → " + ip + ":" + port + " (Room: " + room + ")");


            // Passa alla scena RoomConfiguration
            SceneController.changeRootPane(observers, event, "RoomConfigurationScene.fxml");

        } catch (Exception e) {
            showAlert("Connection failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Connection Error");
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
}
