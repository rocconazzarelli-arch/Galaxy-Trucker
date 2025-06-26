package View.GuiRunner.GUI;

import View.GuiRunner.GUI.scene.*;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class JavaFXGUI extends Application {

    private Gui gui;

    @Override
    public void start(Stage stage) throws Exception {

        // Load the Start scene

        //creo gui prima di ogni scena
        this.gui = new Gui(null);
        SceneController.setGui(gui);
        SceneController.setMainStage(stage);

        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("/fxml/startScreen.fxml"));
        Parent root = loader.load();

        // Get the controller of the Start scene
        StartScreenController controller = loader.getController();
        controller.setGui(gui);


        // Create the scene and set it on the stage
        Scene scene = new Scene(root, 900, 700);
        stage.setScene(scene);
        stage.setFullScreen(true);  // Set full screen if required
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
