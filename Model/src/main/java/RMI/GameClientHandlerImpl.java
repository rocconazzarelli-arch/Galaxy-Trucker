package RMI;
import Message.MessageType;
import Message.StartBuildPhaseMessage;
import Message.StartFlightPhaseMessage;
import Message.AskTileDecisionMessage;
import Message.AskTilePlacementMessage;
import Message.AskDrawCardMessage;
import Message.AskExploreMessage;
import Message.AskWhichPlanetMessage;
import Message.AskCargoPlacementMessage;
import Message.AskBatteryTileMessage;
import Message.AskPassengerTileMessage;
import Message.AskUseBatteryShieldMessage;
import Message.AskUseBatteryDrillMessage;
import Message.AskUseBatteryHeaterMessage;
import Message.AskPassengerTypeMessage;
import Message.PassengerTypeStringMessage;
import Message.TilePlacementResponseMessage;


import static Message.MessageType.*;


import Message.Message;

public class GameClientHandlerImpl implements GameClientHandler {

    @Override
    public void handleMessage(Message message) {
        switch (message.getType()) {
            case ASK_TILE_DECISION -> {
                AskTileDecisionMessage tileDecisionMsg = (AskTileDecisionMessage) message;
                System.out.println("Player " + tileDecisionMsg.getSender() +
                        ", do you want to PLACE, DISCARD, or RESERVE this tile: " +
                        tileDecisionMsg.getTile());
            }

            case ASK_TILE_PLACEMENT -> {
                AskTilePlacementMessage placementMsg = (AskTilePlacementMessage) message;
                System.out.println("Player " + placementMsg.getSender() +
                        ", choose where to place the tile: " + placementMsg.getTile());
            }

            case TILE_PLACEMENT -> {
                TilePlacementResponseMessage tileResp = (TilePlacementResponseMessage) message;
                System.out.println("Player " + tileResp.getSender() + " chose to place a tile at: (" + tileResp.getRow() + ", " + tileResp.getCol() + ")");
            }

            case ASK_DRAW_CARD -> {
                AskDrawCardMessage drawMsg = (AskDrawCardMessage) message;
                System.out.println("Player " + drawMsg.getSender() + ", draw the next adventure card.");
            }

            case ASK_EXPLORE -> {
                AskExploreMessage exploreMsg = (AskExploreMessage) message;
                System.out.println("Player " + exploreMsg.getSender() +
                        ", do you want to explore?");
            }

            case ASK_WHICH_PLANET -> {
                AskWhichPlanetMessage whichPlanetMsg = (AskWhichPlanetMessage) message;
                System.out.println("Player " + whichPlanetMsg.getSender() +
                        ", choose a planet to explore from: " + whichPlanetMsg.getAvailablePlanets());
            }

            case ASK_CARGO_TILE -> {
                AskCargoPlacementMessage cargoMsg = (AskCargoPlacementMessage) message;
                System.out.println("Player " + cargoMsg.getSender() + ", choose where to place cargo value: " + cargoMsg.getCargoType());
            }

            case ASK_BATTERY_TILE -> {
                AskBatteryTileMessage batteryMsg = (AskBatteryTileMessage) message;
                System.out.println("Player " + batteryMsg.getSender() + ", choose the tile from which to remove a battery.");
            }

            case ASK_PASSENGER_TILE -> {
                AskPassengerTileMessage passMsg = (AskPassengerTileMessage) message;
                System.out.println("Player " + passMsg.getSender() +
                        ", choose a tile to remove a passenger from.");
            }

            case ASK_USE_BATTERY_SHIELD -> {
                AskUseBatteryShieldMessage shieldMsg = (AskUseBatteryShieldMessage) message;
                System.out.println("Player " + shieldMsg.getSender() + ", do you want to use a battery to activate your shield from direction " + shieldMsg.getDirection() + "?");
            }

            case ASK_USE_BATTERY_DRILL -> {
                AskUseBatteryDrillMessage drillMsg = (AskUseBatteryDrillMessage) message;
                System.out.println("Player " + drillMsg.getSender() + ", do you want to use a battery to power the drill?");
            }

            case ASK_USE_BATTERY_HEATER -> {
                AskUseBatteryHeaterMessage heaterMsg = (AskUseBatteryHeaterMessage) message;
                System.out.println("Player " + heaterMsg.getSender() + ", do you want to use a battery to power the heater?");
            }

            case START_FLIGHT_PHASE -> {
                System.out.println("Flight Phase Started !");
            }

            case ASK_PASSENGER_TYPE -> {
                AskPassengerTypeMessage askMsg = (AskPassengerTypeMessage) message;
                System.out.println("Player " + askMsg.getSender() + ", choose a passenger type: ASTRONAUTS, BROWN, or PURPLE.");
            }

            case PASSENGER_TYPE_RESPONSE -> {
                PassengerTypeStringMessage reply = (PassengerTypeStringMessage) message;
                System.out.println("Player " + reply.getSender() + " chose passenger type: " + reply.getChoice());
            }

            default -> {
                System.out.println(" Message type not handled: " + message.getType());
            }
        }





        }



    }

