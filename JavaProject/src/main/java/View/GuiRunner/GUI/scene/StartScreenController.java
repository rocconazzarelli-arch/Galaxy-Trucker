package View.GuiRunner.GUI.scene;

import View.GuiRunner.GUI.Gui;
import View.GuiRunner.GUI.SceneController;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import observer.ViewObservable;

/**
 * Controller for the game's start screen.
 * Handles the creation of the initial scene and user interaction with the Play and Exit buttons.
 */
public class StartScreenController extends ViewObservable implements GenericSceneController {

    private Gui gui;

    /**
     * Sets the GUI reference used by this controller.
     *
     * @param gui the Gui instance
     */
    public void setGui(Gui gui) {
        this.gui = gui;
    }

    /**
     * Creates and returns the start screen scene with background and buttons.
     *
     * @return the JavaFX Scene for the start screen
     */
    public Scene createScene() {

        ImageView backgroundImage = new ImageView(new Image(StartScreenController.class.getResource("/Images/start_screen.PNG").toExternalForm()));
        backgroundImage.setFitWidth(1477);
        backgroundImage.setFitHeight(930);

        AnchorPane anchorPane = new AnchorPane();
        anchorPane.setPrefSize(1280, 888);

        Button playButton = new Button("Play");
        playButton.setLayoutX(40);
        playButton.setLayoutY(640);
        playButton.setPrefSize(120, 45);
        playButton.setStyle("-fx-background-color: D30085; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 10;");
        playButton.setTooltip(new Tooltip("Start the game"));
        playButton.setOnAction(this::onPlayButtonClick);

        Button exitButton = new Button("Exit");
        exitButton.setLayoutX(180);
        exitButton.setLayoutY(640);
        exitButton.setPrefSize(120, 45);
        exitButton.setStyle("-fx-background-color: B2A48F; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 10;");
        exitButton.setTooltip(new Tooltip("Exit the game"));
        exitButton.setOnAction(this::onExitButtonClick);

        anchorPane.getChildren().addAll(playButton, exitButton);

        StackPane root = new StackPane();
        root.getChildren().addAll(backgroundImage, anchorPane);

        return new Scene(root, 1477, 930);
    }

    /**
     * Handles the Play button click: transitions to the nickname input scene.
     *
     * @param event the action event
     */
    private void onPlayButtonClick(ActionEvent event) {
        System.out.println("▶ Play clicked → changing scene...");
        InsertNicknameSceneController controller = new InsertNicknameSceneController();

        controller.setGui(gui);

        controller.addAllObservers(observers);

        Scene nextScene = controller.createScene();

        SceneController.getMainStage().setScene(nextScene);
    }

    /**
     * Handles the Exit button click: closes the application.
     *
     * @param event the action event
     */
    private void onExitButtonClick(ActionEvent event) {
        System.out.println("⛔ Exit clicked → closing the app.");
        Platform.exit();
        System.exit(0);
    }
}

