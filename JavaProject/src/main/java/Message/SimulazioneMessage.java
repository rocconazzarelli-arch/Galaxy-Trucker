package Message;
import java.io.Serializable;

/**
 * This message is used to indicate whether the current game session
 * is a simulation (learning flight) or a real competitive match.
 * It is sent during the setup phase to inform the server
 * or other clients about the chosen mode.
 */
public class SimulazioneMessage extends Message implements Serializable {

    /** Flag indicating whether the flight is a learning (trial) flight. */
    private final boolean isLearningFlight;

    /**
     * Constructs a message specifying the type of flight (learning or real).
     *
     * @param sender the nickname of the player initiating the message
     * @param isLearningFlight true if this is a learning flight; false for a real game
     */
    public SimulazioneMessage(String sender, boolean isLearningFlight) {
        super(sender, MessageType.SIMULAZIONE);
        this.isLearningFlight = isLearningFlight;
    }

    /**
     * Returns whether this message refers to a learning flight.
     *
     * @return true if it's a learning (trial) flight, false otherwise
     */
    public boolean getBoolean() {
        return isLearningFlight;
    }
}

