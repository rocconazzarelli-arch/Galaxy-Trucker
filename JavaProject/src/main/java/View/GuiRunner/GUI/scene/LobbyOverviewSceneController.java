package View.GuiRunner.GUI.scene;

import View.GuiRunner.GUI.Gui;
import View.GuiRunner.GUI.SceneController;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import observer.ViewObservable;

import java.util.List;
public class LobbyOverviewSceneController extends ViewObservable implements GenericSceneController {

    @FXML
    private VBox lobbyListContainer;
    @FXML
    private Button refreshButton;
    private Gui gui;

    public void setGui(Gui gui) {
        this.gui = gui;
    }

    public Scene createScene() {
        SceneController.setActiveController(this);

        // Background
        ImageView background = new ImageView(new Image(
                LobbyOverviewSceneController.class.getResource("/Images/background_blue.png").toExternalForm()));
        background.setFitWidth(1477);
        background.setFitHeight(930);

        // Top: titolo
        Label titleLabel = new Label("Lobby Overview");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-padding: 10; -fx-text-fill: white;");
        BorderPane.setAlignment(titleLabel, javafx.geometry.Pos.CENTER);

        // Centro: ScrollPane con lista giocatori
        lobbyListContainer = new VBox(15);
        lobbyListContainer.setPadding(new Insets(10));
        lobbyListContainer.setBackground(Background.EMPTY);

        ScrollPane scrollPane = new ScrollPane(lobbyListContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
                "-fx-background-color: transparent; " +
                        "-fx-background-insets: 0; " +
                        "-fx-padding: 0; " +
                        "-fx-control-inner-background: transparent;"
        );
        // Bottom: pulsante refresh
        refreshButton = new Button("🔁 Aggiorna");
        HBox bottomBox = new HBox(10, refreshButton);
        bottomBox.setAlignment(javafx.geometry.Pos.CENTER);
        bottomBox.setPadding(new Insets(10));

        // Layout principale
        BorderPane content = new BorderPane();
        content.setTop(titleLabel);
        content.setCenter(scrollPane);
        content.setBottom(bottomBox);
        content.setBackground(Background.EMPTY);

        StackPane root = new StackPane(background, content);

        // CSS opzionale (solo se necessario)
        root.getStylesheets().add(getClass().getResource("/Style/lobby.css").toExternalForm());

        return new Scene(root, 1477, 930);
    }





    public void updateSingleLobbyPlayers(List<String> players) {
        System.out.println("⚠️ updateSingleLobbyPlayers chiamato con: " + players);

        Platform.runLater(() -> {
            lobbyListContainer.getChildren().clear();

            VBox playersBox = new VBox(5);
            playersBox.setPadding(new Insets(10));
            playersBox.setStyle("-fx-border-color: darkgray; -fx-background-color: #e8f4ff;");

            Label title = new Label("Players in lobby:");
            title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

            playersBox.getChildren().add(title);

            String room = (gui != null && gui.getConnection() != null)
                    ? gui.getConnection().getRoomName()
                    : "Unknown";

            Label roomName = new Label("Room: " + room);
            roomName.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");
            playersBox.getChildren().add(roomName);

            for (String player : players) {
                Label playerLabel = new Label("👤 " + player);
                playersBox.getChildren().add(playerLabel);
            }

            lobbyListContainer.getChildren().add(playersBox);
        });
    }


}