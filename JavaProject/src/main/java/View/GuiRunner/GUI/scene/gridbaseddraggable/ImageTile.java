package View.GuiRunner.GUI.scene.gridbaseddraggable;

import Model.Tile;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class ImageTile extends ImageView {
    private final Tile logicTile;
    private final String imagePath;
    private boolean revealed = false;

    private static final Image BACK_IMAGE = new Image(
            ImageTile.class.getResource("/Images/Polytechnic/tiles/GT-new_tiles_16_for web157.jpg").toExternalForm()
    );

    public ImageTile(Tile logicTile, String imagePath) {
        super(BACK_IMAGE); // Mostra retro inizialmente
        this.logicTile = logicTile;
        this.imagePath = imagePath;
    }

    public Tile getLogicTile() {
        return logicTile;
    }
    public String getImagePath() {
        return imagePath;
    }

    public void rotateTile() {
        this.logicTile.rotate(); // ruota logica
        this.setRotate((this.getRotate() + 90) % 360); // ruota immagine
        this.getLogicTile().getConnectors();
    }

    public void reveal() {
        if (!revealed) {
            this.setImage(new Image(ImageTile.class.getResource(imagePath).toExternalForm()));
            this.revealed = true;
        }
    }

    public boolean isRevealed() {
        return revealed;
    }
}

