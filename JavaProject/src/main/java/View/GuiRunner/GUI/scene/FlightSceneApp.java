package View.GuiRunner.GUI.scene;

import Model.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import java.util.*;

public class FlightSceneApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Creates the two players
        Player p1 = new Player("Alice", 0.0, "RED", null, null);
        Player p2 = new Player("Bob", 0.0, "BLUE", null, null);
        List<String> players = new ArrayList<>(List.of(p1.getNickname(), p2.getNickname()));

        // Map of the image matrices of each player
        Map<String, TileInfo[][]> matrixMap = new HashMap<>();

        // Map of the statistics
        Map<String, Integer> batteriesMap = new HashMap<>();
        Map<String, Integer> cargoMap = new HashMap<>();
        Map<String, Integer> passengersMap = new HashMap<>();
        Map<String, Integer> aliensMap = new HashMap<>();
        Map<String, Double> pointsMap = new HashMap<>();

        // PlayerBoard 1 with Heater and Storage
        PlayerBoard board1 = new PlayerBoard(p1, null);
        board1.addTileSenzaMessaggi(new Heater(new int[]{0, 3, 3, 0}, 7, 6, board1, "GT-new_tiles_16_for web72.jpg", 1), 7, 6);
        board1.addTileSenzaMessaggi(new Storage(new int[]{1, 0, 0, 0}, 7, 8, board1, "GT-new_tiles_16_for web19.jpg", 2, false), 7, 8);
        board1.addTileSenzaMessaggi(new CentralHousingUnit(new int[]{3, 3, 3, 3}, 7,7, board1,"GT-new_tiles_16_for web33.jpg"), 7,7);
        matrixMap.put(p1.getNickname(), extractImageMatrix(board1));
        batteriesMap.put(p1.getNickname(), 2);
        cargoMap.put(p1.getNickname(), 5);
        passengersMap.put(p1.getNickname(), 3);
        aliensMap.put(p1.getNickname(), 1);
        pointsMap.put(p1.getNickname(), 0.0);

        // PlayerBoard 2 with Drill and PowerCenter
        PlayerBoard board2 = new PlayerBoard(p2, null);
        board2.addTileSenzaMessaggi(new Drill(new int[]{1, 0, 0, 3}, 6, 7, board2, "GT-new_tiles_16_for web114.jpg", 1), 6, 7);
        board2.addTileSenzaMessaggi(new PowerCenter(new int[]{3, 0, 0, 0}, 7, 8, board2, "GT-new_tiles_16_for web8.jpg", 2), 7, 8);
        board2.addTileSenzaMessaggi(new CentralHousingUnit(new int[]{3, 3, 3, 3}, 7,7, board2,"GT-new_tiles_16_for web34.jpg"), 7,7);
        matrixMap.put(p2.getNickname(), extractImageMatrix(board2));
        batteriesMap.put(p2.getNickname(), 1);
        cargoMap.put(p2.getNickname(), 3);
        passengersMap.put(p2.getNickname(), 2);
        aliensMap.put(p2.getNickname(), 0);
        pointsMap.put(p2.getNickname(), 0.0);

        boolean isLearningFlight = false;

        // Path array for the rockets (colour of the players along the track)
        String[] pathArray;
        if (isLearningFlight) {
            pathArray = new String[18];
        }else{
            pathArray = new String[24];
        }

        for (int i = 0; i < pathArray.length; i++) {
            pathArray[i] = "RED";
        }
//        pathArray[0] = "RED";
//        pathArray[2] = "BLUE";


        // Creates the controller
        FlightSceneController controller = new FlightSceneController(
                primaryStage,
                null,
                players,
                matrixMap,
                batteriesMap,
                cargoMap,
                passengersMap,
                aliensMap,
                pointsMap, isLearningFlight
        );

        Scene scene = new Scene(controller.getRoot(), 1300, 700);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Flight Phase Test");
        primaryStage.show();

        // Simulates the starting position of the rockets
        controller.updateRocketPositions(pathArray);

        // After 5 seconds, updates the position of the rockets
        PauseTransition pause = new PauseTransition(Duration.seconds(5));
        pause.setOnFinished(event -> {
            String[] newPathArray = new String[24];
            for (int i = 0; i < newPathArray.length; i++) {
                if (i == 2) {
                    newPathArray[i] = "BLUE";
                } else if (i == 4) {
                    newPathArray[i] = "RED";
                } else {
                    newPathArray[i] = null;
                }
            }
            controller.updateRocketPositions(newPathArray);
        });
        pause.play();
    }

    public static void main(String[] args) {
        launch(args);
    }

    private TileInfo[][] extractImageMatrix(PlayerBoard board) {
        Tile[][] matrix = board.getMatrixBoard();
        TileInfo[][] idMatrix = new TileInfo[matrix.length][matrix[0].length];
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                if(matrix[i][j] != null){
                    idMatrix[i][j] = new TileInfo(
                            matrix[i][j].getImageId(),
                            matrix[i][j].getRotations()
                    );
                }
            }
        }
        return idMatrix;
    }
}

