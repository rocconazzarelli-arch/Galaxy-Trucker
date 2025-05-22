package View.GuiRunner.View.GUI.scene;

import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import observer.ViewObservable;

public class InsertNicknameSceneController extends ViewObservable implements GenericSceneController {

    @FXML
    private TextField nicknameField;  // TextField for user to input their nickname.

    @FXML
    private Button submitButton;      // Button that will submit the nickname.

    @FXML
    private Label errorLabel;         // Label to display error messages (e.g., empty nickname).

    /**
     * Initializes the scene and sets up button click handler.
     */
    public void initialize() {
        // When the button is clicked, this will invoke onSubmitButtonClick.
        submitButton.addEventHandler(MouseEvent.MOUSE_CLICKED, this::onSubmitButtonClick);
    }

    /**
     * This method is invoked when the submit button is clicked.
     * It disables the button, validates the nickname, and sends it to the observer.
     *
     * @param event is the click event triggered by the button.
     */
    @FXML
    private void onSubmitButtonClick(Event event) {
        // Disable the button to prevent multiple clicks while processing.
        submitButton.setDisable(true);

        String nickname = nicknameField.getText();  // Get the nickname entered by the user.

        // Validate if the nickname is not empty.
        if (nickname == null || nickname.trim().isEmpty()) {
            errorLabel.setText("Nickname cannot be empty!");  // Show an error message.
            submitButton.setDisable(false);  // Re-enable the button.
        } else {
            // If the nickname is valid, notify observers (for example, to update the server or proceed).
            errorLabel.setText("");  // Clear the error message.
            new Thread(() -> notifyObserver(obs -> obs.onUpdateNickname(nickname))).start();
        }
    }
}

