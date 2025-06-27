package Message;

import Controller.*;
import Model.Tile;

import java.io.Serializable;
import java.util.List;

public class SimulazioneMessage extends Message implements Serializable {
    private final boolean isLearningFlight;

    public SimulazioneMessage(String sender, boolean isLearningFlight) {
        super(sender, MessageType.SIMULAZIONE);
        this.isLearningFlight = isLearningFlight;
    }

    public boolean getBoolean() {
        return isLearningFlight;
    }
}
