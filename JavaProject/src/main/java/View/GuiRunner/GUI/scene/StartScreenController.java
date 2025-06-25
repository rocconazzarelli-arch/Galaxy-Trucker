package View.GuiRunner.GUI.scene;

import View.GuiRunner.GUI.Gui;
import View.GuiRunner.GUI.SceneController;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import observer.ViewObservable;

public class StartScreenController extends ViewObservable implements GenericSceneController {

    private Gui gui;

    public void setGui(Gui gui) {
        this.gui = gui;
    }


    @FXML
    private Button playButton;

    @FXML
    private Button exitButton;

    @FXML
    private void onPlayButtonClick(ActionEvent event) {
        System.out.println("▶ Play clicked → cambio scena...");
        SceneController.changeRootPane(observers, event, "Insert_Nickname1.fxml");
    }

    @FXML
    private void onExitButtonClick(ActionEvent event) {
        System.out.println("⛔ Exit clicked → chiusura app.");
        Platform.exit();
        System.exit(0);
    }
}


