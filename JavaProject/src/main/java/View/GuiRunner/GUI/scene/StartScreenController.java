package View.GuiRunner.GUI.scene;

import View.GuiRunner.GUI.Gui;
import View.GuiRunner.GUI.SceneController;
import View.GuiRunner.GUI.scene.gridbaseddraggable.GameSceneBuilder;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import observer.ViewObservable;

public class StartScreenController extends ViewObservable implements GenericSceneController {

    private Gui gui;

    public void setGui(Gui gui) {
        this.gui = gui;
    }

    public Scene createScene() {
        // Immagine di sfondo
        ImageView backgroundImage = new ImageView(new Image(StartScreenController.class.getResource("/Images/start_screen.PNG").toExternalForm()));
        backgroundImage.setFitWidth(1477);
        backgroundImage.setFitHeight(930);

        // Contenitore ancorato
        AnchorPane anchorPane = new AnchorPane();
        anchorPane.setPrefSize(1280, 888);

        // Bottone Play
        Button playButton = new Button("Play");
        playButton.setLayoutX(40);
        playButton.setLayoutY(640);
        playButton.setPrefSize(120, 45);
        playButton.setStyle("-fx-background-color: D30085; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 10;");
        playButton.setTooltip(new Tooltip("Start the game"));
        playButton.setOnAction(this::onPlayButtonClick);

        // Bottone Exit
        Button exitButton = new Button("Exit");
        exitButton.setLayoutX(180);
        exitButton.setLayoutY(640);
        exitButton.setPrefSize(120, 45);
        exitButton.setStyle("-fx-background-color: B2A48F; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 10;");
        exitButton.setTooltip(new Tooltip("Exit the game"));
        exitButton.setOnAction(this::onExitButtonClick);

        // Aggiunta bottoni al pannello
        anchorPane.getChildren().addAll(playButton, exitButton);

        // StackPane con immagine e bottoni sovrapposti
        StackPane root = new StackPane();
        root.getChildren().addAll(backgroundImage, anchorPane);

        return new Scene(root, 1280, 888); // puoi cambiare le dimensioni se necessario
    }

    private void onPlayButtonClick(ActionEvent event) {
        System.out.println("▶ Play clicked → cambio scena...");
        // Creo controller scena nickname
        InsertNicknameSceneController controller = new InsertNicknameSceneController();

        // passo la Gui se serve
        controller.setGui(gui);

        // passo gli observer
        controller.addAllObservers(observers);

        // Creo la nuova scena
        Scene nextScene = controller.createScene();

        // Cambio scena usando lo Stage principale
        SceneController.getMainStage().setScene(nextScene);
    }

    private void onExitButtonClick(ActionEvent event) {
        System.out.println("⛔ Exit clicked → chiusura app.");
        Platform.exit();
        System.exit(0);
    }
}

