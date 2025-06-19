package View.GuiRunner.GUI.scene.gridbaseddraggable;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Application extends javafx.application.Application {
        @Override
        public void start(Stage primaryStage) {
            Scene scene = GameSceneBuilder.createMultiplayerScene(primaryStage);
            primaryStage.setTitle("Galaxy Trucker Multiplayer GUI");
            primaryStage.setScene(scene);
            primaryStage.show();
        }

        public static void main(String[] args) {
            launch(args);
        }

}