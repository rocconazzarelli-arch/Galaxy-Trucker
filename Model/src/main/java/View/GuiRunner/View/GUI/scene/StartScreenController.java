package View.GuiRunner.View.GUI.scene;

import View.GuiRunner.View.GUI.SceneController;
import View.GuiRunner.View.GUI.scene.GenericSceneController;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.application.Platform;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import observer.ViewObservable;

public class StartScreenController extends ViewObservable implements GenericSceneController {

    @FXML
    private VBox size;
    @FXML
    private AnchorPane rootPane;
    @FXML
    private Button playButton;
    @FXML
    private Button exitButton;

    @FXML
    private ImageView playImageButton;

    @FXML
    private ImageView exitImageButton;

    @FXML
    public void initialize() {
        playButton.addEventHandler(MouseEvent.MOUSE_CLICKED,  this :: onPlayButtonClick);
        exitButton.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> System.exit(0));
    }

    // Action for the Play button
    @FXML
    private void onPlayButtonClick(Event event) {
        SceneController.changeRootPane(observers, event, "ServerInformation.fxml");
    }

    // Action for the Exit button
    @FXML
    void onExitButtonClick(ActionEvent event) {
        // Define the logic when the Exit button is clicked
        System.out.println("Exit button clicked");
        // Exit the application
        Platform.exit();  // Closes the application
        System.exit(0);  // Ensures the program terminates
    }
}

