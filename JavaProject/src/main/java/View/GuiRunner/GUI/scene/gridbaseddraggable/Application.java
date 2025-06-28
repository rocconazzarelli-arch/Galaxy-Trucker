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

public class Application extends javafx.application.Application {
    private List<String> faceDownTiles= new ArrayList<>();
    private List<String> playerArray= new ArrayList<>();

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

    public static void main(String[] args) {
            launch(args);
        }

    public void initializePlayers() {
        String[] colors = {"RED", "YELLOW", "BLUE", "GREEN"};

        for (String color : colors) {
            String nickname = "Player_" + color;
            Player player = new Player(nickname, 0.0, color, null, null);
            playerArray.add(player.getNickname());
        }
    }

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

        //aggiungere tutte le tile
        addAllTilesToFaceDown(tiles);
        shuffleTiles();
    }
    public void addAllTilesToFaceDown(List<String> tiles) {
        faceDownTiles.addAll(tiles);
    }
    public void shuffleTiles() {
        Collections.shuffle(this.faceDownTiles, new Random());
    }

}