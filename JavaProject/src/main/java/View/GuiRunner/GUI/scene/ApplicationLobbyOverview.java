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

        // Collegamento della GUI (dummy)
        LobbyOverviewSceneController controller = loader.getController();
        Gui dummyGui = new Gui(null);  // Puoi settare una connessione fittizia o vera se ce l'hai
        controller.setGui(dummyGui);

        // Simulazione chiamata a updateLobbyPlayers()
        List<String> fakePlayers = List.of("Alice", "Bob", "Charlie");
        controller.updateSingleLobbyPlayers(fakePlayers);  // <-- chiamata diretta


        primaryStage.setTitle("Galaxy Trucker - Lobby Overview");
        primaryStage.setScene(new Scene(root, 800, 600));
        primaryStage.show();


    }

    public static void main(String[] args) {
        launch(args);
    }
}

