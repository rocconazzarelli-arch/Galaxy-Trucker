package Model;

import java.util.*;

/**
 * This class represents the game. It will contain the main components for the game, such as:
 * <ul>
 *     <li>A {@link PlayerBoard board};</li>
 *     <li>An {@link ArrayList} of {@link Player players};</li>
 *     <li>The {@link Deck deck} of object cards;</li>
 * </ul>
 */

public class Game {
    private int clessidraRound;
    private GameState gameState;
    public static int MAX_PLAYERS = 4;
    private int chosenPlayersNumber = 1;
    private final ArrayList<Player> players;
    private Player playerInTurn;
    private Deck deckGame;
    private final Gameboard gameBoard;
    //private final ArrayList<ChatMessage> chatLog = new ArrayList<>();
    private List<Tile> faceDownTiles;
    private List<Tile> faceUpTiles;

    // Constructor
    public Game(int numPlayers, Deck deckGame, Gameboard gameBoard) {
        this.players = new ArrayList<>();
        this.deckGame = deckGame;
        this.gameBoard = gameBoard;
        this.faceDownTiles = new ArrayList<>();
        this.faceUpTiles = new ArrayList<>();
    }

    // Method for the deck initiation
    public Deck setDeck() {
        this.deckGame = new Deck();
        deckGame.shuffleMainDeck();
        System.out.println("Deck created");
        return deckGame;

    }

    //TILE
    //Methods that populates the face down list
    public void addAllTilesToFaceDown(List<Tile> tiles) {
        faceDownTiles.addAll(tiles);
    }
    // Ritorna e rimuove la prima tile coperta dal mazzo
    public Tile drawTileFromFaceDown() {
        if (!faceDownTiles.isEmpty()) {
            return faceDownTiles.remove(0); // pescata e rimossa
        }
        return null; // mazzo finito
    }
    // Aggiunge una tile a quelle a faccia in su (usata quando un giocatore rifiuta una tile)
    public void addToFaceUp(Tile tile) {
        if (tile != null) {
            faceUpTiles.add(tile);
        }
    }
    // Ritorna le tile attualmente visibili (scoperte)
    public List<Tile> getFaceUpTiles() {
        return faceUpTiles;
    }
    // Controlla se ci sono tile disponibili nel mucchio coperto
    public boolean hasFaceDownTiles() {
        return !faceDownTiles.isEmpty();
    }
    // Controlla se ci sono tile disponibili nel mucchio scoperto
    public boolean hasFaceUpTiles() {
        return !faceUpTiles.isEmpty();
    }


    // Method to get Player
    public Rocket[] getPlayers() {
        return gameBoard.getRocketArray();
    }

    public Player getPlayerByNickname(String nickname) {
        for (Player p : players) {
            if (p.getNickname().equals(nickname)) {
                return p;
            }
        }
        return null; //mandare eccezione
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