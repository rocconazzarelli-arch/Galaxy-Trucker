package View.GuiRunner.GUI;

import View.GuiRunner.GUI.scene.*;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import static View.GuiRunner.GUI.SceneController.setMainStage;

/**
 * Main JavaFX application class that initializes the GUI and displays the start screen.
 */
public class JavaFXGUI extends Application {

    private Gui gui;

    /**
     * Entry point of the JavaFX application.
     * Sets up the main stage, initializes the GUI, and loads the start screen scene.
     *
     * @param stage the primary stage for this application
     */
    @Override
    public void start(Stage stage) {
        this.gui = new Gui(null);

        setMainStage(stage);

        StartScreenController controller = new StartScreenController();
        controller.setGui(gui);

        Scene scene = controller.createScene();

        stage.setScene(scene);
        stage.setFullScreen(true);
        stage.show();
    }

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
