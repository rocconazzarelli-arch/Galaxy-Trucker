package Model;

import java.io.Serializable;
import java.util.*;
import java.util.Random;

// Classe principale che rappresenta lo stato completo della partita.
// Gestisce giocatori, mazzo, board, tile pescate, lobby, e il flusso di gioco.
public class Game implements Serializable {

    // Stato corrente della partita (es. LOBBY, BUILDING, FLIGHT, ecc.)
    private GameState gameState;

//    public static String getFirstPlayer() {
//    }


    public GameState getGameState()
    {
        return this.gameState;
    }

    // Numero massimo di giocatori per partita
    public static int MAX_PLAYERS = 4;
    public static final int MIN_PLAYERS = 2;

    // Numero di giocatori scelto all'inizio della partita
    private int chosenPlayersNumber = -1;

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
    private static List<String> lobby = new ArrayList<>();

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
        initializeFaceDownTiles(); //come gestiamo le CentralHousingUnit?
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

        tiles.add(new Pipe(new int[]{1, 3, 3, 0}, -1, -1, null)); //GT-new_tiles_16_for web53.jpg
        tiles.add(new Pipe(new int[]{3, 1, 3, 0}, -1, -1, null)); //GT-new_tiles_16_for web54.jpg
        tiles.add(new Pipe(new int[]{3, 1, 3, 1}, -1, -1, null)); //GT-new_tiles_16_for web55.jpg
        tiles.add(new Pipe(new int[]{3, 1, 3, 2}, -1, -1, null)); //GT-new_tiles_16_for web56.jpg
        tiles.add(new Pipe(new int[]{3, 2, 3, 0}, -1, -1, null)); //GT-new_tiles_16_for web57.jpg
        tiles.add(new Pipe(new int[]{3, 3, 1, 2}, -1, -1, null)); //GT-new_tiles_16_for web58.jpg
        tiles.add(new Pipe(new int[]{3, 3, 2, 0}, -1, -1, null)); //GT-new_tiles_16_for web59.jpg
        tiles.add(new Pipe(new int[]{3, 3, 2, 2}, -1, -1, null)); //GT-new_tiles_16_for web60.jpg

        tiles.add(new PowerCenter(new int[]{0, 3, 1, 1}, -1, -1, null, 2)); //GT-new_tiles_16_for web.jpg
        tiles.add(new PowerCenter(new int[]{0, 3, 2, 0}, -1, -1, null, 2)); //GT-new_tiles_16_for web2.jpg
        tiles.add(new PowerCenter(new int[]{0, 3, 2, 1}, -1, -1, null, 2)); //GT-new_tiles_16_for web3.jpg
        tiles.add(new PowerCenter(new int[]{1, 2, 1, 2}, -1, -1, null, 2)); //GT-new_tiles_16_for web4.jpg
        tiles.add(new PowerCenter(new int[]{1, 3, 0, 0}, -1, -1, null, 2)); //GT-new_tiles_16_for web5.jpg
        tiles.add(new PowerCenter(new int[]{1, 3, 1, 1}, -1, -1, null, 2)); //GT-new_tiles_16_for web6.jpg
        tiles.add(new PowerCenter(new int[]{2, 3, 2, 2}, -1, -1, null, 2)); //GT-new_tiles_16_for web7.jpg
        tiles.add(new PowerCenter(new int[]{3, 0, 0, 0}, -1, -1, null, 2)); //GT-new_tiles_16_for web8.jpg
        tiles.add(new PowerCenter(new int[]{3, 0, 0, 0}, -1, -1, null, 2)); //GT-new_tiles_16_for web9.jpg
        tiles.add(new PowerCenter(new int[]{3, 0, 3, 0}, -1, -1, null, 2)); //GT-new_tiles_16_for web10.jpg
        tiles.add(new PowerCenter(new int[]{3, 3, 0, 0}, -1, -1, null, 2)); //GT-new_tiles_16_for web11.jpg
        tiles.add(new PowerCenter(new int[]{0, 1, 0, 2}, -1, -1, null, 3)); //GT-new_tiles_16_for web12.jpg
        tiles.add(new PowerCenter(new int[]{0, 1, 1, 2}, -1, -1, null, 3)); //GT-new_tiles_16_for web13.jpg
        tiles.add(new PowerCenter(new int[]{0, 2, 0, 0}, -1, -1, null, 3)); //GT-new_tiles_16_for web14.jpg
        tiles.add(new PowerCenter(new int[]{0, 2, 1, 0}, -1, -1, null, 3)); //GT-new_tiles_16_for web15.jpg
        tiles.add(new PowerCenter(new int[]{0, 2, 2, 1}, -1, -1, null, 3)); //GT-new_tiles_16_for web16.jpg
        tiles.add(new PowerCenter(new int[]{1, 0, 0, 0}, -1, -1, null, 3)); //GT-new_tiles_16_for web17.jpg

        tiles.add(new HousingUnit(new int[]{1, 0, 0, 3}, -1, -1, null)); //GT-new_tiles_16_for web35.jpg
        tiles.add(new HousingUnit(new int[]{1, 1, 2, 1}, -1, -1, null)); //GT-new_tiles_16_for web36.jpg
        tiles.add(new HousingUnit(new int[]{1, 1, 2, 2}, -1, -1, null)); //GT-new_tiles_16_for web37.jpg
        tiles.add(new HousingUnit(new int[]{1, 2, 0, 0}, -1, -1, null)); //GT-new_tiles_16_for web38.jpg
        tiles.add(new HousingUnit(new int[]{1, 2, 1, 0}, -1, -1, null)); //GT-new_tiles_16_for web39.jpg
        tiles.add(new HousingUnit(new int[]{1, 2, 1, 2}, -1, -1, null)); //GT-new_tiles_16_for web40.jpg
        tiles.add(new HousingUnit(new int[]{2, 0, 1, 3}, -1, -1, null)); //GT-new_tiles_16_for web41.jpg
        tiles.add(new HousingUnit(new int[]{2, 1, 2, 0}, -1, -1, null)); //GT-new_tiles_16_for web42.jpg
        tiles.add(new HousingUnit(new int[]{2, 2, 1, 2}, -1, -1, null)); //GT-new_tiles_16_for web43.jpg
        tiles.add(new HousingUnit(new int[]{2, 3, 0, 0}, -1, -1, null)); //GT-new_tiles_16_for web44.jpg
        tiles.add(new HousingUnit(new int[]{3, 0, 1, 0}, -1, -1, null)); //GT-new_tiles_16_for web45.jpg
        tiles.add(new HousingUnit(new int[]{3, 0, 1, 1}, -1, -1, null)); //GT-new_tiles_16_for web46.jpg
        tiles.add(new HousingUnit(new int[]{3, 0, 2, 0}, -1, -1, null)); //GT-new_tiles_16_for web47.jpg
        tiles.add(new HousingUnit(new int[]{3, 1, 0, 1}, -1, -1, null)); //GT-new_tiles_16_for web48.jpg
        tiles.add(new HousingUnit(new int[]{3, 1, 0, 2}, -1, -1, null)); //GT-new_tiles_16_for web49.jpg
        tiles.add(new HousingUnit(new int[]{3, 2, 0, 2}, -1, -1, null)); //GT-new_tiles_16_for web50.jpg
        tiles.add(new HousingUnit(new int[]{3, 2, 2, 0}, -1, -1, null)); //GT-new_tiles_16_for web51.jpg

        tiles.add(new AlienAddOn(new int[]{2, 1, 2, 0}, -1, -1, null, AlienColor.PURPLE)); //GT-new_tiles_16_for web143.jpg
        tiles.add(new AlienAddOn(new int[]{2, 2, 2, 0}, -1, -1, null, AlienColor.PURPLE)); //GT-new_tiles_16_for web144.jpg
        tiles.add(new AlienAddOn(new int[]{3, 0, 0, 0}, -1, -1, null, AlienColor.PURPLE)); //GT-new_tiles_16_for web145.jpg
        tiles.add(new AlienAddOn(new int[]{3, 0, 0, 2}, -1, -1, null, AlienColor.PURPLE)); //GT-new_tiles_16_for web146.jpg
        tiles.add(new AlienAddOn(new int[]{3, 0, 1, 0}, -1, -1, null, AlienColor.PURPLE)); //GT-new_tiles_16_for web147.jpg
        tiles.add(new AlienAddOn(new int[]{3, 2, 0, 0}, -1, -1, null, AlienColor.PURPLE)); //GT-new_tiles_16_for web148.jpg
        tiles.add(new AlienAddOn(new int[]{1, 1, 1, 0}, -1, -1, null, AlienColor.BROWN)); //GT-new_tiles_16_for web137.jpg
        tiles.add(new AlienAddOn(new int[]{1, 2, 1, 0}, -1, -1, null, AlienColor.BROWN)); //GT-new_tiles_16_for web138.jpg
        tiles.add(new AlienAddOn(new int[]{3, 0, 0, 0}, -1, -1, null, AlienColor.BROWN)); //GT-new_tiles_16_for web139.jpg
        tiles.add(new AlienAddOn(new int[]{3, 0, 0, 1}, -1, -1, null, AlienColor.BROWN)); //GT-new_tiles_16_for web140.jpg
        tiles.add(new AlienAddOn(new int[]{3, 0, 2, 0}, -1, -1, null, AlienColor.BROWN)); //GT-new_tiles_16_for web141.jpg
        tiles.add(new AlienAddOn(new int[]{3, 1, 0, 0}, -1, -1, null, AlienColor.BROWN)); //GT-new_tiles_16_for web142.jpg

        tiles.add(new Shield(new int[]{1, 0, 1, 3}, -1, -1, null)); //GT-new_tiles_16_for web149.jpg
        tiles.add(new Shield(new int[]{1, 1, 0, 1}, -1, -1, null)); //GT-new_tiles_16_for web150.jpg
        tiles.add(new Shield(new int[]{1, 2, 1, 2}, -1, -1, null)); //GT-new_tiles_16_for web151.jpg
        tiles.add(new Shield(new int[]{2, 0, 0, 3}, -1, -1, null)); //GT-new_tiles_16_for web152.jpg
        tiles.add(new Shield(new int[]{2, 0, 2, 2}, -1, -1, null)); //GT-new_tiles_16_for web153.jpg
        tiles.add(new Shield(new int[]{2, 1, 2, 1}, -1, -1, null)); //GT-new_tiles_16_for web154.jpg
        tiles.add(new Shield(new int[]{3, 0, 0, 1}, -1, -1, null)); //GT-new_tiles_16_for web155.jpg
        tiles.add(new Shield(new int[]{3, 0, 2, 2}, -1, -1, null)); //GT-new_tiles_16_for web156.jpg

        tiles.add(new Storage(new int[]{0, 2, 1, 3}, -1, -1, null, 2, false)); //GT-new_tiles_16_for web18.jpg
        tiles.add(new Storage(new int[]{1, 2, 1, 3}, -1, -1, null, 2, false)); //GT-new_tiles_16_for web19.jpg
        tiles.add(new Storage(new int[]{1, 2, 3, 0}, -1, -1, null, 2, false)); //GT-new_tiles_16_for web20.jpg
        tiles.add(new Storage(new int[]{3, 0, 0, 0}, -1, -1, null, 2, false)); //GT-new_tiles_16_for web21.jpg
        tiles.add(new Storage(new int[]{3, 0, 0, 0}, -1, -1, null, 2, false)); //GT-new_tiles_16_for web22.jpg
        tiles.add(new Storage(new int[]{3, 0, 1, 0}, -1, -1, null, 2, false)); //GT-new_tiles_16_for web23.jpg
        tiles.add(new Storage(new int[]{3, 0, 2, 0}, -1, -1, null, 2, false)); //GT-new_tiles_16_for web24.jpg
        tiles.add(new Storage(new int[]{3, 2, 1, 2}, -1, -1, null, 2, false)); //GT-new_tiles_16_for web25.jpg
        tiles.add(new Storage(new int[]{3, 3, 0, 0}, -1, -1, null, 2, false)); //GT-new_tiles_16_for web26.jpg
        tiles.add(new Storage(new int[]{1, 0, 0, 0}, -1, -1, null, 3, false)); //GT-new_tiles_16_for web27.jpg
        tiles.add(new Storage(new int[]{0, 1, 0, 1}, -1, -1, null, 3, false)); //GT-new_tiles_16_for web28.jpg
        tiles.add(new Storage(new int[]{2, 0, 0, 0}, -1, -1, null, 3, false)); //GT-new_tiles_16_for web29.jpg
        tiles.add(new Storage(new int[]{0, 2, 0, 2}, -1, -1, null, 3, false)); //GT-new_tiles_16_for web30.jpg
        tiles.add(new Storage(new int[]{1, 1, 0, 2}, -1, -1, null, 3, false)); //GT-new_tiles_16_for web31.jpg
        tiles.add(new Storage(new int[]{2, 2, 0, 1}, -1, -1, null, 3, false)); //GT-new_tiles_16_for web32.jpg

        tiles.add(new Storage(new int[]{3, 0, 2, 1}, -1, -1, null, 1, true)); //GT-new_tiles_16_for web62.jpg
        tiles.add(new Storage(new int[]{3, 0, 3, 0}, -1, -1, null, 1, true)); //GT-new_tiles_16_for web63.jpg
        tiles.add(new Storage(new int[]{3, 1, 1, 1}, -1, -1, null, 1, true)); //GT-new_tiles_16_for web64.jpg
        tiles.add(new Storage(new int[]{3, 2, 1, 0}, -1, -1, null, 1, true)); //GT-new_tiles_16_for web65.jpg
        tiles.add(new Storage(new int[]{3, 2, 2, 2}, -1, -1, null, 1, true)); //GT-new_tiles_16_for web66.jpg
        tiles.add(new Storage(new int[]{3, 3, 0, 0}, -1, -1, null, 1, true)); //GT-new_tiles_16_for web67.jpg
        tiles.add(new Storage(new int[]{1, 0, 0, 0}, -1, -1, null, 2, true)); //GT-new_tiles_16_for web68.jpg
        tiles.add(new Storage(new int[]{1, 0, 2, 0}, -1, -1, null, 2, true)); //GT-new_tiles_16_for web69.jpg
        tiles.add(new Storage(new int[]{2, 0, 0, 0}, -1, -1, null, 2, true)); //GT-new_tiles_16_for web70.jpg

        tiles.add(new Heater(new int[]{0, 0, 3, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web71.jpg
        tiles.add(new Heater(new int[]{0, 0, 3, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web72.jpg
        tiles.add(new Heater(new int[]{0, 1, 0, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web73.jpg
        tiles.add(new Heater(new int[]{0, 1, 0, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web74.jpg
        tiles.add(new Heater(new int[]{0, 1, 1, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web75.jpg
        tiles.add(new Heater(new int[]{0, 2, 0, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web76.jpg
        tiles.add(new Heater(new int[]{0, 2, 0, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web77.jpg
        tiles.add(new Heater(new int[]{0, 2, 3, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web78.jpg
        tiles.add(new Heater(new int[]{0, 3, 2, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web79.jpg
        tiles.add(new Heater(new int[]{1, 0, 3, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web80.jpg
        tiles.add(new Heater(new int[]{1, 2, 1, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web81.jpg
        tiles.add(new Heater(new int[]{1, 3, 0, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web82.jpg
        tiles.add(new Heater(new int[]{1, 3, 2, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web83.jpg
        tiles.add(new Heater(new int[]{2, 0, 1, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web84.jpg
        tiles.add(new Heater(new int[]{2, 1, 2, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web85.jpg
        tiles.add(new Heater(new int[]{2, 2, 0, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web86.jpg
        tiles.add(new Heater(new int[]{2, 3, 1, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web87.jpg
        tiles.add(new Heater(new int[]{3, 0, 0, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web88.jpg
        tiles.add(new Heater(new int[]{3, 0, 0, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web89.jpg
        tiles.add(new Heater(new int[]{3, 0, 2, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web90.jpg
        tiles.add(new Heater(new int[]{3, 1, 0, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web91.jpg
        tiles.add(new Heater(new int[]{0, 1, 0, 0}, -1, -1, null, 2)); //GT-new_tiles_16_for web92.jpg
        tiles.add(new Heater(new int[]{0, 1, 3, 0}, -1, -1, null, 2)); //GT-new_tiles_16_for web93.jpg
        tiles.add(new Heater(new int[]{0, 2, 0, 0}, -1, -1, null, 2)); //GT-new_tiles_16_for web94.jpg
        tiles.add(new Heater(new int[]{0, 3, 1, 0}, -1, -1, null, 2)); //GT-new_tiles_16_for web95.jpg
        tiles.add(new Heater(new int[]{1, 1, 1, 0}, -1, -1, null, 2)); //GT-new_tiles_16_for web96.jpg
        tiles.add(new Heater(new int[]{2, 2, 2, 0}, -1, -1, null, 2)); //GT-new_tiles_16_for web97.jpg
        tiles.add(new Heater(new int[]{2, 3, 0, 0}, -1, -1, null, 2)); //GT-new_tiles_16_for web98.jpg
        tiles.add(new Heater(new int[]{3, 0, 3, 0}, -1, -1, null, 2)); //GT-new_tiles_16_for web99.jpg
        tiles.add(new Heater(new int[]{3, 2, 0, 0}, -1, -1, null, 2)); //GT-new_tiles_16_for web100.jpg

        tiles.add(new Drill(new int[]{0, 0, 0, 1}, -1, -1, null, 1)); //GT-new_tiles_16_for web101.jpg
        tiles.add(new Drill(new int[]{0, 0, 0, 1}, -1, -1, null, 1)); //GT-new_tiles_16_for web102.jpg
        tiles.add(new Drill(new int[]{0, 0, 0, 2}, -1, -1, null, 1)); //GT-new_tiles_16_for web103.jpg
        tiles.add(new Drill(new int[]{0, 0, 0, 2}, -1, -1, null, 1)); //GT-new_tiles_16_for web104.jpg
        tiles.add(new Drill(new int[]{0, 0, 1, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web105.jpg
        tiles.add(new Drill(new int[]{0, 0, 1, 2}, -1, -1, null, 1)); //GT-new_tiles_16_for web106.jpg
        tiles.add(new Drill(new int[]{0, 0, 1, 3}, -1, -1, null, 1)); //GT-new_tiles_16_for web107.jpg
        tiles.add(new Drill(new int[]{0, 0, 2, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web108.jpg
        tiles.add(new Drill(new int[]{0, 0, 2, 1}, -1, -1, null, 1)); //GT-new_tiles_16_for web109.jpg
        tiles.add(new Drill(new int[]{0, 0, 2, 3}, -1, -1, null, 1)); //GT-new_tiles_16_for web110.jpg
        tiles.add(new Drill(new int[]{0, 0, 3, 1}, -1, -1, null, 1)); //GT-new_tiles_16_for web111.jpg
        tiles.add(new Drill(new int[]{1, 0, 0, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web112.jpg
        tiles.add(new Drill(new int[]{1, 0, 0, 2}, -1, -1, null, 1)); //GT-new_tiles_16_for web113.jpg
        tiles.add(new Drill(new int[]{1, 0, 0, 3}, -1, -1, null, 1)); //GT-new_tiles_16_for web114.jpg
        tiles.add(new Drill(new int[]{1, 0, 1, 1}, -1, -1, null, 1)); //GT-new_tiles_16_for web115.jpg
        tiles.add(new Drill(new int[]{1, 0, 2, 3}, -1, -1, null, 1)); //GT-new_tiles_16_for web116.jpg
        tiles.add(new Drill(new int[]{1, 0, 3, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web117.jpg
        tiles.add(new Drill(new int[]{2, 0, 0, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web118.jpg
        tiles.add(new Drill(new int[]{2, 0, 0, 1}, -1, -1, null, 1)); //GT-new_tiles_16_for web119.jpg
        tiles.add(new Drill(new int[]{2, 0, 0, 3}, -1, -1, null, 1)); //GT-new_tiles_16_for web120.jpg
        tiles.add(new Drill(new int[]{2, 0, 1, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web121.jpg
        tiles.add(new Drill(new int[]{2, 0, 1, 3}, -1, -1, null, 1)); //GT-new_tiles_16_for web122.jpg
        tiles.add(new Drill(new int[]{2, 0, 2, 2}, -1, -1, null, 1)); //GT-new_tiles_16_for web123.jpg
        tiles.add(new Drill(new int[]{3, 0, 0, 2}, -1, -1, null, 1)); //GT-new_tiles_16_for web124.jpg
        tiles.add(new Drill(new int[]{3, 0, 2, 0}, -1, -1, null, 1)); //GT-new_tiles_16_for web125.jpg

        tiles.add(new Drill(new int[]{0, 0, 0, 1}, -1, -1, null, 2)); //GT-new_tiles_16_for web126.jpg
        tiles.add(new Drill(new int[]{0, 0, 0, 2}, -1, -1, null, 2)); //GT-new_tiles_16_for web127.jpg
        tiles.add(new Drill(new int[]{0, 0, 1, 3}, -1, -1, null, 2)); //GT-new_tiles_16_for web128.jpg
        tiles.add(new Drill(new int[]{0, 0, 3, 0}, -1, -1, null, 2)); //GT-new_tiles_16_for web129.jpg
        tiles.add(new Drill(new int[]{0, 0, 3, 2}, -1, -1, null, 2)); //GT-new_tiles_16_for web130.jpg
        tiles.add(new Drill(new int[]{1, 0, 1, 2}, -1, -1, null, 2)); //GT-new_tiles_16_for web131.jpg
        tiles.add(new Drill(new int[]{1, 0, 2, 0}, -1, -1, null, 2)); //GT-new_tiles_16_for web132.jpg
        tiles.add(new Drill(new int[]{2, 0, 0, 3}, -1, -1, null, 2)); //GT-new_tiles_16_for web133.jpg
        tiles.add(new Drill(new int[]{2, 0, 2, 1}, -1, -1, null, 2)); //GT-new_tiles_16_for web134.jpg
        tiles.add(new Drill(new int[]{3, 0, 0, 0}, -1, -1, null, 2)); //GT-new_tiles_16_for web135.jpg
        tiles.add(new Drill(new int[]{3, 0, 0, 1}, -1, -1, null, 2)); //GT-new_tiles_16_for web136.jpg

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
        PlayerBoard myBoard = new PlayerBoard(null);
        myBoard.addTile(new CentralHousingUnit(new int[]{3,3,3,3}, 7, 7, myBoard), 7, 7);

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
    public static boolean isNicknameTaken(String username) {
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

    public static boolean isValidNickname(String nickname) {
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

    public List<String> getLobby() {
        return this.lobby;
    }




}