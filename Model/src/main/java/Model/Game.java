package Model;

import java.util.*;

public class Game {
    private int clessidraRound; // Keeps track of hourglass (clessidra) rounds, if needed
    private GameState gameState; // Current state of the game
    public static int MAX_PLAYERS = 4; // Maximum number of players allowed in the game
    private int chosenPlayersNumber; // Number of players chosen at game start
    private static ArrayList<Player> players = new ArrayList<>(); // List of players in the game
    private Deck deckGame; // The deck of event cards
    private static Gameboard gameBoard; // Gameboard containing rockets and other components
    private List<Tile> faceDownTiles; // Tiles available face down
    private List<Tile> faceUpTiles; // Tiles visible face up
    private Player playerInTurn; // The player whose turn it currently is
    private static int currentPlayerIndex = 0; // Index to track turn order
    private boolean gameEnded = false;


    // Constructor: initializes the game with the given number of players, deck, and board
    public Game(int numPlayers, Deck deckGame, Gameboard gameBoard) {
        this.chosenPlayersNumber = numPlayers;
        this.players = new ArrayList<>();
        this.deckGame = deckGame;
        this.gameBoard = gameBoard;
        this.faceDownTiles = new ArrayList<>();
        this.faceUpTiles = new ArrayList<>();
        this.gameEnded = false;
    }

    // Initializes the game deck and shuffles it
    public Deck setDeck() {
        this.deckGame = new Deck();
        deckGame.shuffleMainDeck();
        System.out.println("Deck created");
        return deckGame;
    }

    // Getter for the game deck
    public Deck getDeck() {
        return deckGame;
    }

    // TILE METHODS

    // Adds a list of tiles to the face-down tile pile
    public void addAllTilesToFaceDown(List<Tile> tiles) {
        faceDownTiles.addAll(tiles);
    }

    // Draws the first tile from the face-down pile
    public Tile drawTileFromFaceDown() {
        if (!faceDownTiles.isEmpty()) {
            return faceDownTiles.remove(0);
        }
        return null;
    }

    // Adds a tile to the face-up pile (used when a tile is refused)
    public void addToFaceUp(Tile tile) {
        if (tile != null) {
            faceUpTiles.add(tile);
        }
    }

    // Returns all visible (face-up) tiles
    public List<Tile> getFaceUpTiles() {
        return faceUpTiles;
    }

    // Checks if there are still tiles in the face-down pile
    public boolean hasFaceDownTiles() {
        return !faceDownTiles.isEmpty();
    }

    // Checks if there are still tiles in the face-up pile
    public boolean hasFaceUpTiles() {
        return !faceUpTiles.isEmpty();
    }

    // Returns the list of Rockets from the game board
    public static List<Rocket> getPlayers() {
        return gameBoard.getRocketArray();
    }

    // Searches for a player by nickname
    public Player getPlayerByNickname(String nickname) {
        for (Player p : players) {
            if (p.getNickname().equals(nickname)) {
                return p;
            }
        }
        return null;
    }

    // Checks if a given number of players is within allowed bounds
    public boolean isInBounds(int chosenMaxPlayers){
        return chosenMaxPlayers >= 2 && chosenMaxPlayers <= 4;
    }

    // Sets the number of players allowed in the game
    public void setMaxPlayers(int chosenMaxPlayers) {
        this.chosenPlayersNumber = chosenMaxPlayers;
    }

    // Gets the number of players allowed in the game
    public int getMaxPlayers(){
        return this.chosenPlayersNumber;
    }

    // Sets the state of the game (e.g., BUILDING, TRAVELING, etc.)
    public void setGameState(GameState gameState){
        this.gameState = gameState;
        if (gameState == GameState.BUILDING) {
            gameBoard.startFirstHourglass(); // Starts the timer for the building phase
        }
    }

    // Gets the current state of the game
    public GameState getGameState(){
        return this.gameState;
    }

    // Returns the number of players chosen for the game
    public int numOfPlayers(){
        return chosenPlayersNumber;
    }

    // Getter for the game board
    public Gameboard getBoard() {
        return this.gameBoard;
    }

    // Checks if a nickname is already taken by another player
    public boolean isNicknameTaken(String playerNickname) {
        return players.stream().anyMatch(p -> p.getNickname().equals(playerNickname));
    }

    // Adds a player to the game (if within player limits)
    public void addToGame(Player player) {
        if(players.size() >= chosenPlayersNumber){
            throw new IllegalStateException("Too many players");
        } else if (player.getNickname() == null) {
            throw new NullPointerException("Player nickname is null");
        } else {
            players.add(player);
        }
    }

    // Sets the first player (typically the one who created the lobby)
    public void setFirstPlayer(){
        if (!players.isEmpty()) {
            this.playerInTurn = players.get(0);
            currentPlayerIndex = 0;
        }
    }

    // Gets the first player who started the game
    public Player getFirstPlayer() {
        if (!players.isEmpty()) {
            return players.get(0);
        }
        return null;
    }

    public static Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }


    public Player getNextPlayer() {
        // Get the current player's rocket position (single index)
        int currentPlayerIndex = Game.getCurrentPlayer().getMyRocket().getBoardLocation();

        // Initialize variables for the closest player
        Player nextPlayer = null;
        int minDistance = Integer.MAX_VALUE;

        // Loop through all players to find the closest one
        for (Rocket player : Game.getPlayers()) {
            // Skip the current player
            if (player.getBoardLocation() == currentPlayerIndex) {
                continue;
            }

            // Get the position (index) of the current player's rocket
            int playerIndex = player.getBoardLocation();

            // Calculate the "distance" between currentPlayer and player by the difference of indices
            int distance = Math.abs(playerIndex - currentPlayerIndex);

            // Update nextPlayer if this player is closer
            if (distance < minDistance) {
                minDistance = distance;
                nextPlayer = player.getRocketPlayer();
            }
        }

        return nextPlayer;
    }



    // Updates `playerInTurn` to the next player in the rotation
    public void setNextPlayer(){
        this.playerInTurn = getNextPlayer();
    }

    // Gets the player whose turn it currently is
    public Player getPlayerInTurn() {
        return playerInTurn;
    }

    // Sets the player whose turn it is
    public void setPlayerInTurn(Player playerInTurn) {
        this.playerInTurn = playerInTurn;
    }

    // Method stub to restore a player's game board (e.g., after reconnection)
    public void restoreBoard(Gameboard playerBoard) {
        // Placeholder: could trigger updates to the client view
        // notifyObserver(new GenericModelChangeMessage());
    }

    // Moves a rocket belonging to a player to a new location
    public void moveRocket(Player player, int newLocation, int round) {
        for (Rocket rocket : gameBoard.getRocketArray()) {
            if (rocket.getRocketPlayer().equals(player)) {
                rocket.setBoardLocation(newLocation);
                rocket.setNumRounds(round);
            }
        }
    }

    /**
     * This method checks if all of the cards have been picked up.
     * It sets the gameEnded flag to true if the deck is empty.
     *
     * @return true if the game has ended, false otherwise.
     */
    public boolean GameComplete() {
        if (deckGame.mainDeck.isEmpty()) {
            gameEnded = true;
            return true;
        } else {
            return false;
        }
    }


    /**
     * this method is a getter for attribute gameEnded
     *
     * @return true if game has ended, false otherwise
     */
    public boolean isGameEnded() {
        return gameEnded;
    }


}

