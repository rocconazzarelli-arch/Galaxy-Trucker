package View.GuiRunner.GUI;

import Model.*;
import View.GuiRunner.GUI.scene.FlightSceneController;
import View.GuiRunner.GUI.scene.GenericSceneController;
import View.GuiRunner.GUI.scene.PopUpSceneController;
import View.GuiRunner.GUI.scene.gridbaseddraggable.GameSceneBuilder;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import observer.ViewObservable;
import observer.ViewObserver;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Main controller for the GUI scenes.
 */
public class SceneController extends ViewObservable {

    private static Scene activeScene;
    private static GenericSceneController activeController;
    public static Stage mainStage;
    private static Gui gui;  // AGGIUNTO: riferimento globale alla GUI

    public static void setMainStage(Stage stage) {
        mainStage = stage;
    }

    public static void setGui(Gui guiInstance) {
        gui = guiInstance;
    }

    public static Stage getMainStage()
    {
        return mainStage;
    }


    public static Scene getActiveScene() {
        return activeScene;
    }

    public static GenericSceneController getActiveController() {
        return activeController;
    }
    public static void setActiveController(GenericSceneController controller) {
        System.out.println("✅ Controller attivo: " + controller.getClass().getSimpleName());
        activeController = controller;
    }



    public static void switchToBuildScene(Gui gui, List<String> faceDownTiles, List<String> playerArray, String playerColor, boolean isLearningFlight) {
        GameSceneBuilder controller = new GameSceneBuilder(mainStage, gui, faceDownTiles, playerArray, playerColor, isLearningFlight);
        //mainStage.setScene(buildScene);Scene buildScene = View.GuiRunner.GUI.scene.gridbaseddraggable.GameSceneBuilder.createMultiplayerScene(mainStage, gui, faceDownTiles, playerArray, playerColor, isLearningFlight);


        activeController = controller;
    }

    public static FlightSceneController switchToFlightScene(Gui gui, List<String> players, Map<String, TileInfo[][]> matrix, Map<String, Integer> batteries, Map<String, Integer> cargo, Map<String, Integer> passengers, Map<String, Integer> aliens, Map<String, Double> points, boolean isLearningFlight)
    {
        FlightSceneController controller = new FlightSceneController( mainStage,  gui, players, matrix,  batteries,  cargo,  passengers,  aliens, points,  isLearningFlight);
        Scene flightScene = new Scene(controller.getRoot(), 1200, 800);
        mainStage.setScene(flightScene);
        activeScene = flightScene;
        activeController = controller;
        return controller;
    }

    /**
     public static void switchToFlightScene(Gui gui, List<Player> playerArray) {
     Scene flightScene = View.GuiRunner.GUI.scene.FlightSceneController(mainStage, gui, faceDownTiles, playerArray);
     mainStage.setScene(flightScene);
     }
     **/

    /**
    public static void switchToFlightScene(Gui gui,String [] pathArray, List<Player> playerArray, List<Card> cards) {
        FlightSceneController controller = new FlightSceneController( gui,pathArray, playerArray,  cards);
        Scene scene = new Scene(controller.getRoot(), 600, 400);  // Dimensioni basate sulla scena costruita
        mainStage.setTitle("Galaxy Trucker - Flight Phase");
        mainStage.setScene(scene);
        mainStage.show();
        controller.updateRocketPositions(pathArray);
    } **/

    public static void switchToEndGameScene(Gui gui, Map<String, Double> finalScores) {
        Scene endScene = View.GuiRunner.GUI.scene.EndGameSceneBuilder.createEndGameScene(mainStage, finalScores);
        mainStage.setScene(endScene);
    }







    /**
     * when called gives out a popup window
     * @param scene is the scene that is shown by the popup window
     */

    public static void showPopUP(String scene) {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(SceneController.class.getResource(scene));

        Parent root;
        try {
            root = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        PopUpSceneController popUpSceneController = loader.getController();
        Scene popUpScene = new Scene(root);
        popUpSceneController.setScene(popUpScene);
        popUpSceneController.displayPopUp();
    }


}
