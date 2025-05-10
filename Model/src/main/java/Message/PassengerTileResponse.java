
package Message;

import Model.*;

public class PassengerTileResponse extends Message{

    private final int tile;

    public PassengerTileResponse(String sender, int tile) {
        super(sender, MessageType.RESPONSE);
        this.tile = tile;
    }

    public int getAnswer() {
        return this.tile;
    }
}
