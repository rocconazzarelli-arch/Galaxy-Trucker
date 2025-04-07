import java.util.Collections;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

/**
 * This class represents the game. It will contain the main components for the game, such as:
 * <ul>
 *     <li>A {@link PlayerBoard board};</li>
 *     <li>An {@link ArrayList} of {@link Player players};</li>
 *     <li>The {@link Deck deck} of object cards;</li>
 * </ul>
 */

public class Game {
    // Attributes

    private int clessidraRound;
    private GameState gameState;
    public static int MAX_PLAYERS = 4;
    private int chosenPlayersNumber = 1;
    private final ArrayList<Player> players;
    private Player playerInTurn;
    private Deck deckGame;
    private final Gameboard gameBoard;
    private final HashMap<CommonObjective, ArrayList<Integer>> commonObjectivesPoints;
    //private final ArrayList<ChatMessage> chatLog = new ArrayList<>();

    // Constructor
    public Game(int numPlayers, Deck deckGame, Gameboard gameBoard) {
        this.players = new ArrayList<>();
        this.deckGame = deckGame;
        this.gameBoard = gameBoard;
        this.commonObjectivesPoints = new HashMap<>(2);
    }

    // Method for the deck initiation
    public Deck setDeck() {
        this.deckGame = new Deck();
        deckGame.shuffleMainDeck();
        System.out.println("Deck created");
        return deckGame;

    }

    // Method to get Player
    public Rocket[] getPlayers() {
        return gameBoard.getRocketArray();
    }


    /**
     * Getter method to return the common objectives for this game.
     * @return the map of common objectives and relative available points.
     */
    public HashMap<CommonObjective, ArrayList<Integer>> getCommonObjectives() {
        return commonObjectivesPoints;
    }

    /**
     * This method checks if the number of players is within the permitted bounds.
     * @param chosenMaxPlayers is the number of players chose by the first player.
     * @return {@code true} if the number is within the bounds, {@code false} otherwise.
     */
    public boolean isInBounds(int chosenMaxPlayers){
        return chosenMaxPlayers >= 2 && chosenMaxPlayers <= 4;
    }


    /**
     * This method will set the maximum number of players in this game.
     * @param chosenMaxPlayers is the number of players allowed in this game.
     */
    public void setMaxPlayers(int chosenMaxPlayers) {
        this.chosenPlayersNumber = chosenMaxPlayers;
    }

    /**
     * Getter method that returns this game's max players.
     * @return the number of players allowed in this game.
     */
    public int getMaxPlayers(){
        return this.chosenPlayersNumber;
    }

    /**
     * This method sets the first player of the game.
     */
    public void setFirstPlayer(){
        players.get(0).setAsFirst();
    }

    /**
     * This method returns the first player of the game.
     * @return the first {@link Player player} of the game.
     */
    public Player getFirstPlayer() {
        Player firstPlayer = null;
        for (Player player: players){
            if(player.isFirstPlayer()){
                firstPlayer = player;
                break;
            }
        }
        return firstPlayer;
    }

    /**
     * Setter method for the state of the game.
     * @param gameState is the new state of the game.
     */
    public void setGameState(GameState gameState){
        this.gameState = gameState;
    }

    /**
     * Getter method that returns the state of the game.
     * @return the current state of this game.
     */
    public GameState getGameState(){
        return this.gameState;
    }

    /**
     * Getter method that returns the player currently in turn.
     * @return the {@link Player player} that is in turn.
     */
    public Player getPlayerInTurn() {
        return playerInTurn;
    }

    /**
     * Setter method that changes the player in turn.
     * @param playerInTurn is the new player in turn.
     */
    public void setPlayerInTurn(Player playerInTurn) {
        this.playerInTurn = playerInTurn;
    }

    /**
     * Getter method that will return the maximum number of player for this game.
     * @return will return the maximum number of players for this game.
     */
    public int numOfPlayers(){
        return chosenPlayersNumber;
    }

    /**
     * Getter method that returns this board.
     * @return will return the board of this game.
     */
    public Gameboard getBoard() {
        return this.gameBoard;
    }

    /**
     *Returns the player who has to play next
     * @return the next player in the game
     */
    public Player getNextPlayer() {
        int currPlayerIndex = -1;

        // Iterate over the rocketArray to find the index of the current player
        Rocket[] rocketArray = gameBoard.getRocketArray();
        for (int i = 0; i < rocketArray.length; i++) {
            if (rocketArray[i].getRocketPlayer().equals(playerInTurn)) {
                currPlayerIndex = i;
                break;
            }
        }

        // If we didn't find the player (currPlayerIndex == -1), handle the error
        if (currPlayerIndex == -1) {
            throw new IllegalStateException("Current player not found in rocketArray");
        }

        // Return the next player in the array, wrapping around to the start
        return rocketArray[(currPlayerIndex + 1) % rocketArray.length].getRocketPlayer();
    }

    /**
     *Setter of the playerInTurn with the player who has to play next
     */
    public void setNextPlayer(){
        this.playerInTurn = getNextPlayer();
        //notifyObserver(new NextTurnMessage());
    }
}