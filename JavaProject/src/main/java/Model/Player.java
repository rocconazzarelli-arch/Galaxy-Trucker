package Model;

import Message.GenericConfirmationMessage;

import java.io.Serializable;

/**
 * Represents a player in the game.
 * <p>
 * Each player has a nickname, color, score, personal board for building their ship,
 * a rocket used during the flight phase, and state flags such as whether they completed the ship.
 */
public class Player implements Serializable {

    // Player's nickname (used for identification in the game)
    private String nickname;

    // Total score accumulated by the player
    private double score;

    // Player's color (e.g., RED, BLUE, GREEN, YELLOW)
    private String color;

    // The personal board where the player builds their ship
    private PlayerBoard myBoard;

    // The rocket associated with this player, used during the flight phase
    private Rocket myRocket;

    // The tile currently held in hand by the player during the building phase
    private Tile tileInHand;

    // Whether the player has finished building their ship
    private boolean hasCompletedAssembly;


    /**
     * Creates a new player with the specified attributes.
     *
     * @param nickname the player's name
     * @param score the starting score (usually 0)
     * @param color the player's color
     * @param myBoard the player's personal ship board
     * @param myRocket the rocket associated with this player
     */
    public Player(String nickname, Double score, String color, PlayerBoard myBoard, Rocket myRocket) {
        this.nickname = nickname;
        this.score = 0;
        this.color = color;
        this.myBoard = myBoard;
        this.myRocket = myRocket;
        this.hasCompletedAssembly = false;
    }

    /**
     * Sets the rocket for this player.
     */
    public void setMyRocket(Rocket rocket)
    {
        this.myRocket = rocket;
    }

    /**
     * Returns the player's nickname.
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * Returns the player's current score.
     */
    public double getScore() {
        return score;
    }

    /**
     * Adds the given amount of points to the player's score.
     *
     * @param score the points to add
     */
    public void addScore(int score) {
        this.score = this.score + score;
        System.out.println("Punteggio aggiornato per "+ getNickname() +": " + this.score);
        this.getMyBoard().getController().update(new GenericConfirmationMessage(this.getNickname(), true,"Punteggio aggiornato per "+ getNickname() +": " + this.score));
    }

    /**
     * Returns the color assigned to the player.
     */
    public String getColor() {
        return color;
    }

    /**
     * Returns the player's personal board.
     */
    public PlayerBoard getMyBoard() {
        return myBoard;
    }

    /**
     * Returns the rocket associated with this player
     */
    public Rocket getMyRocket() {
        return myRocket;
    }

    /**
     * Sets the personal board for this player.
     */
    public void setMyBoard(PlayerBoard myBoard) {
        this.myBoard = myBoard;
    }

    /**
     * Returns the tile currently held in the player's hand.
     */
    public Tile getTileInHand() {
        return tileInHand;
    }

    /**
     * Sets the tile that the player is currently holding in hand.
     */
    public void setTileInHand(Tile tile) {
        this.tileInHand = tile;
    }


    /**
     * Checks whether the player has completed their ship during the building phase.
     */
    public boolean hasCompletedAssembly() {
        return hasCompletedAssembly;
    }

    /**
     * Sets the player's build completion status.
     *
     * @param hasCompletedAssembly true if the ship is complete, false otherwise
     */
    public void setHasCompletedAssembly(boolean hasCompletedAssembly) {
        this.hasCompletedAssembly = hasCompletedAssembly;
    }
}
