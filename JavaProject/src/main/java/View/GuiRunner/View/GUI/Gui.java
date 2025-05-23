package View.GuiRunner.View.GUI;

import javafx.application.Platform;
import observer.ViewObservable;

public class Gui extends ViewObservable{
    private boolean is_my_turn = true;
    private boolean board_used;

    /**
     * Message to open insert nickname page.
     */
    public void askNickname() {
        Platform.runLater(() -> SceneController.changeRootPane(observers, "Insert_Nickname.fxml" ));

    }

}
