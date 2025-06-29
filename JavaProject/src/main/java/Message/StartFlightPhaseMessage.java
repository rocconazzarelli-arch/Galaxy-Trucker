package Message;
import Model.TileInfo;
import java.util.List;
import java.util.Map;

/**
 * This message is sent to all players to signal the beginning of the flight phase.
 * It contains the complete state of all players' ships, statistics, the event path,
 * and whether the session is a learning flight.
 */
public class StartFlightPhaseMessage extends Message {

    /** The sequence of event card identifiers representing the path during the flight phase. */
    private String[] path;

    /** List of all players participating in the game, in flight order. */
    private List<String> players;

    /** A mapping from each player to their ship layout represented as a 2D grid of TileInfo objects. */
    private Map<String, TileInfo[][]> matrix;

    /** A mapping from each player to the number of batteries available on their ship. */
    private Map<String, Integer> batteries;

    /** A mapping from each player to the total cargo units stored on their ship. */
    private Map<String, Integer> cargo;

    /** A mapping from each player to the number of passengers on board. */
    private Map<String, Integer> passengers;

    /** A mapping from each player to the number of aliens on board. */
    private Map<String, Integer> aliens;

    /** A mapping from each player to their current score/points at the start of the flight. */
    private Map<String, Double> points;

    /** Indicates whether this session is a learning (trial) flight. */
    private boolean isLearningFlight;

    /**
     * Constructs a message to begin the flight phase with full ship state and game path.
     *
     * @param receiver the nickname of the player receiving this message
     * @param path the sequence of event card IDs to be processed during flight
     * @param players the list of players participating in flight
     * @param matrix the tile matrix for each player's ship
     * @param batteries number of batteries per player
     * @param cargo cargo units per player
     * @param passengers passenger count per player
     * @param aliens alien count per player
     * @param points starting points per player
     * @param isLearningFlight true if this is a non-competitive learning flight
     */
    public StartFlightPhaseMessage(String receiver,
                                   String[] path,
                                   List<String> players,
                                   Map<String, TileInfo[][]> matrix,
                                   Map<String, Integer> batteries,
                                   Map<String, Integer> cargo,
                                   Map<String, Integer> passengers,
                                   Map<String, Integer> aliens,
                                   Map<String, Double> points,
                                   boolean isLearningFlight) {
        super(receiver, MessageType.START_FLIGHT_PHASE);
        this.path = path;
        this.players = players;
        this.matrix = matrix;
        this.batteries = batteries;
        this.cargo = cargo;
        this.passengers = passengers;
        this.aliens = aliens;
        this.points = points;
        this.isLearningFlight = isLearningFlight;
    }

    /**
     * Returns the sequence of event card IDs for the flight.
     *
     * @return an array representing the event path
     */
    public String[] getPath() {
        return path;
    }

    /**
     * Returns the list of player nicknames participating in the flight.
     *
     * @return list of players
     */
    public List<String> getPlayers() {
        return players;
    }

    /**
     * Returns the ship layout for each player.
     *
     * @return a map from player nickname to a 2D grid of tile info
     */
    public Map<String, TileInfo[][]> getMatrix() {
        return matrix;
    }

    /**
     * Returns the number of batteries each player has.
     *
     * @return map of player nicknames to battery counts
     */
    public Map<String, Integer> getBatteries() {
        return batteries;
    }

    /**
     * Returns the cargo quantity for each player.
     *
     * @return map of player nicknames to cargo units
     */
    public Map<String, Integer> getCargo() {
        return cargo;
    }

    /**
     * Returns the number of passengers on each player's ship.
     *
     * @return map of player nicknames to passenger counts
     */
    public Map<String, Integer> getPassengers() {
        return passengers;
    }

    /**
     * Returns the number of aliens on board for each player.
     *
     * @return map of player nicknames to alien counts
     */
    public Map<String, Integer> getAliens() {
        return aliens;
    }

    /**
     * Returns the score (points) each player has at the start of flight.
     *
     * @return map of player nicknames to score values
     */
    public Map<String, Double> getPoints() {
        return points;
    }

    /**
     * Returns whether this flight is a learning (trial) session.
     *
     * @return true if this is a learning flight, false otherwise
     */
    public boolean isLearningFlight() {
        return isLearningFlight;
    }

    /**
     * Returns the nickname of the sender of this message.
     *
     * @return sender's nickname
     */
    @Override
    public String getSender() {
        return super.getSender();
    }
}

