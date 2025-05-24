package Network;

import Message.*;
import View.TUI.*;
import View.*;

import java.io.Serializable;
import java.util.ArrayList;


public class GameClientHandlerImpl implements GameClientHandler, Serializable {
//
    private final TUI myTUI;


    public GameClientHandlerImpl (TUI myTUI)
    {
        this.myTUI = myTUI;
    }


    @Override
    public void handleMessage(Message message) {

//        System.out.println("[DEBUG][ClientHandler] Message received : " + message.getType());


        switch (message.getType()) {

            //Messages with an answer
            case ASK_BATTERY_TILE:
                AskBatteryTileMessage batteryMsg = (AskBatteryTileMessage) message;
                myTUI.askBatteryTile(batteryMsg.getSender(), batteryMsg.getController());

            case ASK_CARGO_TILE:
                AskCargoPlacementMessage cargoMsg = (AskCargoPlacementMessage) message;
                myTUI.askCargoPlacement(cargoMsg.getSender(),cargoMsg.getCargoType(), cargoMsg.getController());
                break;

            case ASK_PASSENGER_TILE:
                AskPassengerTileMessage passMsg = (AskPassengerTileMessage) message;
                myTUI.askPassengerTile(passMsg.getSender(), passMsg.getController());
                break;

            case ASK_MAX_PLAYER :
                AskMaxPlayersMessage Maxmsg = (AskMaxPlayersMessage) message;
                myTUI.askPlayersNumber();
                break;
            case ASK_LEARNING_FLIGHT:
                AskLearningFlightMessage learningFlightMsg = (AskLearningFlightMessage) message;
                myTUI.askLearningFlight();
                break;

            case ASK_PASSENGER_TYPE:
                AskPassengerTypeMessage askMsg = (AskPassengerTypeMessage) message;
                myTUI.askPassengerType(askMsg.getSender(), askMsg.getRow(), askMsg.getColumn());
                break;

            case ASK_TILE_DECISION:
                AskTileDecisionMessage askTileDecisionMessage = (AskTileDecisionMessage)message;
                myTUI.askTileDecision(askTileDecisionMessage.getSender(), askTileDecisionMessage.getTile());
                break;

            case ASK_TILE_PLACEMENT:
                AskTilePlacementMessage placementMsg = (AskTilePlacementMessage) message;
                myTUI.askTilePlacement(placementMsg.getSender(), placementMsg.getTile());
                break;


            case ASK_WHICH_PLANET:
                AskWhichPlanetMessage whichPlanetMsg = (AskWhichPlanetMessage) message;
                myTUI.askWhichPlanet(whichPlanetMsg.getSender(), whichPlanetMsg.getAvailablePlanets());
                break;

            case ASK_NICKNAME:
                AskNicknameMessage nicknameMsg = (AskNicknameMessage) message;
                myTUI.askNicknameControl();
                break;


                //Yes/NO messages

            case ASK_EXPLORE:

                AskExploreMessage exploreMsg = (AskExploreMessage) message;
                myTUI.askExplore(exploreMsg.getSender());
                break;

            case ASK_KEEP_CARGO:
                AskKeepCargoMessage keepCargoMsg = (AskKeepCargoMessage) message;
                myTUI.askKeepCargo(keepCargoMsg.getSender(), keepCargoMsg.getCargoType());
                break;

            case ASK_RETIRE:
                AskRetireMessage retireMsg = (AskRetireMessage) message;
                myTUI.askRetire(retireMsg.getSender());
                break;

            case ASK_USE_BATTERY_SHIELD:

                AskUseBatteryShieldMessage shieldMsg = (AskUseBatteryShieldMessage) message;
                myTUI.askUseBatteryShield(shieldMsg.getSender(), shieldMsg.getDirection());
                break;

            case ASK_USE_BATTERY_DRILL:

                AskUseBatteryDrillMessage drillMsg = (AskUseBatteryDrillMessage) message;
                myTUI.askUseBatteryDrill(drillMsg.getSender());
                break;

            case ASK_USE_BATTERY_HEATER:

                AskUseBatteryHeaterMessage heaterMsg = (AskUseBatteryHeaterMessage) message;
                myTUI.askUseBatteryHeater(heaterMsg.getSender());
                break;

                //UPDATE Messages
            case ASK_DRAW_CARD:

                AskDrawCardMessage drawMsg = (AskDrawCardMessage) message;
                myTUI.askDrawCard(drawMsg.getSender());
                break;


            case START_FLIGHT_PHASE:
                StartFlightPhaseMessage flightMsg = (StartFlightPhaseMessage) message;
                System.out.println("🚀 Flight Phase has started!!");
                break;


            case START_BUILD_PHASE:
                StartBuildPhaseMessage msg = (StartBuildPhaseMessage) message;
                if(msg.getHourglassTime() != 0 && msg.getMaxFlips() != 0) {
                    System.out.println("🔧 Build Phase has started! You have " + msg.getHourglassTime() + " second for each hourglass and " + msg.getMaxFlips() + " flips.");
                }else{ //learning flight
                    System.out.println("🔧 Build Phase has started! You don't have a time limit, the flight will start when each player is done building their ship.");
                }
                break;

            case START_GAME:
                StartGameMessage startGameMsg = (StartGameMessage) message;
                //
                break;

            case JOIN_GAME:
                JoinGameMessage joinGameMsg = (JoinGameMessage) message;
                //
                break;

            case FIRST_PLAYER_MESSAGE :
                FirstPlayerMessage Firstmsg = (FirstPlayerMessage) message;
                myTUI.firstPlayerCommunication(Firstmsg.getSender());
                break;

            case WINNER:
                WinnerMessage Winnermsg = (WinnerMessage) message;
                myTUI.showWinner(Winnermsg.getWinnerName(), Winnermsg.getScore());
                break;

            case SHOW_LOBBY :
                ShowLobbyMessage Lobbymsg = (ShowLobbyMessage) message;
                ArrayList<String> lobby= Lobbymsg.getLobbyPlayers();
                myTUI.playersLobbyUpdate(lobby);
                break;

            case UPDATE_SHIP:
                UpdateShipMessage UpdateShipmsg = (UpdateShipMessage) message;
                myTUI.updateShip(UpdateShipmsg);
                break;

            case PRINT_SHIP:
                PrintShipMessage shipMessage = (PrintShipMessage) message;
                myTUI.printShipRepresentation(shipMessage.getShipRepresentation());
                break;

                //Messaggi in forse

            case ASK_RE_ENTER_GAME :
                AskReEnterGameMessage ReEntermsg = (AskReEnterGameMessage) message;
                myTUI.askReEnterGame(ReEntermsg.getSender());
                break;

            case GENERIC_CONFIRMATION :
                System.out.println(((GenericConfirmationMessage) message).getConfirmationMessage());
                break;

            case GENERIC_ERROR :
                System.out.println("[ERROR] " + message.getSender() + ": " + ((GenericErrorMessage) message).getPayload());
                break;


                //Messaggi per simulazione
            case SIMULAZIONE:
                SimulazioneMessage simulazioneMessage = (SimulazioneMessage) message;
                myTUI.simulateBuildingPhaseActions();
                break;
        }




        }



    }

