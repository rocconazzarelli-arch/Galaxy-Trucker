package View.GuiRunner.GUI.scene;

import View.GuiRunner.GUI.Gui;
import View.GuiRunner.GUI.scene.LobbyOverviewSceneController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.List;

public class ApplicationLobbyOverview extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/LobbyOverview.fxml"));
        Parent root = loader.load();

        // Connects the GUI (dummy)
        LobbyOverviewSceneController controller = loader.getController();
        Gui dummyGui = new Gui(null);  // You can set a fake connection, or a real one if you have it
        controller.setGui(dummyGui);

        // Simulates a call to updateLobbyPlayers()
        List<String> fakePlayers = List.of("Alice", "Bob", "Charlie");
        controller.updateSingleLobbyPlayers(fakePlayers);  // <-- direct call


        primaryStage.setTitle("Galaxy Trucker - Lobby Overview");
        primaryStage.setScene(new Scene(root, 800, 600));
        primaryStage.show();


    }

    public static void main(String[] args) {
        launch(args);
    }
}

