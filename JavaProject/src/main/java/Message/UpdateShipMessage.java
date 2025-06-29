package Message;

import Model.TileInfo;

import java.util.List;
import java.util.Map;

/**
 * Message used to update the state of players' ships during the flight phase.
 */
public class UpdateShipMessage extends Message {

    /** List of player nicknames to update. */
    private final List<String> nickname;

    /** Map of player nicknames to their ship grid (2D tile layout). */
    private final Map<String, TileInfo[][]> shipGrid;

    /** Map of player nicknames to remaining battery count. */
    private final Map<String, Integer> batteries;

    /** Map of player nicknames to total cargo. */
    private final Map<String, Integer> cargo;

    /** Map of player nicknames to passenger count. */
    private final Map<String, Integer> passengers;

    /** Map of player nicknames to alien count. */
    private final Map<String, Integer> aliens;

    /** Map of player nicknames to current points. */
    private final Map<String, Double> points;

    /**
     * Creates a message to update ships and related stats during flight.
     *
     * @param sender who sends the update (usually server)
     * @param nickname list of players involved
     * @param shipGrid layout of each player's ship
     * @param batteries batteries remaining per player
     * @param cargo cargo count per player
     * @param passengers passengers per player
     * @param aliens aliens per player
     * @param points current points per player
     */
    public UpdateShipMessage(String sender,
                             List<String> nickname,
                             Map<String, TileInfo[][]> shipGrid,
                             Map<String, Integer> batteries,
                             Map<String, Integer> cargo,
                             Map<String, Integer> passengers,
                             Map<String, Integer> aliens,
                             Map<String, Double> points) {
        super(sender, MessageType.UPDATE_SHIP);
        this.nickname = nickname;
        this.shipGrid = shipGrid;
        this.batteries = batteries;
        this.cargo = cargo;
        this.passengers = passengers;
        this.aliens = aliens;
        this.points = points;
    }

    /**
     * Gets the list of affected players.
     *
     * @return list of nicknames
     */
    public List<String> getNickname() {
        return nickname;
    }

    /**
     * Gets the ship layout for each player.
     *
     * @return map of ship grids
     */
    public Map<String, TileInfo[][]> getShipGrid() {
        return shipGrid;
    }

    public Map<String, Integer> getBatteries() {
        return batteries;
    }

    public Map<String, Integer> getCargo() {
        return cargo;
    }

    public Map<String, Integer> getPassengers() {
        return passengers;
    }

    public Map<String, Integer> getAliens() {
        return aliens;
    }

    public Map<String, Double> getPoints() {
        return points;
    }
}




