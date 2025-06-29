package Model;

import java.io.Serializable;

/**
 * Data holder for a tile's image and rotation state.
 * Used to track which tile and how many times it has been rotated.
 */
public class TileInfo implements Serializable {
    private final String imageId;
    private final int rotations;

    /**
     * Constructs a new TileInfo.
     *
     * @param imageId   the image filename representing the tile
     * @param rotations number of 90-degree clockwise rotations applied
     */
    public TileInfo(String imageId, int rotations) {
        this.imageId = imageId;
        this.rotations = rotations;
    }

    /**
     * @return the tile's image filename
     */
    public String getImageId() {
        return imageId;
    }

    /**
     * @return the number of clockwise 90° rotations
     */
    public int getRotations() {
        return rotations;
    }
}
