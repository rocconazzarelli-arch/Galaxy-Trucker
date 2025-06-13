package View.GuiRunner.GUI.scene;

import Model.Card;
import View.GuiRunner.GUI.PopUpManager;
import javafx.fxml.FXML;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.function.Consumer;

public class FlightSceneController {

    @FXML private AnchorPane flightRoot;
    private Pane[] rocketSlots = new Pane[24];
    @FXML private ImageView cardImageView;

    public void initialize() {
        for (int i = 0; i < 24; i++) {
            rocketSlots[i] = (Pane) flightRoot.lookup("#slot" + i);
        }
    }

    public void updateRocketPositions(String[] pathArray) {
        for (int i = 0; i < pathArray.length; i++) {
            Pane slot = rocketSlots[i];
            slot.getChildren().clear(); // Svuota il pane

            if (pathArray[i] != null) {
                String color = pathArray[i]; // Es: "RED"
                Image rocketImage = new Image(getClass().getResourceAsStream("/images/rocket_" + color.toLowerCase() + ".png"));
                ImageView rocket = new ImageView(rocketImage);
                rocket.setFitWidth(28);
                rocket.setFitHeight(28);
                slot.getChildren().add(rocket);
            }
        }
    }

    public void showCard(Card card) {
        try {
            Image image = new Image(getClass().getResourceAsStream(card.getImagePath()));
            cardImageView.setImage(image);
        } catch (Exception e) {
            System.err.println("Error while loading the card: " + e.getMessage());
        }
    }

    public void askYesNoQuestion(String question, Consumer<Boolean> callback) {
        PopUpManager.showYesNo(question, callback);
    }
}

