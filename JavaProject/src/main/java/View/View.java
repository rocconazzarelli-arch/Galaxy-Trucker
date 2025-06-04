package View;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import Controller.Controller;
import Message.UpdateShipMessage;
import Model.*;


/**
 * This interface represents all the methods for the specific views. Every type of view (CLI, GUI with Swing/JavaFX,
 * virtual views on the server...) must implement this interface.
 */
public interface View {
    String askNickname() throws IOException;
    void askPlayersNumber();
    void showLoginResponse(boolean validNickname, boolean connectionEstablished);
    void askWhichPlanet(String sender, List<Integer> availablePlanets);
    void askCargoPlacement(String sender, int cargo, Controller controller);
    void showGenericMessage(String genericMessage);
    void showPlayersList(List<String> players);
    void showScoreBoard(Map<String, Integer> scoreBoardMap);
    void askTileDecision(String sender, Tile tile); // PLACE, DISCARD, RESERVE
    void askTilePlacement(String sender, Tile tile);
    void askDrawCard(String sender);
    void askExplore(String sender);
    void askUseBatteryShield(String sender, int direction);
    void askUseBatteryDrill(String sender);
    void askUseBatteryHeater(String sender);
    void askPassengerType(String sender, int row, int col);
    void startBuildPhase(int hourglassTime, int maxFlips);
    void startFlightPhase();
    void showModelUpdate();
    void askReEnterGame(String nickname);
    void showFirstPlayerMessage(String message);
    void showWinner(String winnerName, double score);

    void askBatteryTile(String sender, Controller controller);

    void askPassengerTile(String sender, Controller controller);

    void askLearningFlight();

    void askNicknameControl();

    void askKeepCargo(String sender, int cargoType);

    void askRetire(String sender);

    void firstPlayerCommunication(String sender);

    void playersLobbyUpdate(ArrayList<String> lobby);

    void updateShip(UpdateShipMessage updateShipmsg);

    void printShipRepresentation(String shipRepresentation);

    void simulateBuildingPhaseActions();
}


