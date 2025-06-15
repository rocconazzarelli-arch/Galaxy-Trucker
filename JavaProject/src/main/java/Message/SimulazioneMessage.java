package Message;

import Controller.*;
import Model.Tile;

import java.util.List;

public class SimulazioneMessage extends Message{

    public SimulazioneMessage(String sender) {
        super(sender, MessageType.SIMULAZIONE);
    }

}
