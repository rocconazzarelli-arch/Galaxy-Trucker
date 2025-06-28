package View.GuiRunner.GUI.scene.gridbaseddraggable;

import Model.Tile;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class ImageTile extends ImageView {
//    private final Tile logicTile;
    private final String imagePath;
    private boolean revealed = false;
    private int row;
    private int col;
    private int numberOfRotation;

    private static final Image BACK_IMAGE = new Image(
            ImageTile.class.getResource("/Images/Polytechnic/tiles/GT-new_tiles_16_for web157.jpg").toExternalForm()
    );

    public ImageTile(String imagePath) {
        super(BACK_IMAGE); // Mostra retro inizialmente
        this.imagePath = imagePath;
        this.row = -1;
        this.col = -1;
        this.numberOfRotation = 0;
    }

    public int getRow() {
        return row;
    }
    public void setRow(int row) {
        this.row = row;
    }
    public int getCol() {
        return col;
    }
    public void setCol(int col) {
        this.col = col;
    }
    public int getNumberOfRotation() {
        return numberOfRotation;
    }
    public void setNumberOfRotation(int numberOfRotation) {
        this.numberOfRotation = numberOfRotation;
    }
    public void add1Rotation() {
        this.numberOfRotation = numberOfRotation+1;
    }

//    public Tile getLogicTile() {
//        return logicTile;
//    }
    public String getImagePath() {
        return imagePath;
    }

//    public void rotateTile() {
//        this.logicTile.rotate(); // ruota logica
//        this.setRotate((this.getRotate() + 90) % 360); // ruota immagine
//        this.getLogicTile().getConnectors();
//    }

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

