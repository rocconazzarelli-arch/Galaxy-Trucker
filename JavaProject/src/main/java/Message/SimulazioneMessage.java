package Message;

import Controller.*;
import Model.Tile;

import java.io.Serializable;
import java.util.List;

public class SimulazioneMessage extends Message implements Serializable {

    public SimulazioneMessage(String sender) {
        super(sender, MessageType.SIMULAZIONE);
    }

}
