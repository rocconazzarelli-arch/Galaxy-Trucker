package View.GuiRunner.GUI;

import View.GuiRunner.GUI.scene.StartScreenController;
import View.GuiRunner.GUI.scene.*;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class JavaFXGUI extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Load the Start scene
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("/fxml/startScreen.fxml"));
        Parent root = loader.load();

        // Get the controller of the Start scene
        StartScreenController startScreenController = loader.getController();

        // Create the scene and set it on the stage
        Scene scene = new Scene(root, 700, 500);
        stage.setScene(scene);
        stage.setFullScreen(true);  // Set full screen if required
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
