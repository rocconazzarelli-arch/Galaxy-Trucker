package View;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import Controller.Controller;
import Message.UpdateShipMessage;
import Model.*;
import View.GuiRunner.GUI.Gui;


/**
 * This interface represents all the methods for the specific views. Every type of view (CLI, GUI with Swing/JavaFX,
 * virtual views on the server...) must implement this interface.
 */
public interface View {

    String askNickname() throws IOException;
    void firstPlayerCommunication(String firstPlayer);
    void playersLobbyUpdate(List<String> users);
    void askPlayersNumber();
    void askLearningFlight();
    void askNicknameControl();
    void showLoginResponse(boolean validNickname, boolean connectionEstablished);
    void showPlayersList(List<String> players);
    void askTileDecision(String sender, Tile tile); // PLACE, DISCARD, RESERVE
    void askTilePlacement(String sender, Tile tile);
    void updateShip(UpdateShipMessage msg);
    void printShipRepresentation(String shipRepresentation);
    void askPassengerType(String sender, int row, int col);
    void askDrawCard(String sender);
    void askShowCard(String sender, Card card);
    void askRetire(String sender);
    void askExplore(String sender);
    void askWhichPlanet(String sender, List<Integer> availablePlanets);
    void askBatteryTile(String sender, Controller controller);
    void askPassengerTile(String sender, Controller controller);
    void askKeepCargo(String sender, int cargo);
    void askCargoPlacement(String sender, int cargo, Controller controller);
    void askUseBatteryShield(String sender, int direction);
    void askUseBatteryDrill(String sender);
    void askUseBatteryHeater(String sender);
    void askReEnterGame(String nickname);
    void updatePosition(String[] pathArray);
//
    void showModelUpdate();
    void showFirstPlayerMessage(String message);
    void showWinner(String winnerName, double score, List<Player> players);

    void startFlightPhase(String[] pathArray, List<Player> playerArray, List<Card> cards);

    void showGenericMessage(String genericMessage);
    void showScoreBoard(Map<String, Integer> scoreBoardMap);
    void startBuildPhase(int hourglassTime, int maxFlips, List<Tile> faceDownTiles, List<Player> playerArray);
    void startFlightPhase(String [] pathArray);
    void updateFaceTileLists(String tileToRemove);
    void updatePlayerBoardTileGui(String nickname,String tileToAdd, int row, int column);
    void startGuiHourglassTimer();

    void askStockIndex();
    void askFaceUpIndex();
    void simulateBuildingPhaseActions();

}


