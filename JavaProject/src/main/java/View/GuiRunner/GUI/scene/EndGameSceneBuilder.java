package View.GuiRunner.GUI.scene;

import Model.Player;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.List;

public class EndGameSceneBuilder {

    public static Scene createEndGameScene(Stage stage, List<Player> players) {
        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);

        // Background image
        BackgroundImage bgImage = new BackgroundImage(
                new Image(EndGameSceneBuilder.class.getResource("/Images/Polytechnic/background.jpg").toExternalForm(), 1300, 700, false, true),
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

        // Ordina i giocatori per punteggio
        players.sort((p1, p2) -> Double.compare(p2.getScore(), p1.getScore()));

        for (Player player : players) {
            Label scoreLabel = new Label(player.getNickname() + " - " + player.getScore() + " points");
            scoreLabel.setFont(Font.font("Orbitron", 24));
            scoreLabel.setTextFill(Color.DARKBLUE);
            scoreBox.getChildren().add(scoreLabel);
        }

        contentBox.getChildren().addAll(title, scoreBox);
        root.getChildren().add(contentBox);

        Scene scene = new Scene(root, 1300, 700);
        stage.setScene(scene);
        stage.show();

        return scene;
    }
}


