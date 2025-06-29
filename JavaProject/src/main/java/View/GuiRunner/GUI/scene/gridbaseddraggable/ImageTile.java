package View.GuiRunner.GUI.scene.gridbaseddraggable;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * A visual tile component with logic to track position, rotation, and reveal state.
 * Initially displays the back image and can be revealed or rotated as needed.
 */
public class ImageTile extends ImageView {
    private final String imagePath;
    private boolean revealed = false;
    private int row;
    private int col;
    private int numberOfRotation;

    private static final Image BACK_IMAGE = new Image(
            ImageTile.class.getResource("/Images/Polytechnic/tiles/GT-new_tiles_16_for web157.jpg").toExternalForm()
    );

    /**
     * Creates a tile with the given front image path.
     *
     * @param imagePath path to the tile's front image
     */
    public ImageTile(String imagePath) {
        super(BACK_IMAGE);
        this.imagePath = imagePath;
        this.row = -1;
        this.col = -1;
        this.numberOfRotation = 0;
    }

    /**
     * Gets the row of the tile on the grid.
     *
     * @return the row index
     */
    public int getRow() {
        return row;
    }

    /**
     * Sets the row of the tile on the grid.
     *
     * @param row the row index to assign
     */
    public void setRow(int row) {
        this.row = row;
    }

    /**
     * Gets the column of the tile on the grid.
     *
     * @return the column index
     */
    public int getCol() {
        return col;
    }

    /**
     * Sets the column of the tile on the grid.
     *
     * @param col the column index to assign
     */
    public void setCol(int col) {
        this.col = col;
    }

    /**
     * Gets the number of 90-degree clockwise rotations applied to the tile.
     *
     * @return number of rotations (0–3)
     */
    public int getNumberOfRotation() {
        return numberOfRotation;
    }

    /**
     * Increments the rotation count by 1 (90 degrees).
     */
    public void add1Rotation() {
        this.numberOfRotation = numberOfRotation + 1;
    }


    /**
     * Returns the image path of the tile's front side.
     *
     * @return the image path
     */
    public String getImagePath() {
        return imagePath;
    }

    /**
     * Reveals the front image of the tile if not already revealed.
     */
    public void reveal() {
        if (!revealed) {
            this.setImage(new Image(ImageTile.class.getResource(imagePath).toExternalForm()));
            this.revealed = true;
        }
    }
}

