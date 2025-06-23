package View.GuiRunner.GUI.scene;

import Network.ClientConnection;
import Network.ConnectionFactory;
import View.GuiRunner.GUI.Gui;
import View.View;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import observer.ViewObservable;
import View.GuiRunner.GUI.SceneController;

import java.net.URL;
import java.util.ResourceBundle;

public class ServerInformationSceneController extends ViewObservable implements GenericSceneController, Initializable {

    @FXML
    private ChoiceBox<String> ConnectionTypeChoiceBox;

    @FXML
    private TextField ipField;

    @FXML
    private TextField portField;

    @FXML
    private Button ConfirmConnectionButton;

    private ClientConnection connection;

    private String nickname; //dovrei riceverlo dalla scena precedente
    private Gui myGui;




    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("✅ ServerInformationSceneController loaded correttamente");
        ConnectionTypeChoiceBox.getItems().addAll("RMI", "SOCKET");
        ConnectionTypeChoiceBox.setValue("RMI");

    }



        @FXML
        public void onConfirmConnection(ActionEvent actionEvent) {

                String ip = ipField.getText().trim();
                String portText = portField.getText().trim();
                String protocol = ConnectionTypeChoiceBox.getValue();

                if (ip.isEmpty()) {
                    showAlert("IP address is empty");
                    return;
                }

                int port;
                try{
                    port = Integer.parseInt(portText);

                } catch (NumberFormatException e){
                    showAlert("Port must be a valid number");
                    return;
                }

            int connectionType = protocol.equalsIgnoreCase("SOCKET") ? 0 : 1;
                try{
                    connection = ConnectionFactory.createConnection(connectionType, "Temporaneo", ip, port, myGui );
                    System.out.println("✅ Connessione stabilita: " + protocol + " → " + ip + ":" + port);

                    // Passa la connessione al SceneController o alla prossima scena

                } catch (Exception e) {
                    showAlert("Connection failed: " + e.getMessage());
                    e.printStackTrace();
                }
        }

    @FXML
    private void onConfirmIpButton(ActionEvent event) {
        System.out.println("🔘 Bottone IP confermato (placeholder)");
        // Se non ti serve questo bottone, puoi lasciarlo vuoto o rimuoverlo dall'FXML
    }

    @FXML
    private void onBackToNicknameClick(ActionEvent event) {
        System.out.println("next scene yet to be defined");
    }



    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Connection Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}





