package View.GuiRunner.GUI.scene;

import Network.RoomManager;
import View.GuiRunner.GUI.Gui;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.net.URL;
import java.util.*;

public class LobbyOverviewSceneController implements Initializable {

    @FXML private VBox lobbyListContainer;
    @FXML private Button refreshButton;
    @FXML private Button backButton;
    private final RoomManager roomManager;

    public LobbyOverviewSceneController(RoomManager roomManager) {
        this.roomManager = roomManager;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        refreshButton.setOnAction(e -> loadLobbies());
        backButton.setOnAction(e -> goBackToPreviousScene());

        loadLobbies(); // iniziale
    }

    private void loadLobbies() {

        // Mock data: in pratica lo ricevi da server
        Map<String, List<String>> lobbyToPlayers = new HashMap<>();
        lobbyToPlayers.put("GalaxyHeroes", Arrays.asList("Alice", "Bob"));
        lobbyToPlayers.put("StarDestroyers", List.of("Charlie"));
        lobbyToPlayers.put("CometCrashers", Arrays.asList("Diana", "Eve", "Frank"));

        lobbyListContainer.getChildren().clear();

        for (Map.Entry<String, List<String>> entry : lobbyToPlayers.entrySet()) {
            VBox lobbyBox = new VBox(5);
            lobbyBox.setPadding(new Insets(5));
            lobbyBox.setStyle("-fx-border-color: gray; -fx-border-width: 1; -fx-background-color: #f0f8ff;");

            Label lobbyName = new Label("Stanza: " + entry.getKey());
            lobbyName.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

            VBox playersBox = new VBox();
            for (String player : entry.getValue()) {
                Label playerLabel = new Label("👤 " + player);
                playersBox.getChildren().add(playerLabel);
            }

            lobbyBox.getChildren().addAll(lobbyName, playersBox);
            lobbyListContainer.getChildren().add(lobbyBox);
        }
    }

    private void goBackToPreviousScene() {
        // Logica per tornare indietro
        System.out.println("Torna alla schermata precedente");
        // gui.setScene(previousScene); // esempio
    }

    public void setGui(Gui gui) {
    }

    public void updateLobbyPlayers(List<String> players) {
        Platform.runLater(() -> {
            lobbyListContainer.getChildren().clear();

            VBox playersBox = new VBox(5);
            playersBox.setPadding(new Insets(10));
            playersBox.setStyle("-fx-border-color: darkgray; -fx-background-color: #e8f4ff;");

            Label title = new Label("Players in lobby:");
            title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

            playersBox.getChildren().add(title);

            for (String player : players) {
                Label playerLabel = new Label("👤 " + player);
                playersBox.getChildren().add(playerLabel);
            }

            lobbyListContainer.getChildren().add(playersBox);
        });
    }

}