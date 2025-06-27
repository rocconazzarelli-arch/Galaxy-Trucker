package Message;

import Model.Player;
import Model.Tile;

import java.io.Serializable;
import java.util.List;

public class StartBuildPhaseMessage extends Message implements Serializable {
    private final int hourglassTime;
    private final int maxFlips;
    private List<String> faceDownTiles;
    private List<String> playerArray;
    private String color;

    public StartBuildPhaseMessage(String sender, int hourglassTime, int maxFlips, List<String> faceDownTiles, List<String> playerArray, String color) {
        super(sender, MessageType.START_BUILD_PHASE);
        this.hourglassTime = hourglassTime;
        this.maxFlips = maxFlips;
        this.faceDownTiles = faceDownTiles;
        this.playerArray = playerArray;
        this.color = color;
    }

    public int getHourglassTime() {
        return hourglassTime;
    }

    public int getMaxFlips() {
        return maxFlips;
    }

    public List<String> getFaceDownTiles() {
        return faceDownTiles;
    }
    public List<String> getPlayerArray() {
        return playerArray;
    }
    public String getColor() {
        return color;
    }



}
