package Model;

import java.util.*;

public class Game {
    private GameState gameState;
    public static int MAX_PLAYERS = 4;
    private int chosenPlayersNumber = 1;
    private final ArrayList<Player> players;
    private Deck deckGame;
    private Gameboard gameBoard;
    //private final ArrayList<ChatMessage> chatLog = new ArrayList<>();
    private List<Tile> faceDownTiles;
    private List<Tile> faceUpTiles;
    private int numPlayers ;

    // Constructor
    public Game(int numPlayers, Deck deckGame, Gameboard gameBoard) {
        this.numPlayers = numPlayers;
        this.players = new ArrayList<>();
        this.deckGame = deckGame;
        this.gameBoard = gameBoard;
        this.faceDownTiles = new ArrayList<>();
        this.faceUpTiles = new ArrayList<>();
    }

    // Method for the deck initiation
    public void setDeck(Deck deck) {
        this.deckGame =  deck;
        this.deckGame.shuffleMainDeck();
        System.out.println("Deck created and shuffled");
    }

    public Deck getDeck() {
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
    public static List<Rocket> getPlayers() {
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
        if (gameState == GameState.BUILDING) {
            gameBoard.startFirstHourglass(); // qui parte il timer
        }
    }

    /**
     * Getter method that returns the state of the game.
     * @return the current state of this game.
     */
    public GameState getGameState(){
        return this.gameState;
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
    public static Gameboard getBoard() {
        return this.gameBoard;
    }

    public boolean isNicknameTaken(String username) {
    }

    public void addToGame(String s) {
    }

    public Player getPlayerInTurn() {
    }

    public void setPlayerInTurn(Player nextPlayer) {
    }
}