package Model;

import java.io.Serializable;

public class TileInfo implements Serializable {
    private final String imageId;
    private final int rotations;

    public TileInfo(String imageId, int rotations) {
        this.imageId = imageId;
        this.rotations = rotations;
    }

    public String getImageId() {
        return imageId;
    }

    public int getRotations() {
        return rotations;
    }
}
