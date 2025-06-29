package View.GuiRunner.GUI.scene.gridbaseddraggable;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * A visual tile component for the GUI that can be revealed and rotated.
 * Initially shows the back image; clicking reveals it, clicking again rotates it.
 */
public class GuiTile extends ImageView {
    private final String imagePath;
    private final String id;
    private boolean frozen = false;
    private boolean revealed = false;


    private static final Image BACK_IMAGE = new Image(GuiTile.class.getResource("/Images/Polytechnic/tiles/GT-new_tiles_16_for web157.jpg").toExternalForm());

    /**
     * Constructs a new hidden tile with the given image path.
     *
     * @param imagePath the path to the front image of the tile
     */
    public GuiTile(String imagePath) {
        super(BACK_IMAGE);
        this.imagePath = imagePath;
        this.id = extractIdFromPath(imagePath);
        setFitWidth(90);
        setFitHeight(90);

        setOnMouseClicked(e -> {
            if (frozen) return;

            if (!revealed) {
                reveal();
            } else {
                rotateTile();
            }
        });
    }

    /**
     * Extracts the ID from the image path (filename without extension).
     *
     * @param path the full image path
     * @return the extracted ID
     */
    private String extractIdFromPath(String path) {
        String fileName = path.substring(path.lastIndexOf('/') + 1);
        return fileName.substring(0, fileName.lastIndexOf('.'));
    }

    /**
     * Rotates the tile 90 degrees clockwise.
     */
    void rotateTile() {
        setRotate((getRotate() + 90) % 360);
    }

    /**
     * Reveals the front image of the tile.
     */
    public void reveal() {
        setImage(new Image(GuiTile.class.getResource(imagePath).toExternalForm()));
        this.revealed = true;
    }

}





