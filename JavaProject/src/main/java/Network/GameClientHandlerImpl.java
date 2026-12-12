package Network;

import Message.*;
import View.GuiRunner.GUI.Gui;
import View.TUI.*;
import View.View;
import javafx.application.Platform;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;

import static Message.MessageType.ASK_BATTERY_TILE;
//
/**
 * Implementation of the {@link GameClientHandler} interface that processes all incoming messages from the server.
 *
 * This class acts as the main entry point on the client side for handling messages received over the network,
 * either via RMI or socket. Each message is delegated to the appropriate method on the {@link View} instance,
 * which could be a TUI or GUI, depending on the client configuration.
 */

    public class GameClientHandlerImpl implements GameClientHandler, Serializable {
    private final View myView;

    /**
     * Constructs a GameClientHandlerImpl.
     *
     * @param view the view instance (TUI or GUI) used to display prompts and updates to the player
     */
    public GameClientHandlerImpl (View view) {
        this.myView = view;
    }


    /**
     * Processes the received message and calls the appropriate method on the View.
     * The handling logic is based on the {@link MessageType} of the received message.
     *
     * @param message the message received from the server
     */

    @Override
    public void handleMessage(Message message) {


        switch (message.getType()) {

            //Messages with an answer
            case ASK_BATTERY_TILE:
                AskBatteryTileMessage batteryMsg = (AskBatteryTileMessage) message;
                myView.askBatteryTile(batteryMsg.getSender());
                break;


            case ASK_CARGO_TILE:
                AskCargoPlacementMessage cargoMsg = (AskCargoPlacementMessage) message;
                myView.askCargoPlacement(cargoMsg.getSender(), cargoMsg.getCargoType());
                break;

            case ASK_PASSENGER_TILE:
                AskPassengerTileMessage passMsg = (AskPassengerTileMessage) message;
                myView.askPassengerTile(passMsg.getSender());
                break;

            case ASK_MAX_PLAYER :
                AskMaxPlayersMessage Maxmsg = (AskMaxPlayersMessage) message;
                myView.askPlayersNumber();
                break;
            case ASK_LEARNING_FLIGHT:
                AskLearningFlightMessage learningFlightMsg = (AskLearningFlightMessage) message;
                myView.askLearningFlight();
                break;

            case ASK_PASSENGER_TYPE:
                AskPassengerTypeMessage askMsg = (AskPassengerTypeMessage) message;
                myView.askPassengerType(askMsg.getSender(), askMsg.getRow(), askMsg.getColumn());
                break;

            case ASK_TILE_DECISION:
                System.out.println("Reached the handler");
                AskTileDecisionMessage askTileDecisionMessage = (AskTileDecisionMessage) message;
                myView.askTileDecision(askTileDecisionMessage.getSender(), askTileDecisionMessage.getTile(), askTileDecisionMessage.getConnectors());
                break;

            case ASK_TILE_PLACEMENT:
                AskTilePlacementMessage placementMsg = (AskTilePlacementMessage) message;
                myView.askTilePlacement(placementMsg.getSender(), placementMsg.getTile(), placementMsg.getConnectors());
                break;


            case ASK_WHICH_PLANET:
                AskWhichPlanetMessage whichPlanetMsg = (AskWhichPlanetMessage) message;
                myView.askWhichPlanet(whichPlanetMsg.getSender(), whichPlanetMsg.getAvailablePlanets(), whichPlanetMsg.getCargo());
                break;

            case ASK_NICKNAME:
                AskNicknameMessage nicknameMsg = (AskNicknameMessage) message;
                myView.askNicknameControl();
                break;

            case ASK_STOCKINDEX:
                myView.askStockIndex();
                break;

            case ASK_FACEUPINDEX:
                myView.askFaceUpIndex();
                break;


            //Yes/NO messages

            case ASK_EXPLORE:

                AskExploreMessage exploreMsg = (AskExploreMessage) message;
                myView.askExplore(exploreMsg.getSender());
                break;

            case ASK_KEEP_CARGO:
                AskKeepCargoMessage keepCargoMsg = (AskKeepCargoMessage) message;
                myView.askKeepCargo(keepCargoMsg.getSender(), keepCargoMsg.getCargoType());
                break;

            case ASK_RETIRE:
                AskRetireMessage retireMsg = (AskRetireMessage) message;
                myView.askRetire(retireMsg.getSender());
                break;

            case ASK_USE_BATTERY_SHIELD:

                AskUseBatteryShieldMessage shieldMsg = (AskUseBatteryShieldMessage) message;
                myView.askUseBatteryShield(shieldMsg.getSender(), shieldMsg.getDirection());
                break;

            case ASK_USE_BATTERY_DRILL:

                AskUseBatteryDrillMessage drillMsg = (AskUseBatteryDrillMessage) message;
                myView.askUseBatteryDrill(drillMsg.getSender());
                break;

            case ASK_USE_BATTERY_HEATER:

                AskUseBatteryHeaterMessage heaterMsg = (AskUseBatteryHeaterMessage) message;
                myView.askUseBatteryHeater(heaterMsg.getSender());
                break;

            case ASK_DRAW_CARD:

                AskDrawCardMessage drawMsg = (AskDrawCardMessage) message;
                myView.askDrawCard(drawMsg.getSender());
                break;

            case ASK_SHOW_CARD:
                AskShowCardMessage cardMsg = (AskShowCardMessage) message;
                myView.askShowCard(cardMsg.getSender(), cardMsg.getCardString(), cardMsg.getCardImageString(), cardMsg.getCardID());
                break;

            case START_FLIGHT_PHASE:
                StartFlightPhaseMessage flightMsg = (StartFlightPhaseMessage) message;
                myView.startFlightPhase(flightMsg.getPath(), flightMsg.getPlayers(), flightMsg.getMatrix(), flightMsg.getBatteries(), flightMsg.getCargo(), flightMsg.getPassengers(), flightMsg.getAliens(), flightMsg.getPoints(), flightMsg.isLearningFlight());
                break;


            case START_BUILD_PHASE:
                StartBuildPhaseMessage msg = (StartBuildPhaseMessage) message;
                if (msg.getHourglassTime() != 0 && msg.getMaxFlips() != 0) {
                    myView.startBuildPhase(msg.getHourglassTime(), msg.getMaxFlips(), msg.getFaceDownTiles(), msg.getPlayerArray(), msg.getColor());
                } else {
                    System.out.println("🔧 Build Phase has started! You don't have a time limit, the flight will start when each player is done building their ship.");
                }
                break;
            case UPDATE_TILE:
                UpdateTileMessage updateMsg = (UpdateTileMessage) message;
                myView.updateFaceTileLists(updateMsg.getTileToRemove());
                break;
            /**
             case UPDATE_PLAYERBOARD:
             PlayerBoardTileGuiMessage playerBoardMsg = (PlayerBoardTileGuiMessage) message;
             myView.updatePlayerBoardTileGui(playerBoardMsg.getSender(), playerBoardMsg.getTileToAdd(), playerBoardMsg.getRow(), playerBoardMsg.getCol());
             break; **/

            case MAXPLAYERREACHED:
                myView.setNicknameConnection(((NewNicknameUpdate)message).getNew_username());
                break;

            case NEWNICKNAME:
                myView.setNicknameConnection(((NewNicknameUpdate)message).getNew_username());
                break;

            case UPDATE_PLAYERBOARD:
                PlayerBoardTileGuiMessage playerBoardMsg = (PlayerBoardTileGuiMessage) message;
                myView.updatePlayerBoardTileGui(
                        playerBoardMsg.getSender(),
                        playerBoardMsg.getTileToAdd(),
                        playerBoardMsg.getRow(),
                        playerBoardMsg.getCol()
                );
                break;

            case PLACED_TILE_GUI:
                PlacedTileGuiMessage placed = (PlacedTileGuiMessage) message;
                myView.updatePlayerBoardTileGui(
                        placed.getSender(),
                        placed.getPlacedTileId(),
                        placed.getRow(),
                        placed.getCol()
                );
                break;

            case FLIP_HOURGLASS:
                System.out.println("[CLIENT] FLIP_HOURGLASS received → startGuiHourglassTimer()");
                myView.startGuiHourglassTimer();
                break;

//            case START_GAME:
//                StartGameMessage startGameMsg = (StartGameMessage) message;
//                //
//                break;

            case JOIN_GAME:
                JoinGameMessage joinGameMsg = (JoinGameMessage) message;
                //
                break;

            case FIRST_PLAYER_MESSAGE:
                FirstPlayerMessage Firstmsg = (FirstPlayerMessage) message;
                myView.firstPlayerCommunication(Firstmsg.getSender());
                break;

            case WINNER:
                WinnerMessage Winnermsg = (WinnerMessage) message;
                myView.showWinner(Winnermsg.getWinnerName(), Winnermsg.getScore(), Winnermsg.getAllScores());
                break;

            case SHOW_LOBBY:
                ShowLobbyMessage Lobbymsg = (ShowLobbyMessage) message;
                ArrayList<String> lobby = Lobbymsg.getLobbyPlayers();
                myView.playersLobbyUpdate(lobby);
                break;

            case UPDATE_SHIP:
                UpdateShipMessage UpdateShipmsg = (UpdateShipMessage) message;
                myView.updateShip(UpdateShipmsg.getNickname(), UpdateShipmsg.getShipGrid(), UpdateShipmsg.getBatteries(), UpdateShipmsg.getCargo(), UpdateShipmsg.getPassengers(), UpdateShipmsg.getAliens(), UpdateShipmsg.getPoints());
                break;

            case PRINT_SHIP:
                PrintShipMessage shipMessage = (PrintShipMessage) message;
                myView.printShipRepresentation(shipMessage.getShipRepresentation());
                break;

            case UPDATE_POSITION:
                UpdateRocketPositionsMessage UpdatePosMsg = (UpdateRocketPositionsMessage) message;
                myView.updatePosition(UpdatePosMsg.getPath());
                break;

            case ASK_RE_ENTER_GAME:
                AskReEnterGameMessage ReEntermsg = (AskReEnterGameMessage) message;
                myView.askReEnterGame(ReEntermsg.getSender());
                break;

            case GENERIC_CONFIRMATION:
                GenericConfirmationMessage confirmationMsg = (GenericConfirmationMessage) message;
                myView.genericConfirmation(confirmationMsg.isGui(), confirmationMsg.getConfirmationMessage());
                System.out.println(((GenericConfirmationMessage) message).getConfirmationMessage());
                break;

            case GENERIC_ERROR:
                GenericErrorMessage errorMsg = (GenericErrorMessage) message;
                myView.genericError(errorMsg.isGui(), errorMsg.getErrorMessage());
                System.out.println("[ERROR] " + message.getSender() + ": " + ((GenericErrorMessage) message).getPayload());
                break;

            case SIMULATION:
                SimulationMessage simulazioneMessage = (SimulationMessage) message;
                myView.simulateBuildingPhaseActions(simulazioneMessage.getBoolean());
                break;


            case ADD_FACEUP_TILE:
                AddFaceUpTileMessage msg1 = (AddFaceUpTileMessage) message;
                myView.addFaceUpTile(msg1.getTilePath());
                break;
        }
    }
}

