package View.GuiRunner.GUI.scene.gridbaseddraggable;

import Model.*;
import View.GuiRunner.GUI.Gui;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Entry point for launching the Galaxy Trucker multiplayer GUI application.
 * This class initializes the game data and launches the GUI using JavaFX.
 */
public class Application extends javafx.application.Application {
    /**
     * List of image file names representing the face-down tiles in the game.
     */
    private List<String> faceDownTiles= new ArrayList<>();
    /**
     * List of player nicknames participating in the game.
     */
    private List<String> playerArray= new ArrayList<>();

    /**
     * Initializes and launches the main stage of the multiplayer game GUI.
     * Sets up face-down tiles, players, and builds the initial scene.
     *
     * @param primaryStage the main window for this JavaFX application
     */
    @Override
    public void start(Stage primaryStage) {
        initializeFaceDownTiles();
        initializePlayers();

        String playerColor = "BLUE";
        boolean isLearningFLight = true;
        Scene scene = GameSceneBuilder.createMultiplayerScene(primaryStage, new Gui(null ), faceDownTiles, playerArray, playerColor, isLearningFLight);
        primaryStage.setTitle("Galaxy Trucker Multiplayer GUI");
        primaryStage.setScene(scene);



        primaryStage.show();
    }

    /**
     * Main method to launch the JavaFX application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
            launch(args);
        }

    /**
     * Initializes the list of players participating in the game.
     * Each player is assigned a nickname and color.
     */
    public void initializePlayers() {
        String[] colors = {"RED", "YELLOW", "BLUE", "GREEN"};

        for (String color : colors) {
            String nickname = "Player_" + color;
            Player player = new Player(nickname, 0.0, color, null, null);
            playerArray.add(player.getNickname());
        }
    }

    /**
     * Initializes the list of face-down tiles available at the start of the game.
     * Populates the tile list and shuffles them randomly.
     */
    private void initializeFaceDownTiles() {
        List<String> tiles= new ArrayList<>();
        tiles.add("GT-new_tiles_16_for web53.jpg"); //GT-new_tiles_16_for web53.jpg
        tiles.add("GT-new_tiles_16_for web54.jpg"); //GT-new_tiles_16_for web54.jpg
        tiles.add("GT-new_tiles_16_for web55.jpg"); //GT-new_tiles_16_for web55.jpg
        tiles.add("GT-new_tiles_16_for web56.jpg"); //GT-new_tiles_16_for web56.jpg

        tiles.add( "GT-new_tiles_16_for web.jpg"); //GT-new_tiles_16_for web.jpg
        tiles.add("GT-new_tiles_16_for web2.jpg"); //GT-new_tiles_16_for web2.jpg

        tiles.add("GT-new_tiles_16_for web35.jpg"); //GT-new_tiles_16_for web35.jpg
        tiles.add("GT-new_tiles_16_for web51.jpg"); //GT-new_tiles_16_for web51.jpg

        tiles.add("GT-new_tiles_16_for web143.jpg"); //GT-new_tiles_16_for web143.jpg
        tiles.add("GT-new_tiles_16_for web144.jpg"); //GT-new_tiles_16_for web144.jpg
        tiles.add("GT-new_tiles_16_for web137.jpg"); //GT-new_tiles_16_for web137.jpg
        tiles.add("GT-new_tiles_16_for web142.jpg"); //GT-new_tiles_16_for web142.jpg

        tiles.add("GT-new_tiles_16_for web156.jpg"); //GT-new_tiles_16_for web156.jpg

        tiles.add("GT-new_tiles_16_for web18.jpg"); //GT-new_tiles_16_for web18.jpg
        tiles.add("GT-new_tiles_16_for web21.jpg"); //GT-new_tiles_16_for web21.jpg
        tiles.add("GT-new_tiles_16_for web25.jpg"); //GT-new_tiles_16_for web25.jpg
        tiles.add("GT-new_tiles_16_for web70.jpg"); //GT-new_tiles_16_for web70.jpg

        tiles.add("GT-new_tiles_16_for web71.jpg"); //GT-new_tiles_16_for web71.jpg
        tiles.add("GT-new_tiles_16_for web73.jpg"); //GT-new_tiles_16_for web73.jpg
        tiles.add("GT-new_tiles_16_for web85.jpg"); //GT-new_tiles_16_for web85.jpg
        tiles.add("GT-new_tiles_16_for web99.jpg"); //GT-new_tiles_16_for web99.jpg

        tiles.add("GT-new_tiles_16_for web101.jpg"); //GT-new_tiles_16_for web101.jpg
        tiles.add("GT-new_tiles_16_for web109.jpg"); //GT-new_tiles_16_for web109.jpg
        tiles.add("GT-new_tiles_16_for web135.jpg"); //GT-new_tiles_16_for web135.jpg
        tiles.add("GT-new_tiles_16_for web136.jpg"); //GT-new_tiles_16_for web136.jpg

        addAllTilesToFaceDown(tiles);
        shuffleTiles();
    }

    /**
     * Adds a list of tile file names to the face-down tile pool.
     *
     * @param tiles the list of tile file names to add
     */
    public void addAllTilesToFaceDown(List<String> tiles) {
        faceDownTiles.addAll(tiles);
    }

    /**
     * Randomly shuffles the list of face-down tiles.
     */
    public void shuffleTiles() {
        Collections.shuffle(this.faceDownTiles, new Random());
    }
    /**
     *
     */
}