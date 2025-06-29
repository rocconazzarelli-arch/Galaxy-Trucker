package View.GuiRunner.GUI.scene;

import Model.Player;
import View.GuiRunner.GUI.PopUpManager;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.List;
import java.util.Map;

public class EndGameSceneBuilder {
    private static Pane root;

    public static void setRoot(Pane r) {
        root = r;
    }

    public static Scene createEndGameScene(Stage stage, Map<String, Double> finalScores) {
        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);

        StackPane root1 = new StackPane(root);
        setRoot(root1);

        // Background image
        BackgroundImage bgImage = new BackgroundImage(
                new Image(EndGameSceneBuilder.class.getResource("/Images/background_blue.png").toExternalForm(), 1300, 700, false, true),
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                BackgroundSize.DEFAULT
        );
        root.setBackground(new Background(bgImage));

        // Container bianco trasparente per contenuto
        VBox contentBox = new VBox(30);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setStyle("-fx-background-color: rgba(255,255,255,0.75); -fx-padding: 40; -fx-background-radius: 15;");
        contentBox.setMaxWidth(600); // limita la larghezza massima

        // Titolo
        Label title = new Label("🏁 The game is over!");
        title.setFont(Font.font("Orbitron", 40));
        title.setTextFill(Color.BLACK);

        VBox scoreBox = new VBox(20);
        scoreBox.setAlignment(Pos.CENTER);

        // Ordina le entry per punteggio decrescente
        finalScores.entrySet().stream()
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .forEach(entry -> {
                    Label scoreLabel = new Label(entry.getKey() + ": " + entry.getValue() + " points");
                    scoreLabel.setFont(Font.font("Orbitron", 24));
                    scoreLabel.setTextFill(Color.DARKBLUE);
                    scoreBox.getChildren().add(scoreLabel);
                });

        contentBox.getChildren().addAll(title, scoreBox);
        root.getChildren().add(contentBox);

        Scene scene = new Scene(root1, 1300, 700);
        stage.setScene(scene);
        stage.show();

        return scene;
    }
    //Generic confirmation/error message
    public void showConfirmation(String message){
        Platform.runLater(() -> PopUpManager.showToast(root, message, false));
    }

    public void showError(String message){
        Platform.runLater(() -> PopUpManager.showToast(root, message, true));
    }
}


