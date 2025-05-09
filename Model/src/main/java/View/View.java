package View;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import Model.*;


/**
 * This interface represents all the methods for the specific views. Every type of view (CLI, GUI with Swing/JavaFX,
 * virtual views on the server...) must implement this interface.
 */
public interface View {
    // Initial setup and login
    String askNickname() throws IOException;
    void askPlayersNumber();
    void showLoginResponse(boolean validNickname, boolean connectionEstablished);

    void askCargoPlacement(String sender, int cargo);

    void showGenericMessage(String genericMessage);
    void showPlayersList(List<String> players);
    void showScoreBoard(Map<String, Integer> scoreBoardMap);

    // Game screen management
    void switchToWaitingRoom();
    void switchToGameRoom();

    // Core actions
    //void askColumnAndPositions();

    // Galaxy Trucker-specific runtime interactions
    void askTileDecision(String sender, Tile tile);                       // PLACE, DISCARD, RESERVE
    void askTilePlacement(String sender, Tile tile);
    void askDrawCard(String sender);
    void askExplore(String sender);
    void askWhichPlanet(String sender, List<String> availablePlanets);
    //void askCargoPlacement(String sender, String cargoType);
    void askBatteryTile(String sender);
    void askPassengerTile(String sender);
    void askUseBatteryShield(String sender, int direction);
    void askUseBatteryDrill(String sender);
    void askUseBatteryHeater(String sender);
    void askPassengerType(String sender);

    void startBuildPhase(int hourglassTime, int maxFlips);
    void startFlightPhase();

    void showModelUpdate();

    void askColor(String sender, List<String> availableColors);
    void askReEnterGame(String nickname);
    void showFirstPlayerMessage(String message);
    void showWinner(String winnerName, int score);
}


