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
    public void start(Stage primaryStage) {
        // Crea controller
        LobbyOverviewSceneController controller = new LobbyOverviewSceneController();

        // Dummy GUI (puoi sostituire con quella vera se vuoi test reale)
        Gui dummyGui = new Gui(null);
        controller.setGui(dummyGui);

        // ⚠️ Crea prima la scena
        Scene scene = controller.createScene();
        primaryStage.setScene(scene);
        primaryStage.setTitle("Galaxy Trucker - Lobby Overview");
        primaryStage.setFullScreen(true); // opzionale
        primaryStage.show();

        // ✅ Solo dopo aver mostrato la scena, puoi aggiornare la lobby
        List<String> fakePlayers = List.of("Alice", "Bob", "Charlie");
        controller.updateSingleLobbyPlayers(fakePlayers);
    }

    public static void main(String[] args) {
        launch(args);
    }
}

