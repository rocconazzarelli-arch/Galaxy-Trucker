package View;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import Model.*;
import View.GuiRunner.GUI.Gui;
import javafx.stage.Stage;
/**
 *
 */

/**
 * This interface represents all the methods for the specific views. Every type of view (CLI, GUI with Swing/JavaFX,
 * virtual views on the server...) must implement this interface.
 */
public interface View {

    /**
     * Sets the nickname of the client connection.
     *
     * @param new_nickname the new nickname to associate with this connection
     */

    void maxPlayerReached(String message);
    void setNicknameConnection(String new_nickname);
    /**
     * Asks the user to input their nickname.
     *
     * @return the nickname entered by the user
     * @throws IOException if an input/output error occurs
     */
    String askNickname() throws IOException;
    /**
     * Informs the user they are the first player and will choose game settings.
     *
     * @param firstPlayer the nickname of the first player
     */
    void firstPlayerCommunication(String firstPlayer);
    /**
     * Displays the updated list of players currently in the lobby.
     *
     * @param users list of nicknames in the lobby
     */
    void playersLobbyUpdate(List<String> users);
    /**
     * Asks the first player to choose the number of players for the game.
     */
    void askPlayersNumber();
    /**
     * Asks the player whether they want to enable learning flight mode.
     */
    void askLearningFlight();
    /**
     * Asks the player to confirm their nickname selection.
     */
    void askNicknameControl();
    /**
     * Prompts the user with a tile decision: Place, Discard, or Reserve.
     *
     * @param sender     the player making the decision
     * @param tile       the tile image path
     * @param connectors the tile's connectors as an array
     */
    void askTileDecision(String sender, String tile, int[] connectors);
    /**
     * Prompts the user to place a tile on the board.
     *
     * @param sender     the player placing the tile
     * @param tile       the tile image path
     * @param connectors the tile's connectors as an array
     */
    void askTilePlacement(String sender, String tile, int[] connectors);
    /**
     * Updates the ship boards of all players.
     *
     * @param nickname   list of player nicknames
     * @param matrix     tile matrix for each player
     * @param batteries  battery count for each player
     * @param cargo      cargo count for each player
     * @param passengers passenger count for each player
     * @param aliens     alien count for each player
     * @param points     points for each player
     */
    void updateShip(List<String> nickname, Map<String, TileInfo[][]> matrix, Map<String, Integer>  batteries, Map<String, Integer>  cargo, Map<String, Integer>  passengers, Map<String, Integer>  aliens, Map<String, Double> points);
    /**
     * Displays a text-based representation of the ship.
     *
     * @param shipRepresentation the string representation of the ship
     */
    void printShipRepresentation(String shipRepresentation);
    /**
     * Asks the user which type of passenger they want to place (human or alien).
     *
     * @param sender the nickname of the player
     * @param row    the row coordinate on the board
     * @param col    the column coordinate on the board
     */
    void askPassengerType(String sender, int row, int col);
    /**
     * Prompts the player to draw a card.
     *
     * @param sender the nickname of the player
     */
    void askDrawCard(String sender);
    /**
     * Asks the player if they want to reveal a drawn card.
     *
     * @param sender           the nickname of the player
     * @param cardString       the description of the card
     * @param cardImageString  the image path of the card
     * @param cardID           the ID of the card
     */
    void askShowCard(String sender, String cardString, String cardImageString, int cardID);
    /**
     * Prompts the player if they wish to retire from the mission.
     *
     * @param sender the nickname of the player
     */
    void askRetire(String sender);
    /**
     * Prompts the player to explore.
     *
     * @param sender the nickname of the player
     */
    void askExplore(String sender);
    /**
     * Prompts the player to choose which planet to land on.
     *
     * @param sender           the nickname of the player
     * @param availablePlanets list of planet IDs
     * @param planetCargo      cargo values on each planet
     */
    void askWhichPlanet(String sender, List<Integer> availablePlanets, List<List<Integer>> planetCargo);
    /**
     * Prompts the player to select a battery tile to activate.
     *
     * @param sender the nickname of the player
     */
    void askBatteryTile(String sender);

    /**
     * Prompts the player to choose a passenger tile.
     *
     * @param sender the nickname of the player
     */
    void askPassengerTile(String sender);

    /**
     * Asks the player whether to keep a given cargo item.
     *
     * @param sender the nickname of the player
     * @param cargo  the cargo value
     */
    void askKeepCargo(String sender, int cargo);
    /**
     * Asks the player where to place a cargo item.
     *
     * @param sender the nickname of the player
     * @param cargo  the cargo value
     */
    void askCargoPlacement(String sender, int cargo);
    /**
     * Prompts the player to use a battery-powered shield in a given direction.
     *
     * @param sender    the nickname of the player
     * @param direction the direction of the shield activation
     */
    void askUseBatteryShield(String sender, int direction);
    /**
     * Prompts the player to activate a battery-powered drill.
     *
     * @param sender the nickname of the player
     */
    void askUseBatteryDrill(String sender);
    /**
     * Prompts the player to activate a battery-powered heater.
     *
     * @param sender the nickname of the player
     */
    void askUseBatteryHeater(String sender);
    /**
     * Prompts the player to re-enter the game after disconnection.
     *
     * @param nickname the nickname of the player
     */
    void askReEnterGame(String nickname);
    /**
     * Updates the position of players on the game path.
     *
     * @param pathArray an array representing the game path and player positions
     */
    void updatePosition(String[] pathArray);
    /**
     * Displays the winner and their score at the end of the game.
     *
     * @param winnerName   the name of the winning player
     * @param score        the final score of the winner
     * @param finalScores  a map of all players and their final scores
     */
    void showWinner(String winnerName, double score, Map<String, Double> finalScores);
    /**
     * Starts the build phase, with or without time constraints.
     *
     * @param hourglassTime  the total time allowed in seconds
     * @param maxFlips       the number of allowed hourglass flips
     * @param faceDownTiles  the list of available tiles to draw
     * @param playerArray    the list of player nicknames
     * @param playerColor    the current player's color
     */
    void startBuildPhase(int hourglassTime, int maxFlips, List<String> faceDownTiles, List<String> playerArray, String playerColor );
    /**
     * Initiates the flight phase, presenting the ship states and setup.
     *
     * @param pathArray        the path layout
     * @param players          the list of players
     * @param matrix           ship matrix per player
     * @param batteries        battery levels per player
     * @param cargo            cargo values per player
     * @param passengers       passenger count per player
     * @param aliens           alien count per player
     * @param points           current points per player
     * @param isLearningFlight true if in tutorial mode
     */
    void startFlightPhase(String[] pathArray, List<String> players, Map<String, TileInfo[][]> matrix, Map<String, Integer> batteries, Map<String, Integer> cargo, Map<String, Integer> passengers, Map<String, Integer> aliens, Map<String, Double> points, boolean isLearningFlight);
    /**
     * Updates the available face-up tile list by removing a tile.
     *
     * @param tileToRemove the tile that was taken or discarded
     */
    void updateFaceTileLists(String tileToRemove);
    /**
     * Updates the GUI with a new tile placed by a player.
     *
     * @param nickname the player who placed the tile
     * @param tileToAdd the tile image path
     * @param row       the row on the board
     * @param column    the column on the board
     */
    void updatePlayerBoardTileGui(String nickname,String tileToAdd, int row, int column);
    /**
     * Starts the hourglass countdown timer in the GUI.
     */
    void startGuiHourglassTimer();
    /**
     * Prompts the player to select a tile index from their reserve stock.
     */
    void askStockIndex();
    /**
     * Prompts the player to choose a face-up tile from the shared pool.
     */
    void askFaceUpIndex();
    /**
     * Simulates the available actions during the build phase.
     *
     * @param isLearningFlight true if the build phase is untimed (tutorial mode)
     */
    void simulateBuildingPhaseActions(boolean isLearningFlight);
    /**
     * Adds a tile to the list of face-up tiles in the pool.
     *
     * @param tilePath the path of the tile image
     */
    void addFaceUpTile(String tilePath);
    /**
     * Displays a confirmation message to the player.
     *
     * @param gui     true if the message is in GUI mode
     * @param message the confirmation text
     */
    void genericConfirmation(boolean gui, String message);
    /**
     * Displays an error message to the player.
     *
     * @param gui     true if the message is in GUI mode
     * @param message the error message to display
     */
    void genericError(boolean gui, String message);
}


