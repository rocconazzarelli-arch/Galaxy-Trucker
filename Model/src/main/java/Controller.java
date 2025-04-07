import Message.*;
import Model.*;
import java.util.*;

public class Controller {
    private Game game;
    private Player winner;

    //Constructor
    public Controller(Game game, Player winner){
        this.game = game;
    }

    public Game getGame(){return game;}

    public void onMessageReceived(Message receivedMessage) {
        //System.out.println("Ricevuto messaggio da: " + receivedMessage.getSender() + " Di tipo: " + receivedMessage.getType().toString());
        switch (receivedMessage.getType()) {
            case MAX_PLAYERS_FOR_GAME:
                //...
                break;
            case USER_INFO:
                //...
                break;
            case PICK_TILE: // if the message received is to pick a tile
                PickTileMessage pickTileMessage = (PickTileMessage) receivedMessage;
                Player player = game.getPlayerByNickname(receivedMessage.getSender());

                if (game.getGameState() != GameState.BUILDING) {
                    System.out.println("You can't pick a tile right now.");
                    break;
                }

                if (player.getTileInHand() != null) {
                    System.out.println("Error: the player already has a tile in hand.");
                    break;
                }

                Tile drawnTile;

                // If the player wants to pick from their personal stock
                if (pickTileMessage.isFromStock()) {
                    int stockIndex = pickTileMessage.getStockIndex();

                    Tile[] stock = player.getMyBoard().getStockInitialArray();
                    if (stockIndex < 0 || stockIndex >= stock.length || stock[stockIndex] == null) {
                        System.out.println("Invalid index or empty stock slot.");
                        break;
                    }

                    drawnTile = stock[stockIndex];
                    stock[stockIndex] = null;  // remove the tile from stock
                    System.out.println("Tile picked from personal stock.");
                }

                // If the player wants to pick from face-up tiles
                else if (pickTileMessage.isFromFaceUp()) {
                    int index = pickTileMessage.getFaceUpIndex();
                    if (index < 0 || index >= game.getFaceUpTiles().size()) {
                        System.out.println("Invalid index for face-up tiles.");
                        break;
                    }

                    drawnTile = game.getFaceUpTiles().remove(index);
                    System.out.println("Tile picked from face-up pile.");
                }

                // Otherwise, draw from face-down deck
                else {
                    if (!game.hasFaceDownTiles()) {
                        System.out.println("No face-down tiles available.");
                        break;
                    }
                    drawnTile = game.drawTileFromFaceDown();
                    System.out.println("Tile randomly drawn from the face-down pile.");
                }

                // Assign the tile to the player
                player.setTileInHand(drawnTile);

                // Send message to the client to choose whether to place, discard, or reserve it
                this.update(new AskTileDecisionMessage(player.getNickname(), drawnTile));

                break;
            case TILE_DECISION:
                TileDecisionResponseMessage decisionMessage = (TileDecisionResponseMessage) receivedMessage;
                Player currentPlayer = game.getPlayerByNickname(receivedMessage.getSender());
                Tile tile = currentPlayer.getTileInHand();

                if (tile == null) {
                    System.out.println("Error: no tile in hand to decide on.");
                    break;
                }

                switch (decisionMessage.getDecision()) {
                    case DISCARD:
                        game.addToFaceUp(tile);
                        currentPlayer.setTileInHand(null);
                        System.out.println("Tile discarded and added to face-up pile.");
                        break;

                    case RESERVE:
                        boolean success = currentPlayer.getMyBoard().addToStock(tile);
                        if (!success) {
                            System.out.println("Stock is full, tile discarded instead.");
                            game.addToFaceUp(tile);
                        } else {
                            System.out.println("Tile reserved successfully.");
                        }
                        currentPlayer.setTileInHand(null);
                        break;

                    case PLACE:
                        this.update(new AskTilePlacementMessage(currentPlayer.getNickname(), tile));
                        break;
                }
                break;
            case PLACE_TILE:
                TilePlacementResponseMessage placementMessage = (TilePlacementResponseMessage) receivedMessage;
                Player placingPlayer = game.getPlayerByNickname(receivedMessage.getSender());
                Tile tileToPlace = placingPlayer.getTileInHand();

                if (tileToPlace == null) {
                    System.out.println("Error: no tile in hand to place.");
                    break;
                }

                int row = placementMessage.getRow();
                int col = placementMessage.getCol();
                String pos = row + "," + col;

                Set<String> forbiddenPositions = new HashSet<>(List.of(
                        "5,4", "5,5", "5,7", "5,9", "5,10", "6,4", "6,10", "9,7"
                ));

                if (row < 0 || row >= 10 || col < 0 || col >= 9 || forbiddenPositions.contains(pos)) {
                    System.out.println("Invalid position: " + pos);
                    break;
                }

                // Check if the cell is already occupied
                if (placingPlayer.getMyBoard().getMatrixBoard()[row][col] != null) {
                    System.out.println("Error: a tile already exists at that position.");
                    break;
                }

                // Place the tile
                placingPlayer.getMyBoard().getMatrixBoard()[row][col] = tileToPlace;
                placingPlayer.setTileInHand(null); // remove tile from hand now that it's placed

                System.out.println("Tile placed at position: " + pos);
                break;
            //case CHAT:
            // ChatMessage ncm = (ChatMessage) receivedMessage;
            // if(!ncm.getDest().equals("SEE"))game.addChatMessage(ncm);
            // this.update(ncm);
            // break;
            //case CHATLOG:
            // ChatLogMessage clm = (ChatLogMessage)receivedMessage;
            // this.update(new ChatLogMessage(clm.getSender(),game.getChatLog(),clm.getTurnState()));
            // break;
            // default:
            // this.update(new GenericErrorMessage(game.getPlayerInTurn().getNickname().concat(":GENERIC"), "Message type: " + receivedMessage.getType().toString() + " is not valid."));
        }
    }




    public void calcPoints() {
        int[] arrivalPoints = {8, 6, 4, 2};
        int index = 0;

        Player bestShipPlayer = null;
        int minOpenConnectors = Integer.MAX_VALUE;

        for (Rocket rocket : game.getPlayers()) {
            Player player = rocket.getRocketPlayer();
            // Assegna punti per ordine d'arrivo
            if (index < arrivalPoints.length) {
                player.addScore(arrivalPoints[index]);
            }
            // Calcola i connettori esposti del giocatore
            int openConnectors = player.getMyBoard().countOpenConnectors();
            if (openConnectors < minOpenConnectors) {
                minOpenConnectors = openConnectors;
                bestShipPlayer = player;
            }
            // 3. Calcola i punti dei cargo presenti sulle tile di tipo Storage
            Tile[][] matrixBoard = player.getMyBoard().getMatrixBoard();
            for (int row = 0; row < matrixBoard.length; row++) {
                for (int col = 0; col < matrixBoard[0].length; col++) {
                    Tile tile = matrixBoard[row][col];
                    if (tile instanceof Storage) {
                        Storage storage = (Storage) tile;
                        int value = storage.checkTotalValue();
                        player.addScore(value);
                    }
                }
            }
            index++;
        }

        //Assegna i punti bonus alla nave migliore
        if (bestShipPlayer != null) {
            bestShipPlayer.addScore(4);
        }
    }

    public void setWinner(){
        Player winnerCandidate = null;
        double maxScore = 0;
        for (Rocket rocket : game.getPlayers()) {
            Player player = rocket.getRocketPlayer();
            double playerScore = player.getScore();  // presumo ci sia un getScore()

            if (playerScore > maxScore) {
                maxScore = playerScore;
                winnerCandidate = player;
            }
        }
        if (winnerCandidate != null) {
            this.winner = winnerCandidate;
        }
    }

    //da modificare ogni volta che si usa con un nuovo caso
    public void update(Message message) {
        switch (message.getType()) {

            case ASK_TILE_DECISION:
                AskTileDecisionMessage askTileDecisionMessage = (AskTileDecisionMessage) message;
                System.out.println("Player " + askTileDecisionMessage.getSender() +
                        ", you drew the tile: " + askTileDecisionMessage.getTile() +
                        ". Do you want to place it, discard it, or reserve it?");
                break;

            case TILE_DECISION:
                TileDecisionResponseMessage decisionMsg = (TileDecisionResponseMessage) message;
                System.out.println("Player " + decisionMsg.getSender() + " decided to: " +
                        decisionMsg.getDecision());
                break;

            case ASK_TILE_PLACEMENT:
                AskTilePlacementMessage placementRequest = (AskTilePlacementMessage) message;
                System.out.println("Player " + placementRequest.getSender() +
                        ", choose a position to place the tile: " + placementRequest.getTile());
                break;

            case PLACE_TILE:
                TilePlacementResponseMessage placementResponse = (TilePlacementResponseMessage) message;
                System.out.println("Player " + placementResponse.getSender() +
                        " chose to place the tile at position: (" +
                        placementResponse.getRow() + ", " + placementResponse.getCol() + ")");
                break;

            default:
                System.out.println("Message received of type: " + message.getType() +
                        " from " + message.getSender());
        }
    }
}