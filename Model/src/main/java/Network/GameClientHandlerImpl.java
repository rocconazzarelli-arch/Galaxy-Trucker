package Network;

import Message.*;
import View.TUI.*;

import static Message.MessageType.ASK_TILE_PLACEMENT;

public class GameClientHandlerImpl implements GameClientHandler {

    private TUI myTUI;


    public GameClientHandlerImpl (TUI myTUI)
    {
        this.myTUI = myTUI;
    }


    @Override
    public void handleMessage(Message message) {

        System.out.println("[DEBUG][ClientHandler] Ricevuto messaggio: " + message.getType());


        switch (message.getType()) {


            case ASK_TILE_DECISION:

                AskTileDecisionMessage askTileDecisionMessage = (AskTileDecisionMessage)message;

                myTUI.askTileDecision(askTileDecisionMessage.getSender(), askTileDecisionMessage.getTile());

            case ASK_TILE_PLACEMENT:

                AskTilePlacementMessage placementMsg = (AskTilePlacementMessage) message;

                myTUI.askTileDecision(placementMsg.getSender(), placementMsg.getTile());


            case ASK_DRAW_CARD:

                AskDrawCardMessage drawMsg = (AskDrawCardMessage) message;

                myTUI.askDrawCard(drawMsg.getSender());


            case ASK_EXPLORE:

                AskExploreMessage exploreMsg = (AskExploreMessage) message;

                myTUI.askExplore(exploreMsg.getSender());


            case ASK_WHICH_PLANET:

                AskWhichPlanetMessage whichPlanetMsg = (AskWhichPlanetMessage) message;

                myTUI.askWhichPlanet(whichPlanetMsg.getSender(), whichPlanetMsg.getAvailablePlanets());


            case ASK_CARGO_TILE:

                AskCargoPlacementMessage cargoMsg = (AskCargoPlacementMessage) message;

                myTUI.askWhichPlanet(cargoMsg.getSender(), cargoMsg.getCargoType());

            case ASK_BATTERY_TILE:

                AskBatteryTileMessage batteryMsg = (AskBatteryTileMessage) message;

                myTUI.askBatteryTile(batteryMsg.getSender());

            case ASK_PASSENGER_TILE:

                AskPassengerTileMessage passMsg = (AskPassengerTileMessage) message;

                myTUI.askPassengerTile(passMsg.getSender());

            case ASK_USE_BATTERY_SHIELD:

                AskUseBatteryShieldMessage shieldMsg = (AskUseBatteryShieldMessage) message;

                myTUI.askUseBatteryShield(shieldMsg.getSender(), shieldMsg.getDirection());


            case ASK_USE_BATTERY_DRILL:

                AskUseBatteryDrillMessage drillMsg = (AskUseBatteryDrillMessage) message;

                myTUI.askUseBatteryDrill(drillMsg.getSender());

            case ASK_USE_BATTERY_HEATER:


                AskUseBatteryHeaterMessage heaterMsg = (AskUseBatteryHeaterMessage) message;

                myTUI.askUseBatteryDrill(heaterMsg.getSender());

            case START_FLIGHT_PHASE:

                myTUI.notifyBuildPhaseStarted();

            case ASK_PASSENGER_TYPE:

                AskPassengerTypeMessage askMsg = (AskPassengerTypeMessage) message;

                myTUI.askPassengerType(askMsg.getSender());


            case START_BUILD_PHASE:

                StartBuildPhaseMessage msg = (StartBuildPhaseMessage) message;

                myTUI.askPassengerType(msg.getHourglassTime(), msg.getMaxFlips());


            case GENERIC_MODEL_CHANGE -> {
                System.out.println(" Model updated. Refresh your view.");
            }

            case ASK_MAX_PLAYERS -> {
                AskMaxPlayersMessage msg = (AskMaxPlayersMessage) message;
                System.out.println(" " + msg.getSender() + ": How many players should join the game?");
            }

            case WINNER -> {
                WinnerMessage msg = (WinnerMessage) message;
                System.out.println(" Game Over! The winner is " + msg.getWinnerName() + " with " + msg.getScore() + " points!");
            }

            case SHOW_LOBBY -> {
                ShowLobbyMessage msg = (ShowLobbyMessage) message;
                System.out.println(" Current Lobby: " + msg.getLobbyPlayers());
            }

            case ASK_RE_ENTER_GAME -> {
                AskReEnterGameMessage msg = (AskReEnterGameMessage) message;
                System.out.println(" " + msg.getPlayerNickname() + ", do you want to re-enter the game?");
            }

            case FIRST_PLAYER_MESSAGE -> {
                FirstPlayerMessage msg = (FirstPlayerMessage) message;
                System.out.println(" " + msg.getMessage());
            }

            case GENERIC_CONFIRMATION -> {
                System.out.println("[CONFIRMATION] " + ((GenericConfirmationMessage) message).getConfirmationMessage());

            }
            case GENERIC_ERROR -> {
                System.out.println("[ERROR] " + message.getSender() + ": " + ((GenericErrorMessage) message).getPayload());
            }


            default -> {
            }
        }




        }



    }

