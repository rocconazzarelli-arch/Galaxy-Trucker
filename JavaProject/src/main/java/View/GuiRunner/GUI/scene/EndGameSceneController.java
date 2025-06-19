package View.GuiRunner.GUI.scene;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

import Model.*;
import Controller.*;
import observer.ViewObservable;

public class EndGameSceneController extends ViewObservable implements GenericSceneController{

    @FXML
    private VBox scoreBox;

    @FXML
    private Label firstLabel;
    @FXML
    private Label secondLabel;
    @FXML
    private Label thirdLabel;
    @FXML
    private Label fourthLabel;

    public void setFinalResults(List<Player> allPlayers, List<Player> eliminatedPlayers) {
        // Reset text delle label
        firstLabel.setText("");
        secondLabel.setText("");
        thirdLabel.setText("");
        fourthLabel.setText("");
        List<Label> labels = List.of(firstLabel, secondLabel, thirdLabel, fourthLabel);


        // Printing the scoreBoard
        for (int i = 0; i < Math.min(allPlayers.size(), 4); i++) {
            Player p = allPlayers.get(i);
            String text = (i + 1) + "° - " + p.getNickname() + ": " + p.getScore() + " points";
            if (eliminatedPlayers.contains(p)) {
                text += " (eliminated)";
            }
            labels.get(i).setText(text);
        }
    }
}
