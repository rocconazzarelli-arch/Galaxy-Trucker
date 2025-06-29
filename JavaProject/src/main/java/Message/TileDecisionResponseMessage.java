package Message;


/**
 * This message represents the player's response after drawing a tile during the build phase.
 * It includes the decision taken (e.g., keep, reserve, discard) and the identifier of the tile.
 */
public class TileDecisionResponseMessage extends Message {

    /** The decision made by the player regarding the drawn tile. */
    private TileDecisionType decision;

    /** The identifier of the tile the decision refers to. */
    private String tile;

    /**
     * Creates a new message containing the player's decision about a specific tile.
     *
     * @param sender the nickname of the player who made the decision
     * @param decision the type of decision made (e.g., PLACE, RESERVE, DISCARD)
     * @param tile the ID or filename of the tile the decision applies to
     */
    public TileDecisionResponseMessage(String sender, TileDecisionType decision, String tile) {
        super(sender, MessageType.TILE_DECISION);
        this.decision = decision;
        this.tile = tile;
    }

    /**
     * Returns the decision made by the player.
     *
     * @return the selected decision type
     */
    public TileDecisionType getDecision() {
        return decision;
    }

    /**
     * Returns the identifier of the tile involved in the decision.
     *
     * @return the tile's ID or filename
     */
    public String getTile() {
        return tile;
    }
}

