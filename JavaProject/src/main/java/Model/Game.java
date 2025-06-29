package Model;

import Controller.Controller;
import Message.GenericConfirmationMessage;

import java.io.Serializable;
import java.util.*;
import java.util.Random;

/**
 * Main class that represents the complete game state for a match of Galaxy Trucker.
 * <p>
 * Handles everything from player setup and tile management to deck creation,
 * board initialization, and state transitions across the game flow (e.g., lobby → building → flight).
 * </p>
 */public class Game implements Serializable {

    /**
     * The current state of the game (e.g., LOBBY, BUILDING, FLIGHT, etc.).
     * This value changes as the game progresses through its phases.
     */
    private GameState gameState;

    /**
     * Maximum number of players allowed in a match.
     * This is a fixed constant (default = 4).
     */
    public static int MAX_PLAYERS = 4;

    /**
     * Number of players selected at the start of the game.
     * Used to validate lobby size before starting the match.
     */
    private int chosenPlayersNumber = 1;

    /**
     * The list of active players in the current match.
     * Each player is fully initialized with a board and rocket.
     */
    private final ArrayList<Player> players;

    /**
     * The deck of adventure cards used in this game.
     */
    private Deck deckGame;

    /**
     * The shared gameboard used during the flight phase to track rocket positions.
     */
    private Gameboard gameBoard;

    /**
     * Tiles that are still face-down (not revealed yet).
     * Players can draw from this pile during the building phase.
     */
    private List<Tile> faceDownTiles;


    /**
     * Tiles that are face-up and visible to players on the table.
     */
    private List<Tile> faceUpTiles;

    /**
     * Complete list of all tiles used in the match (both face-up and face-down).
     */
    private List<Tile> allTiles;

    /**
     * Tracks the current number of players in the game.
     * This may grow dynamically as players are added.
     */
    private int numPlayers ;

    /**
     * A temporary lobby holding player nicknames before the match officially starts.
     */
    private List<String> lobby;


    /**
     * Reference to the game controller
     */
    private Controller controller;

    private Random random;



    /**
     * Creates a new game instance with the specified number of players, a deck, and a board.
     * Initializes all internal lists and tile decks.
     *
     * @param numPlayers number of players to include in the match
     * @param deckGame   the adventure card deck for this game
     * @param gameBoard  the shared gameboard for flight tracking
     */
    public Game(int numPlayers, Deck deckGame, Gameboard gameBoard) {
        this.numPlayers = numPlayers;
        this.players = new ArrayList<>();
        this.deckGame = deckGame;
        this.gameBoard = gameBoard;
        this.faceDownTiles = new ArrayList<>();
        this.faceUpTiles = new ArrayList<>();
        this.allTiles = new ArrayList<>();
        this.lobby = new ArrayList<>();
        this.random = new Random();
        initializeFaceDownTiles(); //come gestiamo le CentralHousingUnit?
    }

    /**
     * Sets the deck that will be used in this game.
     *
     * @param deck the adventure card deck to assign
     */
    public void setDeck(Deck deck) {
        this.deckGame =  deck;
    }

    /**
     * Returns the current state of the game (e.g., LOBBY, BUILDING, FLIGHT).
     *
     * @return the current {@link GameState}
     */
    public GameState getGameState() {
        return this.gameState;
    }

    /**
     * Assigns the main controller for this game instance.
     * <p>
     * The controller handles all game logic, player interactions, and messaging.
     *
     * @param controller the game controller to set
     */
    public void setController(Controller controller){
        this.controller = controller;
    }

    /**
     * Returns the controller assigned to this game.
     *
     * @return the game controller
     */
    public Controller getController(){
        return this.controller;
    }

    /**
     * Returns the current deck of adventure cards.
     *
     * @return the deck used in this match
     */
    public Deck getDeck() {
        return deckGame;
    }


    /**
     * Initializes the face-down tile deck with all available tiles for this game.
     * <p>
     * Each tile is created with its connector array, initial position (-1, -1),
     * and image ID. This deck will be shuffled after setup.
     * <p>
     * Note: {@code CentralHousingUnit} tiles are not added here, as each player receives
     * one automatically during their board initialization.
     */
    private void initializeFaceDownTiles() {
        List<Tile> tiles= new ArrayList<>();

        tiles.add(new Pipe(new int[]{1, 3, 3, 0}, -1, -1, null, "GT-new_tiles_16_for web53.jpg")); //GT-new_tiles_16_for web53.jpg
        tiles.add(new Pipe(new int[]{3, 1, 3, 0}, -1, -1, null, "GT-new_tiles_16_for web54.jpg")); //GT-new_tiles_16_for web54.jpg
        tiles.add(new Pipe(new int[]{3, 1, 3, 1}, -1, -1, null, "GT-new_tiles_16_for web55.jpg")); //GT-new_tiles_16_for web55.jpg
        tiles.add(new Pipe(new int[]{3, 1, 3, 2}, -1, -1, null,"GT-new_tiles_16_for web56.jpg")); //GT-new_tiles_16_for web56.jpg
        tiles.add(new Pipe(new int[]{3, 2, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web57.jpg")); //GT-new_tiles_16_for web57.jpg
        tiles.add(new Pipe(new int[]{3, 3, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web58.jpg")); //GT-new_tiles_16_for web58.jpg
        tiles.add(new Pipe(new int[]{3, 3, 2, 0}, -1, -1, null, "GT-new_tiles_16_for web59.jpg")); //GT-new_tiles_16_for web59.jpg
        tiles.add(new Pipe(new int[]{3, 3, 2, 2}, -1, -1, null,"GT-new_tiles_16_for web60.jpg")); //GT-new_tiles_16_for web60.jpg

        tiles.add(new PowerCenter(new int[]{0, 3, 1, 1}, -1, -1, null, "GT-new_tiles_16_for web.jpg", 2)); //GT-new_tiles_16_for web.jpg
        tiles.add(new PowerCenter(new int[]{0, 3, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web2.jpg", 2)); //GT-new_tiles_16_for web2.jpg
        tiles.add(new PowerCenter(new int[]{0, 3, 2, 1}, -1, -1, null, "GT-new_tiles_16_for web3.jpg",2)); //GT-new_tiles_16_for web3.jpg
        tiles.add(new PowerCenter(new int[]{1, 2, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web4.jpg", 2)); //GT-new_tiles_16_for web4.jpg
        tiles.add(new PowerCenter(new int[]{1, 3, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web5.jpg", 2)); //GT-new_tiles_16_for web5.jpg
        tiles.add(new PowerCenter(new int[]{1, 3, 1, 1}, -1, -1, null,"GT-new_tiles_16_for web6.jpg", 2)); //GT-new_tiles_16_for web6.jpg
        tiles.add(new PowerCenter(new int[]{2, 3, 2, 2}, -1, -1, null,"GT-new_tiles_16_for web7.jpg", 2)); //GT-new_tiles_16_for web7.jpg
        tiles.add(new PowerCenter(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web8.jpg", 2)); //GT-new_tiles_16_for web8.jpg
        tiles.add(new PowerCenter(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web9.jpg", 2)); //GT-new_tiles_16_for web9.jpg
        tiles.add(new PowerCenter(new int[]{3, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web10.jpg", 2)); //GT-new_tiles_16_for web10.jpg
        tiles.add(new PowerCenter(new int[]{3, 3, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web11.jpg", 2)); //GT-new_tiles_16_for web11.jpg
        tiles.add(new PowerCenter(new int[]{0, 1, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web12.jpg", 3)); //GT-new_tiles_16_for web12.jpg
        tiles.add(new PowerCenter(new int[]{0, 1, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web13.jpg", 3)); //GT-new_tiles_16_for web13.jpg
        tiles.add(new PowerCenter(new int[]{0, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web14.jpg", 3)); //GT-new_tiles_16_for web14.jpg
        tiles.add(new PowerCenter(new int[]{0, 2, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web15.jpg", 3)); //GT-new_tiles_16_for web15.jpg
        tiles.add(new PowerCenter(new int[]{0, 2, 2, 1}, -1, -1, null,"GT-new_tiles_16_for web16.jpg", 3)); //GT-new_tiles_16_for web16.jpg
        tiles.add(new PowerCenter(new int[]{1, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web17.jpg", 3)); //GT-new_tiles_16_for web17.jpg

        tiles.add(new HousingUnit(new int[]{1, 0, 0, 3}, -1, -1, null,"GT-new_tiles_16_for web35.jpg")); //GT-new_tiles_16_for web35.jpg
        tiles.add(new HousingUnit(new int[]{1, 1, 2, 1}, -1, -1, null,"GT-new_tiles_16_for web36.jpg")); //GT-new_tiles_16_for web36.jpg
        tiles.add(new HousingUnit(new int[]{1, 1, 2, 2}, -1, -1, null,"GT-new_tiles_16_for web37.jpg")); //GT-new_tiles_16_for web37.jpg
        tiles.add(new HousingUnit(new int[]{1, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web38.jpg")); //GT-new_tiles_16_for web38.jpg
        tiles.add(new HousingUnit(new int[]{1, 2, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web39.jpg")); //GT-new_tiles_16_for web39.jpg
        tiles.add(new HousingUnit(new int[]{1, 2, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web40.jpg")); //GT-new_tiles_16_for web40.jpg
        tiles.add(new HousingUnit(new int[]{2, 0, 1, 3}, -1, -1, null,"GT-new_tiles_16_for web41.jpg")); //GT-new_tiles_16_for web41.jpg
        tiles.add(new HousingUnit(new int[]{2, 1, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web42.jpg")); //GT-new_tiles_16_for web42.jpg
        tiles.add(new HousingUnit(new int[]{2, 2, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web43.jpg")); //GT-new_tiles_16_for web43.jpg
        tiles.add(new HousingUnit(new int[]{2, 3, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web44.jpg")); //GT-new_tiles_16_for web44.jpg
        tiles.add(new HousingUnit(new int[]{3, 0, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web45.jpg")); //GT-new_tiles_16_for web45.jpg
        tiles.add(new HousingUnit(new int[]{3, 0, 1, 1}, -1, -1, null,"GT-new_tiles_16_for web46.jpg")); //GT-new_tiles_16_for web46.jpg
        tiles.add(new HousingUnit(new int[]{3, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web47.jpg")); //GT-new_tiles_16_for web47.jpg
        tiles.add(new HousingUnit(new int[]{3, 1, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web48.jpg")); //GT-new_tiles_16_for web48.jpg
        tiles.add(new HousingUnit(new int[]{3, 1, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web49.jpg")); //GT-new_tiles_16_for web49.jpg
        tiles.add(new HousingUnit(new int[]{3, 2, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web50.jpg")); //GT-new_tiles_16_for web50.jpg
        tiles.add(new HousingUnit(new int[]{3, 2, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web51.jpg")); //GT-new_tiles_16_for web51.jpg

        tiles.add(new AlienAddOn(new int[]{2, 1, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web143.jpg", AlienColor.PURPLE)); //GT-new_tiles_16_for web143.jpg
        tiles.add(new AlienAddOn(new int[]{2, 2, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web144.jpg", AlienColor.PURPLE)); //GT-new_tiles_16_for web144.jpg
        tiles.add(new AlienAddOn(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web145.jpg", AlienColor.PURPLE)); //GT-new_tiles_16_for web145.jpg
        tiles.add(new AlienAddOn(new int[]{3, 0, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web146.jpg", AlienColor.PURPLE)); //GT-new_tiles_16_for web146.jpg
        tiles.add(new AlienAddOn(new int[]{3, 0, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web147.jpg", AlienColor.PURPLE)); //GT-new_tiles_16_for web147.jpg
        tiles.add(new AlienAddOn(new int[]{3, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web148.jpg", AlienColor.PURPLE)); //GT-new_tiles_16_for web148.jpg
        tiles.add(new AlienAddOn(new int[]{1, 1, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web137.jpg", AlienColor.BROWN)); //GT-new_tiles_16_for web137.jpg
        tiles.add(new AlienAddOn(new int[]{1, 2, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web138.jpg", AlienColor.BROWN)); //GT-new_tiles_16_for web138.jpg
        tiles.add(new AlienAddOn(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web139.jpg", AlienColor.BROWN)); //GT-new_tiles_16_for web139.jpg
        tiles.add(new AlienAddOn(new int[]{3, 0, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web140.jpg", AlienColor.BROWN)); //GT-new_tiles_16_for web140.jpg
        tiles.add(new AlienAddOn(new int[]{3, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web141.jpg", AlienColor.BROWN)); //GT-new_tiles_16_for web141.jpg
        tiles.add(new AlienAddOn(new int[]{3, 1, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web142.jpg", AlienColor.BROWN)); //GT-new_tiles_16_for web142.jpg

        tiles.add(new Shield(new int[]{1, 0, 1, 3}, -1, -1, null,"GT-new_tiles_16_for web149.jpg")); //GT-new_tiles_16_for web149.jpg
        tiles.add(new Shield(new int[]{1, 1, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web150.jpg")); //GT-new_tiles_16_for web150.jpg
        tiles.add(new Shield(new int[]{1, 2, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web151.jpg")); //GT-new_tiles_16_for web151.jpg
        tiles.add(new Shield(new int[]{2, 0, 0, 3}, -1, -1, null,"GT-new_tiles_16_for web152.jpg")); //GT-new_tiles_16_for web152.jpg
        tiles.add(new Shield(new int[]{2, 0, 2, 2}, -1, -1, null,"GT-new_tiles_16_for web153.jpg")); //GT-new_tiles_16_for web153.jpg
        tiles.add(new Shield(new int[]{2, 1, 2, 1}, -1, -1, null,"GT-new_tiles_16_for web154.jpg")); //GT-new_tiles_16_for web154.jpg
        tiles.add(new Shield(new int[]{3, 0, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web155.jpg")); //GT-new_tiles_16_for web155.jpg
        tiles.add(new Shield(new int[]{3, 0, 2, 2}, -1, -1, null,"GT-new_tiles_16_for web156.jpg")); //GT-new_tiles_16_for web156.jpg

        tiles.add(new Storage(new int[]{0, 2, 1, 3}, -1, -1, null,"GT-new_tiles_16_for web18.jpg", 2, false)); //GT-new_tiles_16_for web18.jpg
        tiles.add(new Storage(new int[]{1, 2, 1, 3}, -1, -1, null,"GT-new_tiles_16_for web19.jpg", 2, false)); //GT-new_tiles_16_for web19.jpg
        tiles.add(new Storage(new int[]{1, 2, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web20.jpg", 2, false)); //GT-new_tiles_16_for web20.jpg
        tiles.add(new Storage(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web21.jpg", 2, false)); //GT-new_tiles_16_for web21.jpg
        tiles.add(new Storage(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web22.jpg", 2, false)); //GT-new_tiles_16_for web22.jpg
        tiles.add(new Storage(new int[]{3, 0, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web23.jpg", 2, false)); //GT-new_tiles_16_for web23.jpg
        tiles.add(new Storage(new int[]{3, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web24.jpg", 2, false)); //GT-new_tiles_16_for web24.jpg
        tiles.add(new Storage(new int[]{3, 2, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web25.jpg", 2, false)); //GT-new_tiles_16_for web25.jpg
        tiles.add(new Storage(new int[]{3, 3, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web26.jpg", 2, false)); //GT-new_tiles_16_for web26.jpg
        tiles.add(new Storage(new int[]{1, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web27.jpg", 3, false)); //GT-new_tiles_16_for web27.jpg
        tiles.add(new Storage(new int[]{0, 1, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web28.jpg", 3, false)); //GT-new_tiles_16_for web28.jpg
        tiles.add(new Storage(new int[]{2, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web29.jpg", 3, false)); //GT-new_tiles_16_for web29.jpg
        tiles.add(new Storage(new int[]{0, 2, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web30.jpg", 3, false)); //GT-new_tiles_16_for web30.jpg
        tiles.add(new Storage(new int[]{1, 1, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web31.jpg", 3, false)); //GT-new_tiles_16_for web31.jpg
        tiles.add(new Storage(new int[]{2, 2, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web32.jpg", 3, false)); //GT-new_tiles_16_for web32.jpg

        tiles.add(new Storage(new int[]{3, 0, 2, 1}, -1, -1, null,"GT-new_tiles_16_for web62.jpg", 1, true)); //GT-new_tiles_16_for web62.jpg
        tiles.add(new Storage(new int[]{3, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web63.jpg", 1, true)); //GT-new_tiles_16_for web63.jpg
        tiles.add(new Storage(new int[]{3, 1, 1, 1}, -1, -1, null,"GT-new_tiles_16_for web64.jpg", 1, true)); //GT-new_tiles_16_for web64.jpg
        tiles.add(new Storage(new int[]{3, 2, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web65.jpg", 1, true)); //GT-new_tiles_16_for web65.jpg
        tiles.add(new Storage(new int[]{3, 2, 2, 2}, -1, -1, null,"GT-new_tiles_16_for web66.jpg", 1, true)); //GT-new_tiles_16_for web66.jpg
        tiles.add(new Storage(new int[]{3, 3, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web67.jpg", 1, true)); //GT-new_tiles_16_for web67.jpg
        tiles.add(new Storage(new int[]{1, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web68.jpg", 2, true)); //GT-new_tiles_16_for web68.jpg
        tiles.add(new Storage(new int[]{1, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web69.jpg", 2, true)); //GT-new_tiles_16_for web69.jpg
        tiles.add(new Storage(new int[]{2, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web70.jpg", 2, true)); //GT-new_tiles_16_for web70.jpg

        tiles.add(new Heater(new int[]{0, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web71.jpg", 1)); //GT-new_tiles_16_for web71.jpg
        tiles.add(new Heater(new int[]{0, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web72.jpg", 1)); //GT-new_tiles_16_for web72.jpg
        tiles.add(new Heater(new int[]{0, 1, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web73.jpg", 1)); //GT-new_tiles_16_for web73.jpg
        tiles.add(new Heater(new int[]{0, 1, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web74.jpg", 1)); //GT-new_tiles_16_for web74.jpg
        tiles.add(new Heater(new int[]{0, 1, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web75.jpg", 1)); //GT-new_tiles_16_for web75.jpg
        tiles.add(new Heater(new int[]{0, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web76.jpg", 1)); //GT-new_tiles_16_for web76.jpg
        tiles.add(new Heater(new int[]{0, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web77.jpg", 1)); //GT-new_tiles_16_for web77.jpg
        tiles.add(new Heater(new int[]{0, 2, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web78.jpg", 1)); //GT-new_tiles_16_for web78.jpg
        tiles.add(new Heater(new int[]{0, 3, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web79.jpg", 1)); //GT-new_tiles_16_for web79.jpg
        tiles.add(new Heater(new int[]{1, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web80.jpg", 1)); //GT-new_tiles_16_for web80.jpg
        tiles.add(new Heater(new int[]{1, 2, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web81.jpg", 1)); //GT-new_tiles_16_for web81.jpg
        tiles.add(new Heater(new int[]{1, 3, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web82.jpg", 1)); //GT-new_tiles_16_for web82.jpg
        tiles.add(new Heater(new int[]{1, 3, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web83.jpg", 1)); //GT-new_tiles_16_for web83.jpg
        tiles.add(new Heater(new int[]{2, 0, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web84.jpg", 1)); //GT-new_tiles_16_for web84.jpg
        tiles.add(new Heater(new int[]{2, 1, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web85.jpg", 1)); //GT-new_tiles_16_for web85.jpg
        tiles.add(new Heater(new int[]{2, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web86.jpg", 1)); //GT-new_tiles_16_for web86.jpg
        tiles.add(new Heater(new int[]{2, 3, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web87.jpg", 1)); //GT-new_tiles_16_for web87.jpg
        tiles.add(new Heater(new int[]{3, 0, 0, 0}, -1, -1, null,"T-new_tiles_16_for web88.jpg", 1)); //GT-new_tiles_16_for web88.jpg
        tiles.add(new Heater(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web89.jpg", 1)); //GT-new_tiles_16_for web89.jpg
        tiles.add(new Heater(new int[]{3, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web90.jpg", 1)); //GT-new_tiles_16_for web90.jpg
        tiles.add(new Heater(new int[]{3, 1, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web91.jpg", 1)); //GT-new_tiles_16_for web91.jpg
        tiles.add(new Heater(new int[]{0, 1, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web92.jpg", 2)); //GT-new_tiles_16_for web92.jpg
        tiles.add(new Heater(new int[]{0, 1, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web93.jpg", 2)); //GT-new_tiles_16_for web93.jpg
        tiles.add(new Heater(new int[]{0, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web94.jpg", 2)); //GT-new_tiles_16_for web94.jpg
        tiles.add(new Heater(new int[]{0, 3, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web95.jpg", 2)); //GT-new_tiles_16_for web95.jpg
        tiles.add(new Heater(new int[]{1, 1, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web96.jpg", 2)); //GT-new_tiles_16_for web96.jpg
        tiles.add(new Heater(new int[]{2, 2, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web97.jpg", 2)); //GT-new_tiles_16_for web97.jpg
        tiles.add(new Heater(new int[]{2, 3, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web98.jpg", 2)); //GT-new_tiles_16_for web98.jpg
        tiles.add(new Heater(new int[]{3, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web99.jpg", 2)); //GT-new_tiles_16_for web99.jpg
        tiles.add(new Heater(new int[]{3, 2, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web100.jpg", 2)); //GT-new_tiles_16_for web100.jpg

        tiles.add(new Drill(new int[]{0, 0, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web101.jpg", 1)); //GT-new_tiles_16_for web101.jpg
        tiles.add(new Drill(new int[]{0, 0, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web102.jpg", 1)); //GT-new_tiles_16_for web102.jpg
        tiles.add(new Drill(new int[]{0, 0, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web103.jpg", 1)); //GT-new_tiles_16_for web103.jpg
        tiles.add(new Drill(new int[]{0, 0, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web104.jpg", 1)); //GT-new_tiles_16_for web104.jpg
        tiles.add(new Drill(new int[]{0, 0, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web105.jpg", 1)); //GT-new_tiles_16_for web105.jpg
        tiles.add(new Drill(new int[]{0, 0, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web106.jpg", 1)); //GT-new_tiles_16_for web106.jpg
        tiles.add(new Drill(new int[]{0, 0, 1, 3}, -1, -1, null,"GT-new_tiles_16_for web107.jpg", 1)); //GT-new_tiles_16_for web107.jpg
        tiles.add(new Drill(new int[]{0, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web108.jpg", 1)); //GT-new_tiles_16_for web108.jpg
        tiles.add(new Drill(new int[]{0, 0, 2, 1}, -1, -1, null,"GT-new_tiles_16_for web109.jpg", 1)); //GT-new_tiles_16_for web109.jpg
        tiles.add(new Drill(new int[]{0, 0, 2, 3}, -1, -1, null,"GT-new_tiles_16_for web110.jpg", 1)); //GT-new_tiles_16_for web110.jpg
        tiles.add(new Drill(new int[]{0, 0, 3, 1}, -1, -1, null,"GT-new_tiles_16_for web111.jpg", 1)); //GT-new_tiles_16_for web111.jpg
        tiles.add(new Drill(new int[]{1, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web112.jpg", 1)); //GT-new_tiles_16_for web112.jpg
        tiles.add(new Drill(new int[]{1, 0, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web113.jpg", 1)); //GT-new_tiles_16_for web113.jpg
        tiles.add(new Drill(new int[]{1, 0, 0, 3}, -1, -1, null,"GT-new_tiles_16_for web114.jpg", 1)); //GT-new_tiles_16_for web114.jpg
        tiles.add(new Drill(new int[]{1, 0, 1, 1}, -1, -1, null,"GT-new_tiles_16_for web115.jpg", 1)); //GT-new_tiles_16_for web115.jpg
        tiles.add(new Drill(new int[]{1, 0, 2, 3}, -1, -1, null,"GT-new_tiles_16_for web116.jpg", 1)); //GT-new_tiles_16_for web116.jpg
        tiles.add(new Drill(new int[]{1, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web117.jpg", 1)); //GT-new_tiles_16_for web117.jpg
        tiles.add(new Drill(new int[]{2, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web118.jpg", 1)); //GT-new_tiles_16_for web118.jpg
        tiles.add(new Drill(new int[]{2, 0, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web119.jpg", 1)); //GT-new_tiles_16_for web119.jpg
        tiles.add(new Drill(new int[]{2, 0, 0, 3}, -1, -1, null,"GT-new_tiles_16_for web120.jpg", 1)); //GT-new_tiles_16_for web120.jpg
        tiles.add(new Drill(new int[]{2, 0, 1, 0}, -1, -1, null,"GT-new_tiles_16_for web121.jpg", 1)); //GT-new_tiles_16_for web121.jpg
        tiles.add(new Drill(new int[]{2, 0, 1, 3}, -1, -1, null,"GT-new_tiles_16_for web122.jpg", 1)); //GT-new_tiles_16_for web122.jpg
        tiles.add(new Drill(new int[]{2, 0, 2, 2}, -1, -1, null,"GT-new_tiles_16_for web123.jpg", 1)); //GT-new_tiles_16_for web123.jpg
        tiles.add(new Drill(new int[]{3, 0, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web124.jpg", 1)); //GT-new_tiles_16_for web124.jpg
        tiles.add(new Drill(new int[]{3, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web125.jpg", 1)); //GT-new_tiles_16_for web125.jpg

        tiles.add(new Drill(new int[]{0, 0, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web126.jpg", 2)); //GT-new_tiles_16_for web126.jpg
        tiles.add(new Drill(new int[]{0, 0, 0, 2}, -1, -1, null,"GT-new_tiles_16_for web127.jpg", 2)); //GT-new_tiles_16_for web127.jpg
        tiles.add(new Drill(new int[]{0, 0, 1, 3}, -1, -1, null,"GT-new_tiles_16_for web128.jpg", 2)); //GT-new_tiles_16_for web128.jpg
        tiles.add(new Drill(new int[]{0, 0, 3, 0}, -1, -1, null,"GT-new_tiles_16_for web129.jpg", 2)); //GT-new_tiles_16_for web129.jpg
        tiles.add(new Drill(new int[]{0, 0, 3, 2}, -1, -1, null,"GT-new_tiles_16_for web130.jpg", 2)); //GT-new_tiles_16_for web130.jpg
        tiles.add(new Drill(new int[]{1, 0, 1, 2}, -1, -1, null,"GT-new_tiles_16_for web131.jpg", 2)); //GT-new_tiles_16_for web131.jpg
        tiles.add(new Drill(new int[]{1, 0, 2, 0}, -1, -1, null,"GT-new_tiles_16_for web132.jpg", 2)); //GT-new_tiles_16_for web132.jpg
        tiles.add(new Drill(new int[]{2, 0, 0, 3}, -1, -1, null,"GT-new_tiles_16_for web133.jpg", 2)); //GT-new_tiles_16_for web133.jpg
        tiles.add(new Drill(new int[]{2, 0, 2, 1}, -1, -1, null,"GT-new_tiles_16_for web134.jpg", 2)); //GT-new_tiles_16_for web134.jpg
        tiles.add(new Drill(new int[]{3, 0, 0, 0}, -1, -1, null,"GT-new_tiles_16_for web135.jpg", 2)); //GT-new_tiles_16_for web135.jpg
        tiles.add(new Drill(new int[]{3, 0, 0, 1}, -1, -1, null,"GT-new_tiles_16_for web136.jpg", 2)); //GT-new_tiles_16_for web136.jpg

        addAllTilesToFaceDown(tiles);
        shuffleTiles();
    }

    /**
     * Adds a collection of tiles to both the full tile list and the face-down pile.
     *
     * @param tiles the tiles to add to the face-down stack
     */
    public void addAllTilesToFaceDown(List<Tile> tiles) {
        allTiles.addAll(tiles);
        faceDownTiles.addAll(tiles);
    }

    /**
     * Shuffles the face-down tile deck using the internal random generator.
     * <p>
     * This should be called after all tiles are added.
     */
    public void shuffleTiles() {
        Collections.shuffle(this.faceDownTiles, random);
    }

    /**
     * Draws and removes the top tile from the face-down deck.
     *
     * @return the drawn tile, or {@code null} if the deck is empty
     */
    public Tile drawTileFromFaceDown() {
        if (!faceDownTiles.isEmpty()) {
            Tile tile = faceDownTiles.get(0);
            faceDownTiles.remove(0);
            return tile;
        }
        return null; // mazzo finito
    }

    /**
     * Adds a tile to the face-up set on the table (visible to all players).
     *
     * @param tile the tile to reveal
     */
    public void addToFaceUp(Tile tile) {
        if (tile != null) {
            faceUpTiles.add(tile);
        }
    }


    /**
     * Returns the full list of all tiles (both face-up and face-down).
     *
     * @return the list of all tiles in the game
     */
    public List<Tile> getAllTiles(){
        return this.allTiles; }

    /**
     * Returns the list of tiles currently face-up on the table.
     *
     * @return the visible tiles
     */
    public List<Tile> getFaceUpTiles() {
        return this.faceUpTiles;
    }


    /**
     * Returns the list of tiles that are still face-down (undrawn).
     *
     * @return the hidden tiles
     */
    public List<Tile> getFaceDownTiles() {
        return this.faceDownTiles;
    }

    /**
     * Checks if there are any tiles left in the face-down deck.
     *
     * @return {@code true} if at least one tile remains, {@code false} otherwise
     */
    public boolean hasFaceDownTiles() {
        return !faceDownTiles.isEmpty();
    }


    /**
     * Checks if there are any face-up tiles on the table.
     *
     * @return {@code true} if any tiles are visible, {@code false} otherwise
     */
    public boolean hasFaceUpTiles() {
        return !faceUpTiles.isEmpty();
    }

    /**
     * Returns the list of all rockets currently active on the game board.
     * <p><b>Note:</b> This is a legacy alias of {@link #getRockets()} and may be removed.</p>
     *
     * @return list of rockets from the board
     */
    public List<Rocket> getPlayers() {
        return gameBoard.getRocketArray();
    }

    /**
     * Returns the list of all player rockets currently on the game board.
     *
     * @return list of player rockets
     */
    public List<Rocket> getRockets() {
        return gameBoard.getRocketArray();
    }

    /**
     * Searches for a player by their nickname.
     *
     * @param nickname the name of the player
     * @return the matching {@link Player} instance
     * @throws NoSuchElementException if no player with that nickname is found
     */
    public Player getPlayerByNickname(String nickname) {
        for (Player p : players) {
            if (p.getNickname().equals(nickname)) {
                return p;
            }
        }
        throw new NoSuchElementException("No player found with nickname: " + nickname);
    }

    /**
     * Validates whether a chosen maximum number of players is within the allowed bounds (2–4).
     *
     * @param chosenMaxPlayers the number to check
     * @return {@code true} if valid, {@code false} otherwise
     */
    public boolean isInBounds(int chosenMaxPlayers){
        return chosenMaxPlayers >= 2 && chosenMaxPlayers <= 4;
    }


    /**
     * Sets the maximum number of players allowed in the game.
     *
     * @param chosenMaxPlayers the maximum number of players
     */
    public void setMaxPlayers(int chosenMaxPlayers) {
        this.chosenPlayersNumber = chosenMaxPlayers;
    }

    /**
     * Returns the maximum number of players configured for this game.
     *
     * @return the max player count
     */
    public int getMaxPlayers(){
        return this.chosenPlayersNumber;
    }

    /**
     * Sets the current state of the game (e.g., LOBBY, BUILDING, FLIGHT).
     *
     * @param gameState the new state of the game
     */
    public void setGameState(GameState gameState){
        this.gameState = gameState;
    }

    /**
     * Returns the shared gameboard instance.
     *
     * @return the gameboard used in this match
     */
    public Gameboard getBoard() {
        return this.gameBoard;
    }

    /**
     * Creates and initializes the gameboard with one rocket per player.
     * <p>
     * The rockets are not yet placed on the board but are linked to their respective players.
     * </p>
     */
    public void initializeGameBoard() {
        List<Rocket> rockets = new ArrayList<>();
        for (Player player : players) {
            rockets.add(player.getMyRocket());
        }
        this.gameBoard = new Gameboard(this.controller.isLearningFlight(), rockets, controller);

        System.out.println("Game board initialized.");
    }


    /**
     * Initializes the card deck for the game, based on the current game mode.
     * <p>
     * If not in learning mode, also builds subdecks from the main deck.
     * </p>
     */
    public void initializeDeck() {
        this.deckGame = new Deck(this.controller.isLearningFlight());

        // Additional setup for the deck, such as shuffling, setting up sub-decks, etc.
        if(!this.controller.isLearningFlight()){
            deckGame.create4SubDecks();
        }
        getBoard().setDeck(deckGame);

        System.out.println("Deck initialized.");
    }

    /**
     * Creates and adds a new player with the given nickname.
     * <p>
     * Assigns a random color, initializes the board with a central housing unit,
     * and links the player to their rocket and board.
     * </p>
     *
     * @param nickname the chosen nickname of the player
     * @return the created {@link Player} object
     */
    public Player newPlayer(String nickname) {
        //randomly assigning a color
        List<String> availableColors = getAvailableColors();
        Random random = new Random();
        String color = availableColors.get(random.nextInt(availableColors.size()));

        //Setting the parameters
        Double score = 0.0;
        PlayerBoard myBoard = new PlayerBoard(null, controller);
        myBoard.setPosVietate(controller.isLearningFlight());
        //central housing unit
        String[] fixedTilePaths = {
                "GT-new_tiles_16_for web33.jpg",
                "GT-new_tiles_16_for web34.jpg",
                "GT-new_tiles_16_for web52.jpg",
                "GT-new_tiles_16_for web61.jpg"
        };
        int i = switch (color) {
            case "RED" -> 2;
            case "YELLOW" -> 3;
            case "BLUE" -> 0;
            case "GREEN" -> 1;
            default -> -1;
        };
        myBoard.addTile(new CentralHousingUnit(new int[]{3,3,3,3}, 7, 7, myBoard, fixedTilePaths[i]), 7, 7);

        Rocket myRocket = new Rocket(null);

        // Create a new player with the required parameters
        Player player = new Player(nickname, score, color, myBoard, myRocket);
        myRocket.setRocketPlayer(player);
        myBoard.setPlayer(player);

        controller.update(new GenericConfirmationMessage(nickname, false,"Your color is " + color));

        // Add the newly created player to the players list
        players.add(player);
        this.numPlayers++;
        return player;
    }

    /**
     * Returns a list of colors that are not yet taken by players.
     *
     * @return list of available colors (RED, BLUE, GREEN, YELLOW)
     */
    public List<String> getAvailableColors() {
        List<String> allColors = new ArrayList<>(List.of("RED", "BLUE", "GREEN", "YELLOW"));
        for (Player p : players) {
            allColors.remove(p.getColor());
        }
        return allColors;
    }


    /**
     * Checks if a given nickname is already taken in the lobby.
     *
     * @param username the nickname to check
     * @return true if already taken, false otherwise
     */
    public boolean isNicknameTaken(String username) {
        return lobby.stream().anyMatch(nick -> nick.equalsIgnoreCase(username));
    }

    /**
     * Adds a nickname to the lobby, if space is available.
     *
     * @param nickname the nickname to add
     */
    public void addToLobby(String nickname) {
        lobby.add(nickname);
    }

    /**
     * Checks if the lobby is full based on the max number of players chosen.
     *
     * @return true if full, false otherwise
     */
    public boolean checkFullLobby() {
        return lobby.size() == chosenPlayersNumber;
    }

    /**
     * Converts all players in the lobby into actual {@link Player} objects in the game.
     *
     * @throws Exception if the lobby is not yet full
     */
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

    /**
     * Checks whether a nickname string is valid.
     * <p>
     * A valid nickname must be 3 to 15 characters long and contain only letters, digits, or underscores.
     * </p>
     *
     * @param nickname the nickname to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidNickname(String nickname) {
        return nickname != null && nickname.matches("^[a-zA-Z0-9_]{3,15}$");
    }

    /**
     * Returns the current number of players in the lobby.
     *
     * @return number of lobby participants
     */
    public int getLobbySize() {
        return this.lobby != null ? this.lobby.size() : 0;
    }

    /**
     * Returns the number of players currently added to the game.
     *
     * @return number of players
     */
    public int getNumPlayers()
    {
        return this.numPlayers;
    }

    /**
     * Assigns a new gameboard to the game (replaces the current one).
     *
     * @param gameBoard the gameboard to use
     */
    public void setGameBoard(Gameboard gameBoard)
    {
        this.gameBoard=gameBoard;
    }

    /**
     * Returns the list of all player objects currently in the game.
     *
     * @return list of players
     */
    public ArrayList<Player> getPlayersList() {
        return this.players;
    }

    /**
     * Returns the list of all nicknames currently in the lobby.
     *
     * @return list of lobby names
     */
    public List<String> getLobby() {
        return this.lobby;
    }

}