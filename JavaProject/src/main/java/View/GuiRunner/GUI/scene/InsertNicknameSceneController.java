package View.GuiRunner.GUI.scene;

import View.GuiRunner.GUI.Gui;
import View.GuiRunner.GUI.SceneController;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.converter.DefaultStringConverter;
import observer.ViewObservable;

/**
 * Controller for the nickname insertion scene.
 * Allows the user to enter a nickname, validates input, and proceeds to the next configuration scene.
 */
public class InsertNicknameSceneController extends ViewObservable implements GenericSceneController {

    private TextField nicknameField;
    private Label charCountLabel;
    private Label errorLabel;
    private Button submitButton;
    private Button nextSceneButton;
    private static final int MAX_CHARS = 15;
    private String nickname;
    private Gui gui;

    /**
     * Sets the GUI instance for this controller.
     *
     * @param gui the GUI reference
     */
    public void setGui(Gui gui) {
        this.gui = gui;
    }

    /**
     * Creates and returns the nickname input scene.
     *
     * @return the constructed Scene object
     */
    public Scene createScene() {
        SceneController.setActiveController(this);
        ImageView background = new ImageView(new Image(StartScreenController.class.getResource("/Images/start_screen.PNG").toExternalForm()));
        background.setFitWidth(1477);
        background.setFitHeight(930);

        nicknameField = new TextField();
        nicknameField.setPrefSize(250, 45);
        nicknameField.setPromptText("Enter your nickname");
        nicknameField.setFont(new Font(16));

        nicknameField.setTextFormatter(new TextFormatter<>(new DefaultStringConverter(), "",
                change -> change.getControlNewText().length() <= MAX_CHARS ? change : null));

        charCountLabel = new Label("Characters left: 15");
        charCountLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: white;");

        nicknameField.textProperty().addListener((obs, oldText, newText) -> {
            int remaining = MAX_CHARS - newText.length();
            charCountLabel.setText("Characters left: " + remaining);
        });

        errorLabel = new Label();
        errorLabel.setWrapText(true);
        errorLabel.setTextFill(Color.RED);

        submitButton = new Button("Confirm");
        submitButton.setPrefSize(150, 40);
        submitButton.addEventHandler(MouseEvent.MOUSE_CLICKED, this::onSubmitButtonClick);

        nextSceneButton = new Button("Next");
        nextSceneButton.setPrefSize(150, 40);
        nextSceneButton.setDisable(true);
        nextSceneButton.setOnAction(this::onNextSceneClick);

        VBox vbox = new VBox(15);
        vbox.setMaxWidth(300);
        vbox.setStyle("-fx-alignment: center;");
        Label title = new Label("Insert Nickname");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        vbox.getChildren().addAll(title, nicknameField, charCountLabel, errorLabel, submitButton, nextSceneButton);

        StackPane root = new StackPane(background, vbox);
        return new Scene(root, 1477, 930);
    }

    /**
     * Handles nickname confirmation logic.
     *
     * @param event the submit button click
     */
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
        errorLabel.setTextFill(Color.GREEN);
        nextSceneButton.setDisable(false);

        AppState.setNickname(nickname);

        new Thread(() -> notifyObserver(obs -> obs.onUpdateNickname(nickname))).start();
    }

    @FXML
    /**
     * Switches to the room configuration scene.
     *
     * @param event the "Next" button click
     */
    private void onNextSceneClick(Event event) {
        RoomConfigurationSceneController controller = new RoomConfigurationSceneController();
        controller.setGui(gui);

        controller.addAllObservers(observers);

        Scene nextScene = controller.createScene();

        SceneController.getMainStage().setScene(nextScene);
    }
}
