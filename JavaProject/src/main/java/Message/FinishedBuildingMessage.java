package Message;

public class FinishedBuildingMessage extends Message{
    public FinishedBuildingMessage(String sender){
        super (sender, MessageType.FINISHED_BUILDING);
    }
}
