package Message;

public class StartBuildPhaseMessage extends Message {
    private final int hourglassTime;
    private final int maxFlips;

    public StartBuildPhaseMessage(String sender, int hourglassTime, int maxFlips) {
        super(sender, MessageType.START_BUILD_PHASE);
        this.hourglassTime = hourglassTime;
        this.maxFlips = maxFlips;
    }

    public int getHourglassTime() {
        return hourglassTime;
    }

    public int getMaxFlips() {
        return maxFlips;
    }




}
