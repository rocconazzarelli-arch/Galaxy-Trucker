package View.GuiRunner.GUI.scene.gridbaseddraggable;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class Tile extends ImageView {
    private final String imagePath;
    private final String id;
    private boolean frozen = false;
    private boolean revealed = false;

    private static final Image BACK_IMAGE = new Image(Tile.class.getResource("/Images/Polytechnic/tiles/GT-new_tiles_16_for web157.jpg").toExternalForm());

    public Tile(String imagePath) {
        super(BACK_IMAGE);  // mostra retro inizialmente
        this.imagePath = imagePath;
        this.id = extractIdFromPath(imagePath);
        setFitWidth(90);
        setFitHeight(90);

        setOnMouseClicked(e -> {
            if (frozen) return;

            if (!revealed) {
                reveal();
            } else {
                // eventualmente qui potresti ruotare
                rotateTile();
            }
        });
    }

    private String extractIdFromPath(String path) {
        String fileName = path.substring(path.lastIndexOf('/') + 1);
        return fileName.substring(0, fileName.lastIndexOf('.'));
    }

    private void rotateTile() {
        setRotate((getRotate() + 90) % 360);
    }

    public void freeze() {
        this.frozen = true;
    }

    public void reveal() {
        setImage(new Image(Tile.class.getResource(imagePath).toExternalForm()));
        this.revealed = true;
    }

    public boolean isRevealed() {
        return revealed;
    }

    public boolean isFrozen() {
        return frozen;
    }

}





