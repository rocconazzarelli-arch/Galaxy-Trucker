package View.GuiRunner.GUI.scene;

import View.GuiRunner.GUI.Gui;
import View.GuiRunner.GUI.SceneController;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import observer.ViewObservable;
import View.GuiRunner.GUI.scene.AppState;
import javafx.scene.control.TextFormatter;


public class InsertNicknameSceneController extends ViewObservable implements GenericSceneController {

    @FXML
    private TextField nicknameField;

    @FXML
    private Button submitButton;

    @FXML
    private Button nextSceneButton;

    @FXML
    private Label errorLabel;

    private String nickname;

    @FXML
    private Label charCountLabel;

    private static final int MAX_CHARS = 15;
    private Gui gui;

    public void setGui(Gui gui) {
        this.gui = gui;
    }

    public void initialize() {
        // Limita la lunghezza del nickname
        nicknameField.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().length() <= MAX_CHARS ? change : null
        ));

        // Listener per aggiornare il contatore
        nicknameField.textProperty().addListener((obs, oldText, newText) -> {
            int remaining = MAX_CHARS - newText.length();
            charCountLabel.setText("Characters left: " + remaining);
        });

        // Eventuale codice già presente
        submitButton.addEventHandler(MouseEvent.MOUSE_CLICKED, this::onSubmitButtonClick);
    }

    @FXML
    private void onSubmitButtonClick(Event event) {
        submitButton.setDisable(true);
        String input = nicknameField.getText();

        if (input == null || input.trim().isEmpty()) {
            errorLabel.setText("Nickname cannot be empty!");
            submitButton.setDisable(false);
            return;
        }

        nickname = input.trim();
        errorLabel.setText("✅ Nickname confirmed: " + nickname);
        errorLabel.setTextFill(javafx.scene.paint.Color.GREEN);
        nextSceneButton.setDisable(false);

        // Memorizza il nickname globalmente
        AppState.setNickname(nickname);

        // Notifica anche gli observer, se serve
        new Thread(() -> notifyObserver(obs -> obs.onUpdateNickname(nickname))).start();
    }


    @FXML
    private void onNextSceneClick(Event event) {
        SceneController.changeRootPane(observers, event, "RoomConfigurationScene.fxml");
    }

}

