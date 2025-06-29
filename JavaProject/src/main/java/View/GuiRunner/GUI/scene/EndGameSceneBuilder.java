package View.GuiRunner.GUI.scene;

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
import java.util.Map;

/**
 * Builds and displays the end game scene with final player scores.
 * Also provides methods to show confirmation and error messages on screen.
 */
public class EndGameSceneBuilder {
    private static Pane root;

    /**
     * Sets the root pane used for displaying popups.
     *
     * @param r the root pane
     */
    public static void setRoot(Pane r) {
        root = r;
    }

    /**
     * Creates and displays the final score screen at the end of the game.
     * Players are shown in descending order by score.
     *
     * @param stage the stage to attach the scene to
     * @param finalScores a map of player nicknames to their final score
     * @return the generated Scene
     */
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

        VBox contentBox = new VBox(30);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setStyle("-fx-background-color: rgba(255,255,255,0.75); -fx-padding: 40; -fx-background-radius: 15;");
        contentBox.setMaxWidth(600);

        Label title = new Label("🏁 The game is over!");
        title.setFont(Font.font("Orbitron", 40));
        title.setTextFill(Color.BLACK);

        VBox scoreBox = new VBox(20);
        scoreBox.setAlignment(Pos.CENTER);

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

    /**
     * Shows a green toast notification in the current end game scene.
     *
     * @param message the message to display
     */
    public void showConfirmation(String message){
        Platform.runLater(() -> PopUpManager.showToast(root, message, false));
    }
}


