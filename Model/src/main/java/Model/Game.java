package Model;

import java.io.Serializable;
import java.util.*;
import java.util.Random;

// Classe principale che rappresenta lo stato completo della partita.
// Gestisce giocatori, mazzo, board, tile pescate, lobby, e il flusso di gioco.
public class Game implements Serializable {

    // Stato corrente della partita (es. LOBBY, BUILDING, FLIGHT, ecc.)
    private GameState gameState;


    public GameState getGameState()
    {
        return this.gameState;
    }

    // Numero massimo di giocatori per partita
    public static int MAX_PLAYERS = 4;

    // Numero di giocatori scelto all'inizio della partita
    private int chosenPlayersNumber = 1;

    // Lista dei giocatori effettivi in partita
    private final ArrayList<Player> players;

    // Mazzo usato in questa partita
    private Deck deckGame;

    // Gameboard condivisa per la partita
    private Gameboard gameBoard;
    //private final ArrayList<ChatMessage> chatLog = new ArrayList<>();

    // Tile ancora coperte da pescare
    private List<Tile> faceDownTiles;

    // Tile visibili sul tavolo
    private List<Tile> faceUpTiles;

    // Numero di giocatori attualmente impostato
    private int numPlayers ;

    // Lobby con i nickname dei giocatori che si stanno unendo
    private List<String> lobby = new ArrayList<>();

    private Random random;



    // Costruttore: inizializza partita con numero di giocatori, mazzo e board
    public Game(int numPlayers, Deck deckGame, Gameboard gameBoard) {
        this.numPlayers = numPlayers;
        this.players = new ArrayList<>();
        this.deckGame = deckGame;
        this.gameBoard = gameBoard;
        this.faceDownTiles = new ArrayList<>();
        this.faceUpTiles = new ArrayList<>();
        this.lobby = new ArrayList<>();
        this.random = new Random();
        initializeFaceDownTiles();
    }

    // Imposta un nuovo mazzo e lo mescola
    public void setDeck(Deck deck) {
        this.deckGame =  deck;
        this.deckGame.shuffleMainDeck();
        System.out.println("Deck created and shuffled");
    }

    // Restituisce il mazzo corrente
    public Deck getDeck() {
        return deckGame;
    }

    //Inizializzo il mazzo di tile
    private void initializeFaceDownTiles() {
        List<Tile> tiles= new ArrayList<>();

        //aggiungere tutte le tile

        addAllTilesToFaceDown(tiles);
        shuffleTiles();
    }
    // Aggiunge un insieme di tile al mazzo coperto
    public void addAllTilesToFaceDown(List<Tile> tiles) {
        faceDownTiles.addAll(tiles);
    }
    // Mescola il mazzo principale usando il generatore casuale
    public void shuffleTiles() {
        Collections.shuffle(this.faceDownTiles, random);
    }

    // Pesca la prima tile coperta e la rimuove dal mazzo
    public Tile drawTileFromFaceDown() {
        if (!faceDownTiles.isEmpty()) {
            return faceDownTiles.remove(0); // pescata e rimossa
        }
        return null; // mazzo finito
    }
    // Aggiunge una tile a quelle scoperte
    public void addToFaceUp(Tile tile) {
        if (tile != null) {
            faceUpTiles.add(tile);
        }
    }
    // Restituisce la lista di tile visibili
    public List<Tile> getFaceUpTiles() {
        return faceUpTiles;
    }
    // Verifica se ci sono tile coperte da pescare
    public boolean hasFaceDownTiles() {
        return !faceDownTiles.isEmpty();
    }
    // Verifica se ci sono tile scoperte sul tavolo
    public boolean hasFaceUpTiles() {
        return !faceUpTiles.isEmpty();
    }


    // Restituisce i Rocket dei giocatori attivi
    public List<Rocket> getPlayers() {
        return gameBoard.getRocketArray();
    }

    // Restituisce un giocatore dato il suo nickname
    public Player getPlayerByNickname(String nickname) {
        for (Player p : players) {
            if (p.getNickname().equals(nickname)) {
                return p;
            }
        }
        throw new NoSuchElementException("No player found with nickname: " + nickname);
    }

    // Verifica che il numero scelto di giocatori sia valido (2-4)
    public boolean isInBounds(int chosenMaxPlayers){
        return chosenMaxPlayers >= 2 && chosenMaxPlayers <= 4;
    }


    // Imposta il numero massimo di giocatori per la partita
    public void setMaxPlayers(int chosenMaxPlayers) {
        this.chosenPlayersNumber = chosenMaxPlayers;
    }

    // Restituisce il numero massimo di giocatori
    public int getMaxPlayers(){
        return this.chosenPlayersNumber;
    }


    // Imposta lo stato corrente della partita
    public void setGameState(GameState gameState){
        this.gameState = gameState;
        if (gameState == GameState.BUILDING) {
            gameBoard.startFirstHourglass(); // qui parte il timer
        }
    }

    // Restituisce il numero massimo di giocatori
    public int numMaxOfPlayers(){
        return chosenPlayersNumber;
    }

    // Restituisce la board corrente
    public Gameboard getBoard() {
        return this.gameBoard;
    }

    //Creates the Gameboard and creates a Rocket for each Player (not positioned yet, just added to the RocketArray)
    public void initializeGameBoard() {
        this.gameBoard = new Gameboard(new ArrayList<Rocket>(), null);

        // Adding the rocket to the rocketArray to the rocketArray
        for (Player player : players) {
            gameBoard.getRocketArray().add(player.getMyRocket());  // Add Rocket to the game board
        }

        System.out.println("Game board initialized.");
    }

    // Inizializza il mazzo della partita
    public void initializeDeck() {
        this.deckGame = new Deck();
        // Additional setup for the deck, such as shuffling, setting up sub-decks, etc.
        deckGame.shuffleMainDeck();
        deckGame.create4SubDecks();
        getBoard().setDeck(deckGame);

        System.out.println("Deck initialized.");
    }

    // Crea un nuovo oggetto Player con nickname specificato
    public Player newPlayer(String nickname) {
        //randomly assigning a color
        List<String> availableColors = getAvailableColors();
        Random random = new Random();
        String color = availableColors.get(random.nextInt(availableColors.size()));

        //Setting the parameters
        Double score = 0.0; // or a default value
        PlayerBoard myBoard = new PlayerBoard(null); // assuming PlayerBoard has a default constructor
        Rocket myRocket = new Rocket(null);

        // Create a new player with the required parameters
        Player player = new Player(nickname, score, color, myBoard, myRocket);
        myRocket.setRocketPlayer(player);
        myBoard.setPlayer(player);

        // Add the newly created player to the players list
        players.add(player);
        this.numPlayers++;
        return player;
    }

    public List<String> getAvailableColors() {
        List<String> allColors = new ArrayList<>(List.of("RED", "BLUE", "GREEN", "YELLOW"));
        for (Player p : players) {
            allColors.remove(p.getColor());
        }
        return allColors;
    }


    // Verifica se un nickname è già preso nella lobby
    public boolean isNicknameTaken(String username) {
        return lobby.stream().anyMatch(nick -> nick.equalsIgnoreCase(username));
    }

    // Aggiunge un nickname alla lobby se valido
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

    // Verifica se la lobby è piena
    public boolean checkFullLobby() {
        return lobby.size() == chosenPlayersNumber;
    }

    // Sposta tutti i nickname dalla lobby ai giocatori effettivi
    // throws Exception
    public void addFromLobbyToGame() throws Exception {
        if (!checkFullLobby()) {
            throw new Exception("Lobby is not full yet. Cannot start the game.");
        }

        for (String nickname : lobby) {
            newPlayer(nickname);
        }

        lobby.clear(); // Clear the lobby after moving players to the game
        System.out.println("All players moved from lobby to game.");
    }

    public boolean isValidNickname(String nickname) {
        return nickname != null && nickname.matches("^[a-zA-Z0-9_]{3,15}$");
    }

    public int getLobbySize() {
        return this.lobby != null ? this.lobby.size() : 0;
    }

    public void initializeEmptyLobby(int maxPlayers) {
        this.lobby = new ArrayList<>(maxPlayers); // Preallocates internal array, still empty
    }


    public int getNumPlayers()
    {
        return this.numPlayers;
    }


    public void setGameBoard(Gameboard gameBoard)
    {
        this.gameBoard=gameBoard;
    }

    public ArrayList<Player> getPlayersList() {
        return this.players;
    }

}