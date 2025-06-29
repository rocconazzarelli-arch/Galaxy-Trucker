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
 * This interface represents all the methods for the specific views. Every type of view (CLI, GUI with Swing/JavaFX,
 * virtual views on the server...) must implement this interface.
 */
public interface View {


    void maxPlayerReached(String message);
    void setNicknameConnection(String new_nickname);
    String askNickname() throws IOException;
    void firstPlayerCommunication(String firstPlayer);
    void playersLobbyUpdate(List<String> users);
    void askPlayersNumber();
    void askLearningFlight();
    void askNicknameControl();
    void showLoginResponse(boolean validNickname, boolean connectionEstablished);
    void showPlayersList(List<String> players);
    void askTileDecision(String sender, String tile, int[] connectors); // PLACE, DISCARD, RESERVE
    void askTilePlacement(String sender, String tile, int[] connectors);
    void updateShip(List<String> nickname, Map<String, TileInfo[][]> matrix, Map<String, Integer>  batteries, Map<String, Integer>  cargo, Map<String, Integer>  passengers, Map<String, Integer>  aliens, Map<String, Double> points);
    void printShipRepresentation(String shipRepresentation);
    void askPassengerType(String sender, int row, int col);
    void askDrawCard(String sender);
    void askShowCard(String sender, String cardString, String cardImageString, int cardID);
    void askRetire(String sender);
    void askExplore(String sender);
    void askWhichPlanet(String sender, List<Integer> availablePlanets, List<List<Integer>> planetCargo);
    void askBatteryTile(String sender);
    void askPassengerTile(String sender);
    void askKeepCargo(String sender, int cargo);
    void askCargoPlacement(String sender, int cargo);
    void askUseBatteryShield(String sender, int direction);
    void askUseBatteryDrill(String sender);
    void askUseBatteryHeater(String sender);
    void askReEnterGame(String nickname);
    void updatePosition(String[] pathArray);
    void showModelUpdate();
    void showFirstPlayerMessage(String message);
    void showWinner(String winnerName, double score, Map<String, Double> finalScores);

    void showScoreBoard(Map<String, Integer> scoreBoardMap);
    void startBuildPhase(int hourglassTime, int maxFlips, List<String> faceDownTiles, List<String> playerArray, String playerColor );
    void startFlightPhase(String[] pathArray, List<String> players, Map<String, TileInfo[][]> matrix, Map<String, Integer> batteries, Map<String, Integer> cargo, Map<String, Integer> passengers, Map<String, Integer> aliens, Map<String, Double> points, boolean isLearningFlight);
    void updateFaceTileLists(String tileToRemove);
    void updatePlayerBoardTileGui(String nickname,String tileToAdd, int row, int column);
    void startGuiHourglassTimer();

    void askStockIndex();
    void askFaceUpIndex();
    void simulateBuildingPhaseActions(boolean isLearningFlight);

    void addFaceUpTile(String tilePath);
    void genericConfirmation(boolean gui, String message);
    void genericError(boolean gui, String message);
}


