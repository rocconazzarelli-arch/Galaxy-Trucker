package Network;

import Message.*;
import View.TUI.*;
import View.*;


public class GameClientHandlerImpl implements GameClientHandler {
//
    private TUI myTUI;


    public GameClientHandlerImpl (TUI myTUI)
    {
        this.myTUI = myTUI;
    }


    @Override
    public void handleMessage(Message message) {

        System.out.println("[DEBUG][ClientHandler] Message received : " + message.getType());


        switch (message.getType()) {

            //Messages with an answer
            case ASK_BATTERY_TILE:

                AskBatteryTileMessage batteryMsg = (AskBatteryTileMessage) message;
                myTUI.askBatteryTile(batteryMsg.getSender());

            case ASK_CARGO_TILE:

                AskCargoPlacementMessage cargoMsg = (AskCargoPlacementMessage) message;
                myTUI.askCargoPlacement(cargoMsg.getSender(),cargoMsg.getCargoType());

            case ASK_PASSENGER_TILE:

                AskPassengerTileMessage passMsg = (AskPassengerTileMessage) message;
                myTUI.askPassengerTile(passMsg.getSender());

            case ASK_MAX_PLAYERS :
                AskMaxPlayersMessage Maxmsg = (AskMaxPlayersMessage) message;
                myTUI.askPlayersNumber();

            case ASK_PASSENGER_TYPE:

                AskPassengerTypeMessage askMsg = (AskPassengerTypeMessage) message;
                myTUI.askPassengerType(askMsg.getSender(), askMsg.getRow(), askMsg.getColumn());

            case ASK_TILE_DECISION:

                AskTileDecisionMessage askTileDecisionMessage = (AskTileDecisionMessage)message;
                myTUI.askTileDecision(askTileDecisionMessage.getSender(), askTileDecisionMessage.getTile());

            case ASK_TILE_PLACEMENT:

                AskTilePlacementMessage placementMsg = (AskTilePlacementMessage) message;
                myTUI.askTilePlacement(placementMsg.getSender(), placementMsg.getTile());


            case ASK_WHICH_PLANET:

                AskWhichPlanetMessage whichPlanetMsg = (AskWhichPlanetMessage) message;
                myTUI.askWhichPlanet(whichPlanetMsg.getSender(), whichPlanetMsg.getAvailablePlanets());


                //Yes/NO messages

            case ASK_EXPLORE:

                AskExploreMessage exploreMsg = (AskExploreMessage) message;
                myTUI.askExplore(exploreMsg.getSender());

            case ASK_KEEP_CARGO:
                AskKeepCargoMessage keepCargoMsg = (AskKeepCargoMessage) message;
                myTUI.askKeepCargo(keepCargoMsg.getSender(), keepCargoMsg.getCargoType());

            case ASK_RETIRE:
                AskRetireMessage retireMsg = (AskRetireMessage) message;
                myTUI.askRetire(retireMsg.getSender());

            case ASK_USE_BATTERY_SHIELD:

                AskUseBatteryShieldMessage shieldMsg = (AskUseBatteryShieldMessage) message;
                myTUI.askUseBatteryShield(shieldMsg.getSender(), shieldMsg.getDirection());

            case ASK_USE_BATTERY_DRILL:

                AskUseBatteryDrillMessage drillMsg = (AskUseBatteryDrillMessage) message;
                myTUI.askUseBatteryDrill(drillMsg.getSender());

            case ASK_USE_BATTERY_HEATER:

                AskUseBatteryHeaterMessage heaterMsg = (AskUseBatteryHeaterMessage) message;
                myTUI.askUseBatteryHeater(heaterMsg.getSender());

                //UPDATE Messages
            case ASK_DRAW_CARD:

                AskDrawCardMessage drawMsg = (AskDrawCardMessage) message;
                myTUI.askDrawCard(drawMsg.getSender());


            case START_FLIGHT_PHASE:
                StartFlightPhaseMessage flightMsg = (StartFlightPhaseMessage) message;
                System.out.println("🚀 Flight Phase has started!!");


            case START_BUILD_PHASE:
                StartBuildPhaseMessage msg = (StartBuildPhaseMessage) message;
                System.out.println("🔧 Build Phase has started!");

            case START_GAME:
                StartGameMessage startGameMsg = (StartGameMessage) message;
                //

            case JOIN_GAME:
                JoinGameMessage joinGameMsg = (JoinGameMessage) message;
                //

            case FIRST_PLAYER_MESSAGE :
                FirstPlayerMessage Firstmsg = (FirstPlayerMessage) message;
                myTUI.firstPlayerCommunication(Firstmsg.getSender());

            case WINNER:
                WinnerMessage Winnermsg = (WinnerMessage) message;
                myTUI.showWinner(Winnermsg.getWinnerName(), Winnermsg.getScore());

            case SHOW_LOBBY :
                ShowLobbyMessage Lobbymsg = (ShowLobbyMessage) message;
                //

            case UPDATE_SHIP:
                UpdateShipMessage UpdateShipmsg = (UpdateShipMessage) message;
                myTUI.updateShip(UpdateShipmsg);


                //Messaggi in forse

            case ASK_RE_ENTER_GAME :
                AskReEnterGameMessage ReEntermsg = (AskReEnterGameMessage) message;
                myTUI.askReEnterGame(ReEntermsg.getSender());

            case GENERIC_CONFIRMATION :
                System.out.println("[CONFIRMATION] " + ((GenericConfirmationMessage) message).getConfirmationMessage());

            case GENERIC_ERROR :
                System.out.println("[ERROR] " + message.getSender() + ": " + ((GenericErrorMessage) message).getPayload());

        }




        }



    }

