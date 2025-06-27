package View.GuiRunner.GUI;

import Model.Card;
import Model.Deck;
import Model.Player;
import Model.Tile;
import View.GuiRunner.GUI.scene.FlightSceneController;
import View.GuiRunner.GUI.scene.GenericSceneController;
import View.GuiRunner.GUI.scene.InsertNicknameSceneController;
import View.GuiRunner.GUI.scene.PopUpSceneController;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import observer.ViewObservable;
import observer.ViewObserver;

import java.io.IOException;
import java.util.List;

/**
 * Main controller for the GUI scenes.
 */
public class SceneController extends ViewObservable {

    private static Scene activeScene;
    private static GenericSceneController activeController;
    private static Stage mainStage;
    private static Gui gui;  // AGGIUNTO: riferimento globale alla GUI

    public static void setMainStage(Stage stage) {
        mainStage = stage;
    }
    public static Stage getMainStage() {
        return mainStage;
    }

//    public static void setGui(Gui guiInstance) {
//        gui = guiInstance;
//    }

    public static Scene getActiveScene() {
        return activeScene;
    }

    public static GenericSceneController getActiveController() {
        return activeController;
    }


    public static void switchToBuildScene(Gui gui, List<String> faceDownTiles, List<Player> playerArray) {
        Scene buildScene = View.GuiRunner.GUI.scene.gridbaseddraggable.GameSceneBuilder.createMultiplayerScene(mainStage, gui, faceDownTiles, playerArray);
        mainStage.setScene(buildScene);
    }

    public static FlightSceneController switchToFlightScene(Gui gui, List<Player> playerArray) {
        FlightSceneController controller = new FlightSceneController(mainStage, gui, playerArray);
        Scene flightScene = new Scene(controller.getRoot(), 1200, 800); // puoi regolare le dimensioni se necessario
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

    public static void switchToEndGameScene(Gui gui, List<Player> players) {
        Scene endScene = View.GuiRunner.GUI.scene.EndGameSceneBuilder.createEndGameScene(mainStage, players);
        mainStage.setScene(endScene);
    }

    public static void switchToNicknameScene(Gui gui) {

    }



    public static <P> P changeRootPane(List<ViewObserver> observerList, Scene scene, String fxml) {
        P controller;

        try {
            FXMLLoader loader = new FXMLLoader(SceneController.class.getResource("/fxml/" + fxml));
            Parent root = loader.load();

            controller = loader.getController();
            ((ViewObservable) controller).addAllObservers(observerList);

            // AGGIUNTO: set della gui nel controller, se compatibile
            if (controller instanceof GenericSceneController genericSceneController) {
                genericSceneController.setGui(gui);
            }

            activeController = (GenericSceneController) controller;
            activeScene = scene;
            activeScene.setRoot(root);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return controller;
    }

    /**
     * when called change the scene
     * @param observerList is the list of the observers
     * @param event is the event that caused the scene change
     * @param fxml is the path to the FXML library.
     * @return the updated root panel.
     */
    public static <P> P changeRootPane(List<ViewObserver> observerList, Event event, String fxml){
        Scene scene = ((Node) event.getSource()).getScene();
        return changeRootPane(observerList, scene, fxml);
    }

    /**
     * When called change the scene
     * @param observerList is the list of the observers
     * @param fxml is the path to the FXML library.
     * @return the updated root panel.
     */
    public static <P> P changeRootPane(List<ViewObserver> observerList, String fxml){
        return changeRootPane(observerList,activeScene,fxml);
    }

    /**
     * when called change the scene
     * @param controller is the gui controller
     * @param scene is the scene that replace the current scene
     * @param fxml is the path to the FXML library.
     */

    public static void changeRootPane(GenericSceneController controller, Scene scene, String fxml){
        try{
            FXMLLoader loader = new FXMLLoader(SceneController.class.getResource("/fxml/" + fxml));
            loader.setController(controller);

            activeController = controller;
            Parent root = loader.load();

            activeScene = scene;
            activeScene.setRoot(root);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    public static void changeRootPane(GenericSceneController controller, Event event, String fxml){
        Scene scene = ((Node) event.getSource()).getScene();
        changeRootPane(controller, scene, fxml);
    }


    /**
     * when called change the scene
     * @param controller is the gui controller
     * @param fxml is the path to the FXML library.
     */

    public static void changeRootPane(GenericSceneController controller, String fxml){
        changeRootPane(controller, activeScene,fxml);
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
