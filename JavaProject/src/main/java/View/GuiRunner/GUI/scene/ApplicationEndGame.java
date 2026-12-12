package View.GuiRunner.GUI.scene;

import Model.Player;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ApplicationEndGame extends Application {

    @Override
    public void start(Stage primaryStage) {
        List<Player> players = initializePlayersWithScores();

        // Prints the scores for debugging
        for (Player p : players) {
            System.out.println(p.getNickname() + " score: " + p.getScore());
        }

        // Builds the finalScores map from the players
        Map<String, Double> finalScores = new HashMap<>();
        for (Player p : players) {
            finalScores.put(p.getNickname(), p.getScore());
        }

        // Creates and shows the final scene
        Scene scene = EndGameSceneBuilder.createEndGameScene(primaryStage, finalScores);
        primaryStage.setTitle("Galaxy Trucker - End Game");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private List<Player> initializePlayersWithScores() {
        List<Player> players = new ArrayList<>();

        Player Anita = new Player("Anita", 5.0, "RED", null, null);
        Anita.addScore(5);
        players.add(Anita);

        Player David = new Player("David", 3.0, "RED", null, null);
        David.addScore(3);
        players.add(David);

        Player Rocco = new Player("Rocco", 4.0, "RED", null, null);
        Rocco.addScore(4);
        players.add(Rocco);

        Player Nick = new Player("Nick", 2.0, "RED", null, null);
        Nick.addScore(2);
        players.add(Nick);

        return players;
    }

    public static void main(String[] args) {
        launch(args);
    }
}

