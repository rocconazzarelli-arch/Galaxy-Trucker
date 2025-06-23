package View.GuiRunner.GUI.scene;
//
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.VBox;

public class RoomConfigurationSceneController {

    @FXML private TextField roomNameField;
    @FXML private RadioButton createRoomRadio;
    @FXML private RadioButton joinRoomRadio;
    @FXML private VBox playerConfigBox;
    @FXML private ComboBox<Integer> playerCountComboBox;
    @FXML private CheckBox trialModeCheckBox;
    @FXML private Button confirmRoomButton;

    private ToggleGroup roomOptionToggleGroup;

    @FXML
    public void initialize() {
        // Inizializza ToggleGroup per evitare errore in FXML
        roomOptionToggleGroup = new ToggleGroup();
        createRoomRadio.setToggleGroup(roomOptionToggleGroup);
        joinRoomRadio.setToggleGroup(roomOptionToggleGroup);

        // Riempi la ComboBox dei player
        playerCountComboBox.getItems().addAll(2, 3, 4);
        playerCountComboBox.getSelectionModel().selectFirst();

        // Listener per mostrare o nascondere configurazione
        roomOptionToggleGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            boolean creatingRoom = roomOptionToggleGroup.getSelectedToggle() == createRoomRadio;
            playerConfigBox.setVisible(creatingRoom);
            playerConfigBox.setManaged(creatingRoom);
        });
    }

    @FXML
    private void onConfirmRoom() {
        String roomName = roomNameField.getText().trim();
        boolean isCreatingRoom = createRoomRadio.isSelected();
        boolean isTrialMode = trialModeCheckBox.isSelected();

        if (roomName.isEmpty()) {
            showAlert("Room name cannot be empty.");
            return;
        }

        int playerCount = isCreatingRoom ? playerCountComboBox.getValue() : -1;

        System.out.println("Room: " + roomName);
        System.out.println("Create Room: " + isCreatingRoom);
        System.out.println("Players: " + playerCount);
        System.out.println("Trial Mode: " + isTrialMode);

        // Inserisci logica di transizione o comunicazione col controller
    }

    private void showAlert(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Invalid Input");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
