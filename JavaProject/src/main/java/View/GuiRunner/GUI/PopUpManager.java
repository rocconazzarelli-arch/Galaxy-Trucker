package View.GuiRunner.GUI;

import Model.Card;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.util.Duration;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class PopUpManager {


    /**
     * Mostra un pop-up con domanda Sì/No e restituisce il risultato tramite callback.
     * @param options la domanda da mostrare
     * @param callback funzione da eseguire con true (Yes) o false (No)
     */
    public static void showChoicePopup(String title, String message, List<Integer> options, Consumer<Integer> callback) {
        if (options == null || options.isEmpty()) {
            System.err.println("⚠️ Lista opzioni vuota, popup non mostrato.");
            return;
        }
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle(title);

        Label label = new Label(message);
        ComboBox<Integer> comboBox = new ComboBox<>();
        comboBox.getItems().addAll(options);
        comboBox.setValue(options.get(0)); // valore di default

        Button confirmButton = new Button("Confirm");
        confirmButton.setOnAction(e -> {
            callback.accept(comboBox.getValue());
            popup.close();
        });

        VBox layout = new VBox(10, label, comboBox, confirmButton);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");

        popup.setScene(new Scene(layout, 300, 150));
        popup.showAndWait();
    }

    public static void showYesNo(String question, Consumer<Boolean> callback) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("Decision");

        Label label = new Label(question);
        Button yesButton = new Button("Yes");
        Button noButton = new Button("No");

        yesButton.setOnAction(e -> {
            callback.accept(true);
            popup.close();
        });

        noButton.setOnAction(e -> {
            callback.accept(false);
            popup.close();
        });

        VBox layout = new VBox(10);
        layout.getChildren().addAll(label, yesButton, noButton);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");

        popup.setScene(new Scene(layout, 300, 150));
        popup.showAndWait();
    }

    public static void showDrawCardPopup(String nickname, Consumer<String> callback) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("Draw a Card");

        Label label = new Label(nickname + ", press the button to draw a card.");
        Button drawButton = new Button("Draw Card");

        drawButton.setOnAction(e -> {
            callback.accept(nickname); // ritorna il nickname per creare il messaggio
            popup.close();
        });

        VBox layout = new VBox(10);
        layout.getChildren().addAll(label, drawButton);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");

        popup.setScene(new Scene(layout));
        popup.showAndWait();
    }

    public static void showRowColPopup(String title, String message, BiConsumer<Integer, Integer> callback) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle(title);

        Label label = new Label(message);
        TextField rowField = new TextField();
        rowField.setPromptText("Row (5–9)");
        TextField colField = new TextField();
        colField.setPromptText("Col (4–10)");

        Button confirm = new Button("Confirm");
        confirm.setOnAction(e -> {
            try {
                int row = Integer.parseInt(rowField.getText());
                int col = Integer.parseInt(colField.getText());
                if (row >= 5 && row <= 9 && col >= 4 && col <= 10) {
                    callback.accept(row, col);
                    popup.close();
                } else {
                    label.setText("⚠️ Row must be 5–9 and Column must be 4–10.");
                }
            } catch (NumberFormatException ex) {
                label.setText("⚠️ Invalid input. Please enter numbers.");
            }
        });

        VBox layout = new VBox(10, label, rowField, colField, confirm);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");
        popup.setScene(new Scene(layout));
        popup.showAndWait();
    }

    public static void showPlanetChoice(String title, String message, List<Integer> planetIds, Consumer<Integer> callback) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle(title);

        Label label = new Label(message);
        ComboBox<Integer> planetComboBox = new ComboBox<>();
        planetComboBox.getItems().addAll(planetIds);
        planetComboBox.setPromptText("Select a planet");

        Button confirm = new Button("Confirm");
        confirm.setOnAction(e -> {
            Integer selected = planetComboBox.getValue();
            if (selected != null) {
                callback.accept(selected);
                popup.close();
            } else {
                label.setText("⚠️ Please select a planet.");
            }
        });

        VBox layout = new VBox(10, label, planetComboBox, confirm);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");
        popup.setScene(new Scene(layout));
        popup.showAndWait();
    }

    public static void showCardPopup(Card card) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("Carta pescata");

        String imagePath = "/Images/Polytechnic/cards/" + card.getImagePath();
        ImageView cardImage = new ImageView(
                new Image(PopUpManager.class.getResource(imagePath).toExternalForm())
        );
        cardImage.setFitHeight(400);
        cardImage.setPreserveRatio(true);

        // Chiudi cliccando sulla carta
        cardImage.setOnMouseClicked(e -> popup.close());

        VBox layout = new VBox(cardImage);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: black; -fx-padding: 20;");

        Scene scene = new Scene(layout);
        popup.setScene(scene);
        popup.show();
    }


    public static void showTextPopup(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Messaggio");
        alert.setHeaderText(null); // oppure un titolo opzionale
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showTextInputPopup(String title, String message, String defaultValue, Consumer<String> callback) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle(title);

        Label label = new Label(message);
        TextField inputField = new TextField(defaultValue);

        Button confirm = new Button("Confirm");
        confirm.setOnAction(e -> {
            String input = inputField.getText().trim();
            if (!input.isEmpty()) {
                callback.accept(input);
                popup.close();
            } else {
                label.setText("⚠️ Inserisci un nome valido.");
            }
        });

        VBox layout = new VBox(10, label, inputField, confirm);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");
        popup.setScene(new Scene(layout));
        popup.showAndWait();
    }

    public static void showToast(Pane parent, String message, boolean isError) {
        Label toastLabel = new Label(message);
        toastLabel.setStyle(
                "-fx-background-color: " + (isError ? "#cc0000" : "#008000") + ";" +
                        "-fx-text-fill: white; " +
                        "-fx-padding: 8px; " +
                        "-fx-font-size: 14px; " +
                        "-fx-background-radius: 5px;"
        );

        toastLabel.setOpacity(0);
        StackPane.setAlignment(toastLabel, javafx.geometry.Pos.BOTTOM_CENTER);
        parent.getChildren().add(toastLabel);

        FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.5), toastLabel);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        PauseTransition pause = new PauseTransition(Duration.seconds(2));

        FadeTransition fadeOut = new FadeTransition(Duration.seconds(1), toastLabel);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);

        SequentialTransition seq = new SequentialTransition(fadeIn, pause, fadeOut);
        seq.setOnFinished(e -> parent.getChildren().remove(toastLabel));
        seq.play();
    }

}