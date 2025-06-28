package View.GuiRunner.GUI.scene;

import View.GuiRunner.GUI.Gui;
import View.GuiRunner.GUI.SceneController;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.util.StringConverter;
import javafx.util.converter.DefaultStringConverter;
import observer.ViewObservable;

public class InsertNicknameSceneController extends ViewObservable implements GenericSceneController {

    private TextField nicknameField;
    private Label charCountLabel;
    private Label errorLabel;
    private Button submitButton;
    private Button nextSceneButton;
    private static final int MAX_CHARS = 15;
    private String nickname;
    private Gui gui;

    public void setGui(Gui gui) {
        this.gui = gui;
    }

    public Scene createScene() {
        SceneController.setActiveController(this);
        // Background
        ImageView background = new ImageView(new Image(StartScreenController.class.getResource("/Images/start_screen.PNG").toExternalForm()));
        background.setFitWidth(1477);
        background.setFitHeight(930);

        // Campo nickname
        nicknameField = new TextField();
        nicknameField.setPrefSize(250, 45);
        nicknameField.setPromptText("Enter your nickname");
        nicknameField.setFont(new Font(16));

        // Limita il numero di caratteri
        nicknameField.setTextFormatter(new TextFormatter<>(new DefaultStringConverter(), "",
                change -> change.getControlNewText().length() <= MAX_CHARS ? change : null));

        // Contatore caratteri
        charCountLabel = new Label("Characters left: 15");
        charCountLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: white;");

        // Listener aggiornamento contatore
        nicknameField.textProperty().addListener((obs, oldText, newText) -> {
            int remaining = MAX_CHARS - newText.length();
            charCountLabel.setText("Characters left: " + remaining);
        });

        // Label errori
        errorLabel = new Label();
        errorLabel.setWrapText(true);
        errorLabel.setTextFill(Color.RED);

        // Bottone conferma
        submitButton = new Button("Confirm");
        submitButton.setPrefSize(150, 40);
        submitButton.addEventHandler(MouseEvent.MOUSE_CLICKED, this::onSubmitButtonClick);

        // Bottone next
        nextSceneButton = new Button("Next");
        nextSceneButton.setPrefSize(150, 40);
        nextSceneButton.setDisable(true);
        nextSceneButton.setOnAction(this::onNextSceneClick);

        // Contenitore centrale
        VBox vbox = new VBox(15);
        vbox.setMaxWidth(300);
        vbox.setStyle("-fx-alignment: center;");
        Label title = new Label("Insert Nickname");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        vbox.getChildren().addAll(title, nicknameField, charCountLabel, errorLabel, submitButton, nextSceneButton);

        // StackPane finale
        StackPane root = new StackPane(background, vbox);
        return new Scene(root, 1477, 930);
    }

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

        // Memorizza il nickname globalmente
        AppState.setNickname(nickname);

        // Notifica anche gli observer, se serve
        new Thread(() -> notifyObserver(obs -> obs.onUpdateNickname(nickname))).start();
    }

    @FXML
    private void onNextSceneClick(Event event) {
        // Creo controller scena nickname
        RoomConfigurationSceneController controller = new RoomConfigurationSceneController();
        controller.setGui(gui); // passa la Gui se serve

        // Passo gli observer
        controller.addAllObservers(observers);

        // Creo la nuova scena
        Scene nextScene = controller.createScene();

        // Cambio scena usando lo Stage principale
        SceneController.getMainStage().setScene(nextScene);
    }
}
