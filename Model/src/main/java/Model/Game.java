package Model;
import Controller.*;
import Message.*;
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
    private List<String> lobby = new ArrayList<>();
    private int currentPlayerIndex; // if you prefer working with indices



    // Constructor
    public Game(int numPlayers, Deck deckGame, Gameboard gameBoard) {
        this.numPlayers = numPlayers;
        this.players = new ArrayList<>();
        this.deckGame = deckGame;
        this.gameBoard = gameBoard;
        this.faceDownTiles = new ArrayList<>();
        this.faceUpTiles = new ArrayList<>();
        this.lobby = new ArrayList<>();
        this.currentPlayerIndex = 0; // if you prefer working with indices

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
    public List<Rocket> getPlayers() {
        return gameBoard.getRocketArray();
    }

    public Player getPlayerByNickname(String nickname) {
        for (Player p : players) {
            if (p.getNickname().equals(nickname)) {
                return p;
            }
        }
        throw new NoSuchElementException("No player found with nickname: " + nickname);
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
    public Gameboard getBoard() {
        return this.gameBoard;
    }

    /**
     * inizialzating the game board
     */
    public void initializeGameBoard() {
        this.gameBoard = new Gameboard(new ArrayList<Rocket>(), deckGame);

        // Create a Rocket for each Player and add it to the rocketArray
        for (Player player : players) {
            Rocket rocket = new Rocket(player, 0, 0);  // Assuming 0 for initial position and rounds
            gameBoard.getRocketArray().add(rocket);  // Add Rocket to the game board
        }

        System.out.println("Game board initialized.");
    }

    /**
     * inizializing the deck
     */
    public void initializeDeck() {
        this.deckGame = new Deck();
        // Additional setup for the deck, such as shuffling, setting up sub-decks, etc.
        deckGame.shuffleMainDeck();
        deckGame.create4SubDecks();
        System.out.println("Deck initialized.");
    }

    /**
     * creates a new player for the game
     * @param nickname
     * @return
     */
    public Player newPlayer(String nickname, String color) {
        Player player = new Player(nickname, 0.0, color, null, null); // placeholder per board e rocket

        PlayerBoard myBoard = new PlayerBoard(player);
        Rocket myRocket = new Rocket(player, 0, 0);

        // Collega board e rocket al player
        player.setMyBoard(myBoard);
        player.setMyRocket(myRocket);

        players.add(player);
        return player;
    }

    public boolean isValidNickname(String nickname) {
        return nickname != null && nickname.matches("^[a-zA-Z0-9_]{3,15}$");
    }

    /**
     * Check if a nickname is taken already or not
     * @param username
     * @return
     */
    public boolean isNicknameTaken(String username) {
        return lobby.stream().anyMatch(nick -> nick.equalsIgnoreCase(username));
    }

    /**
     * adds a specific player to the lobby
     *
     * @param nickname
     */
    public void addToLobby(String nickname) {
        if (nickname == null || !nickname.matches("^[a-zA-Z0-9_]+$") || nickname.length() < 3) {
            return;
        }

        if(lobby.size() >= chosenPlayersNumber){
            return;
        }

        for (String existing : lobby) {
            if (existing.equalsIgnoreCase(nickname)) {
                return; // Prevent duplicates, case-insensitive
            }
        }

        lobby.add(nickname);
    }

    /**
     * Check if the lobby is full
     * @return
     */
    public boolean checkFullLobby() {
        return lobby.size() == chosenPlayersNumber;
    }

    public int getLobbySize() {
        return this.lobby != null ? this.lobby.size() : 0;
    }


    /**
     * Adds all the players from the lobby to the game ones it's full
     * @throws Exception
     */
    public void addFromLobbyToGame(Controller controller) throws Exception {
        if (!checkFullLobby()) {
            throw new Exception("Lobby is not full yet. Cannot start the game.");
        }

        for (String nickname : lobby) {
            List<String> availableColors = getAvailableColors();
            controller.askColor(nickname, new AskColorMessage(nickname, availableColors), chosenColor -> {
                Player player = newPlayer(nickname, chosenColor);
                players.add(player);

                // Se tutti hanno scelto, svuoto la lobby
                if (players.size() == getMaxPlayers()) {
                    lobby.clear();
                    System.out.println("All players moved from lobby to game.");
                }
            });
        }
    }

    public List<String> getAvailableColors() {
        List<String> allColors = new ArrayList<>(List.of("RED", "BLUE", "GREEN", "YELLOW"));
        for (Player p : players) {
            allColors.remove(p.getColor());
        }
        return allColors;
    }


    /**
     * methods of the players

    public Player getPlayerInTurn() {
        return players.get(currentPlayerIndex);
    }

    public Player getNextPlayer() {
        int nextIndex = (currentPlayerIndex + 1) % players.size();
        return players.get(nextIndex);
    }

    public void setPlayerInTurn(Player nextPlayer) {
        this.currentPlayerIndex = players.indexOf(nextPlayer);
    }
     */

    public void initializeEmptyLobby(int maxPlayers) {
        this.lobby = new ArrayList<>(maxPlayers);  // creates an empty list with initial capacity
    }


}