package Message;

import Model.Tile;

import java.util.List;

public class StartBuildPhaseMessage extends Message {
    private final int hourglassTime;
    private final int maxFlips;
    private List<Tile> faceDownTiles;

    public StartBuildPhaseMessage(String sender, int hourglassTime, int maxFlips, List<Tile> faceDownTiles) {
        super(sender, MessageType.START_BUILD_PHASE);
        this.hourglassTime = hourglassTime;
        this.maxFlips = maxFlips;
        this.faceDownTiles = faceDownTiles;
    }

    public int getHourglassTime() {
        return hourglassTime;
    }

    public int getMaxFlips() {
        return maxFlips;
    }

    public List<Tile> getFaceDownTiles() {
        return faceDownTiles;
    }



}
