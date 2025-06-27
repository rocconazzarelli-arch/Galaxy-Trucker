package Message;

import Model.Player;
import Model.Tile;

import java.io.Serializable;
import java.util.List;

public class StartBuildPhaseMessage extends Message implements Serializable {
    private final int hourglassTime;
    private final int maxFlips;
    private  List<Tile> faceDownTiles;
    private  List<Player> playerArray;

    public StartBuildPhaseMessage(String sender, int hourglassTime, int maxFlips, List<Tile> faceDownTiles, List<Player> playerArray) {
        super(sender, MessageType.START_BUILD_PHASE);
        this.hourglassTime = hourglassTime;
        this.maxFlips = maxFlips;
        this.faceDownTiles = faceDownTiles;
        this.playerArray = playerArray;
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
    public List<Player> getPlayerArray() {
        return playerArray;
    }



}
