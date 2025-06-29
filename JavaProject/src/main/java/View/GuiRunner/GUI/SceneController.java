package View.GuiRunner.GUI;

import Model.*;
import View.GuiRunner.GUI.scene.FlightSceneController;
import View.GuiRunner.GUI.scene.GenericSceneController;
import View.GuiRunner.GUI.scene.PopUpSceneController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import observer.ViewObservable;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Central controller for managing scene transitions and active controllers in the JavaFX GUI.
 */
public class SceneController extends ViewObservable {

    private static Scene activeScene;
    private static GenericSceneController activeController;
    private static Stage mainStage;
    private static Gui gui;

    /**
     * Sets the main JavaFX stage used by all scenes.
     *
     * @param stage the primary stage
     */
    public static void setMainStage(Stage stage) {
        mainStage = stage;
    }

    /**
     * Sets the GUI instance for reference in controllers.
     *
     * @param guiInstance the GUI object
     */
    public static void setGui(Gui guiInstance) {
        gui = guiInstance;
    }

    /**
     * Returns the main JavaFX stage.
     *
     * @return the main stage
     */
    public static Stage getMainStage()
    {
        return mainStage;
    }

    /**
     * Returns the currently active scene.
     *
     * @return the active scene
     */
    public static Scene getActiveScene() {
        return activeScene;
    }

    /**
     * Returns the currently active controller.
     *
     * @return the active scene controller
     */
    public static GenericSceneController getActiveController() {
        return activeController;
    }

    /**
     * Sets the currently active controller.
     *
     * @param controller the controller to activate
     */
    public static void setActiveController(GenericSceneController controller) {
        System.out.println("✅ Controller attivo: " + controller.getClass().getSimpleName());
        activeController = controller;
    }

    /**
     * Switches to the multiplayer build scene.
     *
     * @param gui the GUI instance
     * @param faceDownTiles list of initial face-down tile IDs
     * @param playerArray list of player nicknames
     * @param playerColor color assigned to this player
     * @param isLearningFlight true if this is a trial flight
     */
    public static void switchToBuildScene(Gui gui, List<String> faceDownTiles, List<String> playerArray, String playerColor, boolean isLearningFlight) {
        Scene buildScene = View.GuiRunner.GUI.scene.gridbaseddraggable.GameSceneBuilder.createMultiplayerScene(mainStage, gui, faceDownTiles, playerArray, playerColor, isLearningFlight);
        mainStage.setScene(buildScene);
    }

    /**
     * Switches to the flight phase scene.
     *
     * @param gui the GUI instance
     * @param players list of player nicknames
     * @param matrix player ship tile matrices
     * @param batteries battery counts
     * @param cargo cargo counts
     * @param passengers passenger counts
     * @param aliens alien counts
     * @param points player scores
     * @param isLearningFlight true if this is a trial flight
     * @return the created FlightSceneController
     */
    public static FlightSceneController switchToFlightScene(Gui gui, List<String> players, Map<String, TileInfo[][]> matrix, Map<String, Integer> batteries, Map<String, Integer> cargo, Map<String, Integer> passengers, Map<String, Integer> aliens, Map<String, Double> points, boolean isLearningFlight)
    {
        FlightSceneController controller = new FlightSceneController( mainStage,  gui, players, matrix,  batteries,  cargo,  passengers,  aliens, points,  isLearningFlight);
        Scene flightScene = new Scene(controller.getRoot(), 1200, 800); // puoi regolare le dimensioni se necessario
        mainStage.setScene(flightScene);
        activeScene = flightScene;
        activeController = controller;
        return controller;
    }

    /**
     * Switches to the end game scene showing final scores.
     *
     * @param gui the GUI instance
     * @param finalScores map of player scores
     */
    public static void switchToEndGameScene(Gui gui, Map<String, Double> finalScores) {
        Scene endScene = View.GuiRunner.GUI.scene.EndGameSceneBuilder.createEndGameScene(mainStage, finalScores);
        mainStage.setScene(endScene);
    }

    /**
     * Displays a popup scene from a given FXML file.
     *
     * @param scene the path to the FXML file for the popup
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
