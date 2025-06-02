package View.GuiRunner.GUI.scene;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import observer.ViewObservable;

import java.net.URL;
import java.util.ResourceBundle;

public class ServerInformationSceneController extends ViewObservable implements GenericSceneController, Initializable {
    @FXML
    private Label ConnectionTypeLabel;
    @FXML
    private ChoiceBox<String> ConnectionTypeChoiceBox;
    @FXML
    private TextField ipField;

    @FXML
    private TextField portField;

    private String selectedIp;
    private int selectedPort;




    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("✅ ServerInformationSceneController loaded correttamente");
        ConnectionTypeChoiceBox.getItems().addAll("RMI", "SOCKET");

        ConnectionTypeChoiceBox.setValue("RMI");

        // Listener per cambiamento selezione
        ConnectionTypeChoiceBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            System.out.println("Selected: " + newVal);

        });

    }


    public void onConfirmIpButton(ActionEvent actionEvent) {
        String ip = ipField.getText();

        if (ip == null || ip.isBlank()) {
            System.out.println("Errore: IP vuoto");
            return;
        }

        selectedIp = ip;
        System.out.println("IP confermato: " + selectedIp);
    }


        @FXML
        public void onConfirmConnection(ActionEvent actionEvent) {
            try {
                selectedPort = Integer.parseInt(portField.getText());
                System.out.println("Porta confermata: " + selectedPort);

                // Esempio di uso combinato con protocollo:
                String protocol = ConnectionTypeChoiceBox.getValue();
                System.out.println("Connessione pronta: " + protocol + " - " + selectedIp + ":" + selectedPort);

                // Qui potresti già chiamare ConnectionFactory o abilitare il passo successivo

            } catch (NumberFormatException e) {
                System.out.println("Errore: Porta non valida");
            }
        }

    }



