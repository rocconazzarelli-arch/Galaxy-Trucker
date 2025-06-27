package View.GuiRunner.GUI.scene;

import Model.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import Controller.Controller;

public class FlightSceneApp extends Application {
    private List<Tile> createTiles() {
        List<Tile> tiles = new ArrayList<>();
        // aggiungi qui tutte le tile (come hai fatto)
        return tiles;
    }
    private List<String> players = new ArrayList<>();
    private String[][] matrix;
    private  int batteries;
    private  int cargo;
    private  int passengers;
    private  int aliens;


    @Override
    public void start(Stage primaryStage) {
        this.batteries = 0;
        this.cargo = 0;
        this.passengers = 0;
        this.aliens = 0;

        Player p1 = new Player("Alice", 0.0, "RED", null, null);
        Player p2 = new Player("Bob", 0.0, "BLUE", null, null);

        Controller dummyController = new Controller();
        PlayerBoard b1 = new PlayerBoard(p1, dummyController);
        PlayerBoard b2 = new PlayerBoard(p2, dummyController);
        p1.setMyBoard(b1);
        p2.setMyBoard(b2);

        Tile tile = new Pipe(new int[]{1,3,3,0}, 5, 4, b1, "GT-new_tiles_16_for web53.jpg");
        b1.addTile(tile, 5, 4);

        List<String> players = List.of(p1.getNickname(), p2.getNickname());

        FlightSceneController controller = new FlightSceneController(primaryStage, null, players, matrix, batteries, cargo, passengers, aliens);
        Scene scene = new Scene(controller.getRoot(), 1300, 700);
        primaryStage.setScene(scene);
        primaryStage.show();

    }

    public static void main(String[] args) {
        launch(args);
    }

    private void populateMatrix() {
        //cambio da matrice di tile a matrice di string
//        String[][] idMatrix = new String[matrix.length][matrix[0].length];
//        for (int i = 0; i < matrix.length; i++) {
//            for (int j = 0; j < matrix[i].length; j++) {
//                idMatrix[i][j] = (matrix[i][j] != null) ? matrix[i][j].getImageId() : null;
//            }
//        }
    }
    private void Tiles() {
        List<Tile> tiles= new ArrayList<>();
        tiles.add(new Pipe(new int[]{1, 3, 3, 0}, -1, -1, null, "GT-new_tiles_16_for web53.jpg")); //GT-new_tiles_16_for web53.jpg
        tiles.add(new Pipe(new int[]{3, 1, 3, 0}, -1, -1, null, "GT-new_tiles_16_for web54.jpg")); //GT-new_tiles_16_for web54.jpg
        tiles.add(new Pipe(new int[]{3, 1, 3, 1}, -1, -1, null, "GT-new_tiles_16_for web55.jpg")); //GT-new_tiles_16_for web55.jpg
        tiles.add(new Pipe(new int[]{3, 1, 3, 2}, -1, -1, null,"GT-new_tiles_16_for web56.jpg")); //GT-new_tiles_16_for web56.jpg
        tiles.add(new Pipe(new int[]{3, 2, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web57.jpg")); //GT-new_tiles_16_for web57.jpg
        tiles.add(new Pipe(new int[]{3, 3, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web58.jpg")); //GT-new_tiles_16_for web58.jpg
        tiles.add(new Pipe(new int[]{3, 3, 2, 0}, -1, -1, null, "GT-new_tiles_16_for web59.jpg")); //GT-new_tiles_16_for web59.jpg
        tiles.add(new Pipe(new int[]{3, 3, 2, 2}, -1, -1, null,"GT-new_tiles_16_for web60.jpg")); //GT-new_tiles_16_for web60.jpg

        tiles.add(new PowerCenter(new int[]{0, 3, 1, 1}, -1, -1, null, "GT-new_tiles_16_for web.jpg", 2)); //GT-new_tiles_16_for web.jpg
        tiles.add(new PowerCenter(new int[]{0, 3, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web2.jpg", 2)); //GT-new_tiles_16_for web2.jpg
        tiles.add(new PowerCenter(new int[]{0, 3, 2, 1}, -1, -1, null, "GT-new_tiles_16_for web3.jpg",2)); //GT-new_tiles_16_for web3.jpg
        tiles.add(new PowerCenter(new int[]{1, 2, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web4.jpg", 2)); //GT-new_tiles_16_for web4.jpg
        tiles.add(new PowerCenter(new int[]{1, 3, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web5.jpg", 2)); //GT-new_tiles_16_for web5.jpg
        tiles.add(new PowerCenter(new int[]{1, 3, 1, 1}, -1, -1, null,"GT-new_tiles_16_for web6.jpg", 2)); //GT-new_tiles_16_for web6.jpg
        tiles.add(new PowerCenter(new int[]{2, 3, 2, 2}, -1, -1, null,"GT-new_tiles_16_for web7.jpg", 2)); //GT-new_tiles_16_for web7.jpg
        tiles.add(new PowerCenter(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web8.jpg", 2)); //GT-new_tiles_16_for web8.jpg
        tiles.add(new PowerCenter(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web9.jpg", 2)); //GT-new_tiles_16_for web9.jpg
        tiles.add(new PowerCenter(new int[]{3, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web10.jpg", 2)); //GT-new_tiles_16_for web10.jpg
        tiles.add(new PowerCenter(new int[]{3, 3, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web11.jpg", 2)); //GT-new_tiles_16_for web11.jpg
        tiles.add(new PowerCenter(new int[]{0, 1, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web12.jpg", 3)); //GT-new_tiles_16_for web12.jpg
        tiles.add(new PowerCenter(new int[]{0, 1, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web13.jpg", 3)); //GT-new_tiles_16_for web13.jpg
        tiles.add(new PowerCenter(new int[]{0, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web14.jpg", 3)); //GT-new_tiles_16_for web14.jpg
        tiles.add(new PowerCenter(new int[]{0, 2, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web15.jpg", 3)); //GT-new_tiles_16_for web15.jpg
        tiles.add(new PowerCenter(new int[]{0, 2, 2, 1}, -1, -1, null,"GT-new_tiles_16_for web16.jpg", 3)); //GT-new_tiles_16_for web16.jpg
        tiles.add(new PowerCenter(new int[]{1, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web17.jpg", 3)); //GT-new_tiles_16_for web17.jpg

        tiles.add(new HousingUnit(new int[]{1, 0, 0, 3}, -1, -1, null,"GT-new_tiles_16_for web35.jpg")); //GT-new_tiles_16_for web35.jpg
        tiles.add(new HousingUnit(new int[]{1, 1, 2, 1}, -1, -1, null,"GT-new_tiles_16_for web36.jpg")); //GT-new_tiles_16_for web36.jpg
        tiles.add(new HousingUnit(new int[]{1, 1, 2, 2}, -1, -1, null,"GT-new_tiles_16_for web37.jpg")); //GT-new_tiles_16_for web37.jpg
        tiles.add(new HousingUnit(new int[]{1, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web38.jpg")); //GT-new_tiles_16_for web38.jpg
        tiles.add(new HousingUnit(new int[]{1, 2, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web39.jpg")); //GT-new_tiles_16_for web39.jpg
        tiles.add(new HousingUnit(new int[]{1, 2, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web40.jpg")); //GT-new_tiles_16_for web40.jpg
        tiles.add(new HousingUnit(new int[]{2, 0, 1, 3}, -1, -1, null,"GT-new_tiles_16_for web41.jpg")); //GT-new_tiles_16_for web41.jpg
        tiles.add(new HousingUnit(new int[]{2, 1, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web42.jpg")); //GT-new_tiles_16_for web42.jpg
        tiles.add(new HousingUnit(new int[]{2, 2, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web43.jpg")); //GT-new_tiles_16_for web43.jpg
        tiles.add(new HousingUnit(new int[]{2, 3, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web44.jpg")); //GT-new_tiles_16_for web44.jpg
        tiles.add(new HousingUnit(new int[]{3, 0, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web45.jpg")); //GT-new_tiles_16_for web45.jpg
        tiles.add(new HousingUnit(new int[]{3, 0, 1, 1}, -1, -1, null,"GT-new_tiles_16_for web46.jpg")); //GT-new_tiles_16_for web46.jpg
        tiles.add(new HousingUnit(new int[]{3, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web47.jpg")); //GT-new_tiles_16_for web47.jpg
        tiles.add(new HousingUnit(new int[]{3, 1, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web48.jpg")); //GT-new_tiles_16_for web48.jpg
        tiles.add(new HousingUnit(new int[]{3, 1, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web49.jpg")); //GT-new_tiles_16_for web49.jpg
        tiles.add(new HousingUnit(new int[]{3, 2, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web50.jpg")); //GT-new_tiles_16_for web50.jpg
        tiles.add(new HousingUnit(new int[]{3, 2, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web51.jpg")); //GT-new_tiles_16_for web51.jpg

        tiles.add(new AlienAddOn(new int[]{2, 1, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web143.jpg", AlienColor.PURPLE)); //GT-new_tiles_16_for web143.jpg
        tiles.add(new AlienAddOn(new int[]{2, 2, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web144.jpg", AlienColor.PURPLE)); //GT-new_tiles_16_for web144.jpg
        tiles.add(new AlienAddOn(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web145.jpg", AlienColor.PURPLE)); //GT-new_tiles_16_for web145.jpg
        tiles.add(new AlienAddOn(new int[]{3, 0, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web146.jpg", AlienColor.PURPLE)); //GT-new_tiles_16_for web146.jpg
        tiles.add(new AlienAddOn(new int[]{3, 0, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web147.jpg", AlienColor.PURPLE)); //GT-new_tiles_16_for web147.jpg
        tiles.add(new AlienAddOn(new int[]{3, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web148.jpg", AlienColor.PURPLE)); //GT-new_tiles_16_for web148.jpg
        tiles.add(new AlienAddOn(new int[]{1, 1, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web137.jpg", AlienColor.BROWN)); //GT-new_tiles_16_for web137.jpg
        tiles.add(new AlienAddOn(new int[]{1, 2, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web138.jpg", AlienColor.BROWN)); //GT-new_tiles_16_for web138.jpg
        tiles.add(new AlienAddOn(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web139.jpg", AlienColor.BROWN)); //GT-new_tiles_16_for web139.jpg
        tiles.add(new AlienAddOn(new int[]{3, 0, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web140.jpg", AlienColor.BROWN)); //GT-new_tiles_16_for web140.jpg
        tiles.add(new AlienAddOn(new int[]{3, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web141.jpg", AlienColor.BROWN)); //GT-new_tiles_16_for web141.jpg
        tiles.add(new AlienAddOn(new int[]{3, 1, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web142.jpg", AlienColor.BROWN)); //GT-new_tiles_16_for web142.jpg

        tiles.add(new Shield(new int[]{1, 0, 1, 3}, -1, -1, null,"GT-new_tiles_16_for web149.jpg")); //GT-new_tiles_16_for web149.jpg
        tiles.add(new Shield(new int[]{1, 1, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web150.jpg")); //GT-new_tiles_16_for web150.jpg
        tiles.add(new Shield(new int[]{1, 2, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web151.jpg")); //GT-new_tiles_16_for web151.jpg
        tiles.add(new Shield(new int[]{2, 0, 0, 3}, -1, -1, null,"GT-new_tiles_16_for web152.jpg")); //GT-new_tiles_16_for web152.jpg
        tiles.add(new Shield(new int[]{2, 0, 2, 2}, -1, -1, null,"GT-new_tiles_16_for web153.jpg")); //GT-new_tiles_16_for web153.jpg
        tiles.add(new Shield(new int[]{2, 1, 2, 1}, -1, -1, null,"GT-new_tiles_16_for web154.jpg")); //GT-new_tiles_16_for web154.jpg
        tiles.add(new Shield(new int[]{3, 0, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web155.jpg")); //GT-new_tiles_16_for web155.jpg
        tiles.add(new Shield(new int[]{3, 0, 2, 2}, -1, -1, null,"GT-new_tiles_16_for web156.jpg")); //GT-new_tiles_16_for web156.jpg

        tiles.add(new Storage(new int[]{0, 2, 1, 3}, -1, -1, null,"GT-new_tiles_16_for web18.jpg", 2, false)); //GT-new_tiles_16_for web18.jpg
        tiles.add(new Storage(new int[]{1, 2, 1, 3}, -1, -1, null,"GT-new_tiles_16_for web19.jpg", 2, false)); //GT-new_tiles_16_for web19.jpg
        tiles.add(new Storage(new int[]{1, 2, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web20.jpg", 2, false)); //GT-new_tiles_16_for web20.jpg
        tiles.add(new Storage(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web21.jpg", 2, false)); //GT-new_tiles_16_for web21.jpg
        tiles.add(new Storage(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web22.jpg", 2, false)); //GT-new_tiles_16_for web22.jpg
        tiles.add(new Storage(new int[]{3, 0, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web23.jpg", 2, false)); //GT-new_tiles_16_for web23.jpg
        tiles.add(new Storage(new int[]{3, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web24.jpg", 2, false)); //GT-new_tiles_16_for web24.jpg
        tiles.add(new Storage(new int[]{3, 2, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web25.jpg", 2, false)); //GT-new_tiles_16_for web25.jpg
        tiles.add(new Storage(new int[]{3, 3, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web26.jpg", 2, false)); //GT-new_tiles_16_for web26.jpg
        tiles.add(new Storage(new int[]{1, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web27.jpg", 3, false)); //GT-new_tiles_16_for web27.jpg
        tiles.add(new Storage(new int[]{0, 1, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web28.jpg", 3, false)); //GT-new_tiles_16_for web28.jpg
        tiles.add(new Storage(new int[]{2, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web29.jpg", 3, false)); //GT-new_tiles_16_for web29.jpg
        tiles.add(new Storage(new int[]{0, 2, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web30.jpg", 3, false)); //GT-new_tiles_16_for web30.jpg
        tiles.add(new Storage(new int[]{1, 1, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web31.jpg", 3, false)); //GT-new_tiles_16_for web31.jpg
        tiles.add(new Storage(new int[]{2, 2, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web32.jpg", 3, false)); //GT-new_tiles_16_for web32.jpg

        tiles.add(new Storage(new int[]{3, 0, 2, 1}, -1, -1, null,"GT-new_tiles_16_for web62.jpg", 1, true)); //GT-new_tiles_16_for web62.jpg
        tiles.add(new Storage(new int[]{3, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web63.jpg", 1, true)); //GT-new_tiles_16_for web63.jpg
        tiles.add(new Storage(new int[]{3, 1, 1, 1}, -1, -1, null,"GT-new_tiles_16_for web64.jpg", 1, true)); //GT-new_tiles_16_for web64.jpg
        tiles.add(new Storage(new int[]{3, 2, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web65.jpg", 1, true)); //GT-new_tiles_16_for web65.jpg
        tiles.add(new Storage(new int[]{3, 2, 2, 2}, -1, -1, null,"GT-new_tiles_16_for web66.jpg", 1, true)); //GT-new_tiles_16_for web66.jpg
        tiles.add(new Storage(new int[]{3, 3, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web67.jpg", 1, true)); //GT-new_tiles_16_for web67.jpg
        tiles.add(new Storage(new int[]{1, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web68.jpg", 2, true)); //GT-new_tiles_16_for web68.jpg
        tiles.add(new Storage(new int[]{1, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web69.jpg", 2, true)); //GT-new_tiles_16_for web69.jpg
        tiles.add(new Storage(new int[]{2, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web70.jpg", 2, true)); //GT-new_tiles_16_for web70.jpg

        tiles.add(new Heater(new int[]{0, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web71.jpg", 1)); //GT-new_tiles_16_for web71.jpg
        tiles.add(new Heater(new int[]{0, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web72.jpg", 1)); //GT-new_tiles_16_for web72.jpg
        tiles.add(new Heater(new int[]{0, 1, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web73.jpg", 1)); //GT-new_tiles_16_for web73.jpg
        tiles.add(new Heater(new int[]{0, 1, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web74.jpg", 1)); //GT-new_tiles_16_for web74.jpg
        tiles.add(new Heater(new int[]{0, 1, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web75.jpg", 1)); //GT-new_tiles_16_for web75.jpg
        tiles.add(new Heater(new int[]{0, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web76.jpg", 1)); //GT-new_tiles_16_for web76.jpg
        tiles.add(new Heater(new int[]{0, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web77.jpg", 1)); //GT-new_tiles_16_for web77.jpg
        tiles.add(new Heater(new int[]{0, 2, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web78.jpg", 1)); //GT-new_tiles_16_for web78.jpg
        tiles.add(new Heater(new int[]{0, 3, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web79.jpg", 1)); //GT-new_tiles_16_for web79.jpg
        tiles.add(new Heater(new int[]{1, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web80.jpg", 1)); //GT-new_tiles_16_for web80.jpg
        tiles.add(new Heater(new int[]{1, 2, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web81.jpg", 1)); //GT-new_tiles_16_for web81.jpg
        tiles.add(new Heater(new int[]{1, 3, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web82.jpg", 1)); //GT-new_tiles_16_for web82.jpg
        tiles.add(new Heater(new int[]{1, 3, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web83.jpg", 1)); //GT-new_tiles_16_for web83.jpg
        tiles.add(new Heater(new int[]{2, 0, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web84.jpg", 1)); //GT-new_tiles_16_for web84.jpg
        tiles.add(new Heater(new int[]{2, 1, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web85.jpg", 1)); //GT-new_tiles_16_for web85.jpg
        tiles.add(new Heater(new int[]{2, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web86.jpg", 1)); //GT-new_tiles_16_for web86.jpg
        tiles.add(new Heater(new int[]{2, 3, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web87.jpg", 1)); //GT-new_tiles_16_for web87.jpg
        tiles.add(new Heater(new int[]{3, 0, 0, 0}, -1, -1, null,"T-new_tiles_16_for web88.jpg", 1)); //GT-new_tiles_16_for web88.jpg
        tiles.add(new Heater(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web89.jpg", 1)); //GT-new_tiles_16_for web89.jpg
        tiles.add(new Heater(new int[]{3, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web90.jpg", 1)); //GT-new_tiles_16_for web90.jpg
        tiles.add(new Heater(new int[]{3, 1, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web91.jpg", 1)); //GT-new_tiles_16_for web91.jpg
        tiles.add(new Heater(new int[]{0, 1, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web92.jpg", 2)); //GT-new_tiles_16_for web92.jpg
        tiles.add(new Heater(new int[]{0, 1, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web93.jpg", 2)); //GT-new_tiles_16_for web93.jpg
        tiles.add(new Heater(new int[]{0, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web94.jpg", 2)); //GT-new_tiles_16_for web94.jpg
        tiles.add(new Heater(new int[]{0, 3, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web95.jpg", 2)); //GT-new_tiles_16_for web95.jpg
        tiles.add(new Heater(new int[]{1, 1, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web96.jpg", 2)); //GT-new_tiles_16_for web96.jpg
        tiles.add(new Heater(new int[]{2, 2, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web97.jpg", 2)); //GT-new_tiles_16_for web97.jpg
        tiles.add(new Heater(new int[]{2, 3, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web98.jpg", 2)); //GT-new_tiles_16_for web98.jpg
        tiles.add(new Heater(new int[]{3, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web99.jpg", 2)); //GT-new_tiles_16_for web99.jpg
        tiles.add(new Heater(new int[]{3, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web100.jpg", 2)); //GT-new_tiles_16_for web100.jpg

        tiles.add(new Drill(new int[]{0, 0, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web101.jpg", 1)); //GT-new_tiles_16_for web101.jpg
        tiles.add(new Drill(new int[]{0, 0, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web102.jpg", 1)); //GT-new_tiles_16_for web102.jpg
        tiles.add(new Drill(new int[]{0, 0, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web103.jpg", 1)); //GT-new_tiles_16_for web103.jpg
        tiles.add(new Drill(new int[]{0, 0, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web104.jpg", 1)); //GT-new_tiles_16_for web104.jpg
        tiles.add(new Drill(new int[]{0, 0, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web105.jpg", 1)); //GT-new_tiles_16_for web105.jpg
        tiles.add(new Drill(new int[]{0, 0, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web106.jpg", 1)); //GT-new_tiles_16_for web106.jpg
        tiles.add(new Drill(new int[]{0, 0, 1, 3}, -1, -1, null,"GT-new_tiles_16_for web107.jpg", 1)); //GT-new_tiles_16_for web107.jpg
        tiles.add(new Drill(new int[]{0, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web108.jpg", 1)); //GT-new_tiles_16_for web108.jpg
        tiles.add(new Drill(new int[]{0, 0, 2, 1}, -1, -1, null,"GT-new_tiles_16_for web109.jpg", 1)); //GT-new_tiles_16_for web109.jpg
        tiles.add(new Drill(new int[]{0, 0, 2, 3}, -1, -1, null,"GT-new_tiles_16_for web110.jpg", 1)); //GT-new_tiles_16_for web110.jpg
        tiles.add(new Drill(new int[]{0, 0, 3, 1}, -1, -1, null,"GT-new_tiles_16_for web111.jpg", 1)); //GT-new_tiles_16_for web111.jpg
        tiles.add(new Drill(new int[]{1, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web112.jpg", 1)); //GT-new_tiles_16_for web112.jpg
        tiles.add(new Drill(new int[]{1, 0, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web113.jpg", 1)); //GT-new_tiles_16_for web113.jpg
        tiles.add(new Drill(new int[]{1, 0, 0, 3}, -1, -1, null,"GT-new_tiles_16_for web114.jpg", 1)); //GT-new_tiles_16_for web114.jpg
        tiles.add(new Drill(new int[]{1, 0, 1, 1}, -1, -1, null,"GT-new_tiles_16_for web115.jpg", 1)); //GT-new_tiles_16_for web115.jpg
        tiles.add(new Drill(new int[]{1, 0, 2, 3}, -1, -1, null,"GT-new_tiles_16_for web116.jpg", 1)); //GT-new_tiles_16_for web116.jpg
        tiles.add(new Drill(new int[]{1, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web117.jpg", 1)); //GT-new_tiles_16_for web117.jpg
        tiles.add(new Drill(new int[]{2, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web118.jpg", 1)); //GT-new_tiles_16_for web118.jpg
        tiles.add(new Drill(new int[]{2, 0, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web119.jpg", 1)); //GT-new_tiles_16_for web119.jpg
        tiles.add(new Drill(new int[]{2, 0, 0, 3}, -1, -1, null,"GT-new_tiles_16_for web120.jpg", 1)); //GT-new_tiles_16_for web120.jpg
        tiles.add(new Drill(new int[]{2, 0, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web121.jpg", 1)); //GT-new_tiles_16_for web121.jpg
        tiles.add(new Drill(new int[]{2, 0, 1, 3}, -1, -1, null,"GT-new_tiles_16_for web122.jpg", 1)); //GT-new_tiles_16_for web122.jpg
        tiles.add(new Drill(new int[]{2, 0, 2, 2}, -1, -1, null,"GT-new_tiles_16_for web123.jpg", 1)); //GT-new_tiles_16_for web123.jpg
        tiles.add(new Drill(new int[]{3, 0, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web124.jpg", 1)); //GT-new_tiles_16_for web124.jpg
        tiles.add(new Drill(new int[]{3, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web125.jpg", 1)); //GT-new_tiles_16_for web125.jpg

        tiles.add(new Drill(new int[]{0, 0, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web126.jpg", 2)); //GT-new_tiles_16_for web126.jpg
        tiles.add(new Drill(new int[]{0, 0, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web127.jpg", 2)); //GT-new_tiles_16_for web127.jpg
        tiles.add(new Drill(new int[]{0, 0, 1, 3}, -1, -1, null,"GT-new_tiles_16_for web128.jpg", 2)); //GT-new_tiles_16_for web128.jpg
        tiles.add(new Drill(new int[]{0, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web129.jpg", 2)); //GT-new_tiles_16_for web129.jpg
        tiles.add(new Drill(new int[]{0, 0, 3, 2}, -1, -1, null,"GT-new_tiles_16_for web130.jpg", 2)); //GT-new_tiles_16_for web130.jpg
        tiles.add(new Drill(new int[]{1, 0, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web131.jpg", 2)); //GT-new_tiles_16_for web131.jpg
        tiles.add(new Drill(new int[]{1, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web132.jpg", 2)); //GT-new_tiles_16_for web132.jpg
        tiles.add(new Drill(new int[]{2, 0, 0, 3}, -1, -1, null,"GT-new_tiles_16_for web133.jpg", 2)); //GT-new_tiles_16_for web133.jpg
        tiles.add(new Drill(new int[]{2, 0, 2, 1}, -1, -1, null,"GT-new_tiles_16_for web134.jpg", 2)); //GT-new_tiles_16_for web134.jpg
        tiles.add(new Drill(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web135.jpg", 2)); //GT-new_tiles_16_for web135.jpg
        tiles.add(new Drill(new int[]{3, 0, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web136.jpg", 2)); //GT-new_tiles_16_for web136.jpg
    }

}

