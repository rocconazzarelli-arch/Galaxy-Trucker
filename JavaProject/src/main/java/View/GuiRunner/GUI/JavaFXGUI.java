package View.GuiRunner.GUI;

import View.GuiRunner.GUI.scene.*;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import static View.GuiRunner.GUI.SceneController.setMainStage;


public class JavaFXGUI extends Application {

    private Gui gui;

    @Override
    public void start(Stage stage) {
        // 1. Creo la GUI
        this.gui = new Gui(null);

        // 2. Setto lo stage principale nel controller delle scene
        setMainStage(stage);

        // 3. Creo manualmente il controller della start screen
        StartScreenController controller = new StartScreenController();
        controller.setGui(gui);

        // 4. Creo la scena direttamente in Java
        Scene scene = controller.createScene();

        // 5. Imposto la scena sullo stage
        stage.setScene(scene);
        stage.setFullScreen(true);  // se vuoi fullscreen
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
