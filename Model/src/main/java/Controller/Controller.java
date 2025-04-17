package Controller;

import Exceptions.Game.TooManyPlayersException;
import Message.*;
import Model.*;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.List;



public class Controller implements CardVisitor{
    private Game game;
    private final List<String> lobby;
    private final Map<String, Consumer<Boolean>> pendingYesNoResponses = new HashMap<>();
    boolean allGood;
    /**
     * This attribute indicates if a game has been re-entered after a disconnection of the server or not
     */
    private boolean refreshed = false;
    /**
     * Player who is playing his/her turn at this very moment
     */
    private Player activePlayer = null;
    /**
     * Maximum number of Players accepted in a game
     */
    private int maxPlayers;

    //Constructor
    public Controller(Game game){
        this.game = game;
        this.lobby = new ArrayList<>();
        this.refreshed = false;
        this.activePlayer = activePlayer;
        this.maxPlayers = maxPlayers;
    }

    public Controller(List<String> lobby) {

        this.lobby = lobby;
    }

    public Game getGame(){return game;}

    public void onMessageReceived(Message receivedMessage) {
        //System.out.println("Ricevuto messaggio da: " + receivedMessage.getSender() + " Di tipo: " + receivedMessage.getType().toString());
        switch (receivedMessage.getType()) {
            case MAX_PLAYERS_FOR_GAME:
                MaxPlayersMessage maxPlayersMessage = (MaxPlayersMessage) receivedMessage;
                if (game.getGameState() == GameState.LOGIN) {
                    if (game.getMaxPlayers() > 1) {
                        this.update(new GenericErrorMessage(maxPlayersMessage.getSender().concat(":GENERIC"), "The players for this game are already set."));
                    } else if (!game.isInBounds(maxPlayersMessage.getPlayers())) {
                        allGood = false;
                        this.update(new GenericErrorMessage(maxPlayersMessage.getSender().concat(":OUT_OF_BOUNDS"), "The number is not within the correct bounds. It must be 2 <= players <= " + Game.MAX_PLAYERS));
                    } else {
                        game.setMaxPlayers(maxPlayersMessage.getPlayers());
                        allGood = true;
                        ArrayList<String> players = new ArrayList<>();
                        for (Rocket p : game.getPlayers()) players.add(p.getRocketPlayer().getNickname());
                        this.update(new ShowLobbyMessage(players));
                    }
                } else {
                    this.update(new GenericErrorMessage(maxPlayersMessage.getSender().concat(":GENERIC"), "This message type: " + receivedMessage.getType().toString() + " is not available for this game state: " + game.getGameState().toString()));
                }
                System.out.println("allGood is" + allGood);
                break;
            case USER_INFO:
                UserInfoForLoginMessage userInfoForLoginMessage = (UserInfoForLoginMessage) receivedMessage;

                if (game.getGameState() == GameState.LOGIN) {
                    if (game.isNicknameTaken(userInfoForLoginMessage.getUsername())) {
                        this.update(new GenericErrorMessage(userInfoForLoginMessage.getSender().concat(":NICKNAME"), "Username is already taken."));
                        this.update(new AskNicknameMessage("Controller"));
                    } else {
                        try {
                            game.addToGame(String.valueOf(new Player(userInfoForLoginMessage.getUsername())));
                        } catch (TooManyPlayersException exception) {
                            this.update(new GenericErrorMessage(userInfoForLoginMessage.getSender().concat(":GENERIC"), exception.getMessage()));
                        }

                        if (game.getMaxPlayers() != 1 && game.getPlayers().size() == game.getMaxPlayers()) {
                            initGame(game);
                            this.update(new GenericModelChangeMessage());
                        }
                    }
                } else {
                    this.update(new GenericErrorMessage(userInfoForLoginMessage.getSender().concat(":GENERIC"),
                            "This message type: " + receivedMessage.getType().toString()
                                    + " is not available for this game state: "
                                    + game.getGameState().toString()));
                }
                break;
            case JOIN_GAME:
                JoinGameMessage joinMessage = (JoinGameMessage) receivedMessage;

                if (game.getGameState() == GameState.LOGIN) {
                    String nickname = joinMessage.getNickname();

                    if (game.isNicknameTaken(nickname)) {
                        this.update(new GenericErrorMessage(joinMessage.getSender().concat(":NICKNAME_TAKEN"),
                                "The nickname '" + nickname + "' is already taken."));
                    } else if (game.getPlayers().size() >= game.getMaxPlayers()) {
                        this.update(new GenericErrorMessage(joinMessage.getSender().concat(":GAME_FULL"),
                                "The game is already full."));
                    } else {
                        game.addToGame(nickname); // This will create the Rocket or Player and add it to the game.
                        System.out.println("Player " + nickname + " added to the game.");

                        // Notify all players in the lobby
                        // List<String> players = game.getPlayers().stream() // Assuming game.getPlayers() returns a List<Player> or similar
                        //         .map(r -> r.getNickname()) // Get the nickname of each player
                        //         .collect(Collectors.toList()); // Collect into a List<String>

                        this.update(new ShowLobbyMessage((ArrayList<String>) players )); // Send the list of players to the ShowLobbyMessage

                        // Check if we now have enough players to start the game
                        if (players.size() == game.getMaxPlayers()) {
                            game.setGameState(GameState.STARTING);
                            this.update(new StartGameMessage(players)); // or whatever message you use to begin the game
                            System.out.println("Game is starting!");
                        }
                    }
                } else {
                    this.update(new GenericErrorMessage(joinMessage.getSender().concat(":INVALID_STATE"),
                            "Cannot join. Current game state: " + game.getGameState()));
                }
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
                    if (!game.hasFaceUpTiles()){
                        System.out.println("No face-up tiles available.");
                        break;
                    }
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

            case DRAW_CARD:

                if (game.getGameState() != GameState.FLIGHT) {
                    System.out.println("Cannot start adventure phase, game is not in FLIGHT state.");
                    break;
                }

                Card drawnCard = game.getDeck().drawCard();
                if (drawnCard == null) {
                    System.out.println("No more cards to draw.");
                    // Move to END phase
                    game.setGameState(GameState.END);
                    this.onMessageReceived(new Message("SYSTEM", MessageType.END_GAME)); // Trigghera manualmente il case END

                    break;
                }

                // Showing the card to everyone (con grafica)
                System.out.println("Card drawn: " + drawnCard);

                // Playing the card
                drawnCard.accept(this, game.getBoard(), this);

                break;

            // Case for MOVE_ROCKET
            case MOVE_ROCKET:
                // Ensure the game is in the playing phase
                if (game.getGameState() == GameState.IN_GAME) {

                    // Get the current player
                    currentPlayer = game.getPlayerInTurn(); // Get the current player based on the game state
                    Rocket currentRocket = currentPlayer.getMyRocket(); // Get the rocket associated with the player

                    // Assuming the current player has picked up a card that specifies a number of steps
                    int steps = currentPlayer.getPickedCard().getSteps(); // Assuming 'getPickedCard' and 'getSteps' exist

                    // Move the player based on the card value
                    Gameboard.movePlayer(currentRocket, steps); // Move the player's rocket

                    // Notify the players about the move
                    this.update(new RocketMovedMessage(currentPlayer.getNickname(), steps)); // Assuming this message class exists

                    // Optionally, update the turn
                    this.update(new AskActionMessage(currentPlayer.getNickname())); // Prompt the next action or turn
                } else {
                    // If the game is not in playing state, notify the error
                    this.update(new GenericErrorMessage("SYSTEM", "Cannot move the rocket. The game is not in PLAYING state."));
                }
                break;



            case NEXT_PLAYER:
                // This message represents moving to the next player
                if (game.getGameState() == GameState.IN_GAME) { // Ensure the game is in the playing phase

                    // Get the current player
                    Player activePlayer = game.getPlayerInTurn();

                    // Use the getNextPlayer method to determine the next player
                    Player nextPlayer = game.getNextPlayer();

                    // Set the next player as the current player
                    game.setPlayerInTurn(nextPlayer); // Assuming there is a method to update the player in turn

                    // Notify everyone that it's the next player's turn
                    this.update(new NextPlayerMessage(nextPlayer.getNickname()));

                    System.out.println("Now it's " + nextPlayer.getNickname() + "'s turn.");

                    // Optionally, ask for the next player's action
                    this.update(new AskActionMessage(nextPlayer.getNickname()));
                } else {
                    // If the game is not in the playing phase, notify that moving to the next player is not allowed
                    this.update(new GenericErrorMessage("SYSTEM", "Cannot move to next player. The game is not in PLAYING state."));
                }
                break;


            case END_GAME:
                System.out.println("=== END OF THE GAME ===");

                calcPoints();

                // Showing final score
                System.out.println("=== FINAL SCORES ===");
                for (Rocket rocket : game.getPlayers()) {
                    Player p = rocket.getRocketPlayer();
                    System.out.println(p.getNickname() + ": " + p.getScore() + " points");
                }

                //altro?
                break;

            case RE_ENTER_GAME:
                ReEnterGameMessage reEnterMessage = (ReEnterGameMessage) receivedMessage;
                String nickname = reEnterMessage.getNickname();

                if (game.getGameState() == GameState.LOGIN || game.getGameState() == GameState.PRE_GAME) {
                    // Check if the player is already in the game
                    boolean playerInGame = false;
                    Player existingPlayer = null;

                    for (Rocket rocket : game.getPlayers()) {
                        if (rocket.getRocketPlayer().getNickname().equals(nickname)) {
                            playerInGame = true;  // Player is already in the game
                            existingPlayer = rocket.getRocketPlayer(); // Store the existing player
                            break;
                        }
                    }

                    if (!playerInGame) {
                        // If the player isn't in the game, add them back
                        this.update(new GenericErrorMessage(nickname.concat(":NOT_IN_GAME"),
                                "Player " + nickname + " was not in the game."));
                    } else {
                        // If player exists, just add them back to the lobby
                        if (!lobby.contains(nickname)) {
                            lobby.add(nickname);
                            System.out.println(nickname + " has been added back to the lobby.");
                        }

                        // Notify all clients that the model has changed (i.e., player re-entered)
                        this.update(new GenericModelChangeMessage());

                        // Check if all players are in the game and the game is ready to start
                        if (game.getMaxPlayers() == lobby.size() && !refreshed) {
                            game.setGameState(GameState.STARTING);
                            this.update(new StartGameMessage(lobby));  // Notify all players to start the game
                            System.out.println("Game is starting!");
                        }
                    }
                } else {
                    // If re-entry is not allowed at this stage of the game
                    this.update(new GenericErrorMessage(nickname.concat(":REENTER_FAILED"),
                            "Re-entry not allowed at this stage of the game: " + game.getGameState()));
                }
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

    private void initGame(Game game){
        // Step 1: Set the First Player
        game.setFirstPlayer();
        game.setPlayerInTurn(game.getFirstPlayer());

        // Step 2: Initialize the Board (if needed)
        // Assuming your game has a space-themed board with tiles and components
        game.restoreBoard(game.getBoard());

        // Step 3: Reset Players' State
        // Reset each player's state (ship, resources, etc.)
        for (Rocket player : game.getPlayers()) {
            player.resetState();
        }

        // Step 4: Send Information About the Players' Ships or Resources
        // If you have specific ship setup (like ships having resources, fuel, etc.), set them up here
        //sendOtherPlayersShipStatus(game);

        // Step 5: Debug Print (Optional)
        System.out.println("Player in turn is: " + game.getPlayerInTurn().getNickname());

        // Step 6: Set Game State to IN_GAME
        game.setGameState(GameState.IN_GAME);

        // Step 7: Notify All Players that the Game is Starting
        // Notify players that the game has started and they can begin their actions
        //List<String> players = game.getPlayers().stream()
        //        .map(player -> player.getNickname()) // Assuming each player has a nickname
        //        .collect(Collectors.toList());
        // this.update(new StartGameMessage(players)); // Custom message to start the game
    }

    /**
     * getter method for lobby
     *
     * @return List of nicknames (players who are waiting in the lobby)
     */
    public List<String> getLobby() {
        return lobby;
    }

    /**
     * getter method for MaxPlayers
     *
     * @return maxPlayers
     */
    public int getMaxPlayers() {
        return maxPlayers;
    }

    public void startNextAdventureCard() {
        Player firstPlayer = Game.getPlayers().get(0).getRocketPlayer();
        this.update(new AskDrawCardMessage(firstPlayer.getNickname())); // messaggio di richiesta
    }

    public void askPlayer(String playerNickname, Message question, Consumer<Boolean> onResponse) {
        // Salva la callback
        pendingYesNoResponses.put(playerNickname, onResponse);
        // Invia la domanda
        this.update(question);
    }

    public void calcPoints() {
        int[] arrivalPoints = {8, 6, 4, 2};
        int index = 0;

        Player bestShipPlayer = null;
        int minOpenConnectors = Integer.MAX_VALUE;

        for (Rocket rocket : Game.getPlayers()) {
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

    /**
     * getter method for PlayerByNickname
     *
     * @param nickname player's nickname
     * @return player recognized by his nickname
     */
    public Player getPlayerByNickname(String nickname) {
        return game.getPlayerByNickname(nickname);
    }


    /**
     * Getter method for isGameEnded
     *
     * @return true if the game has ended, false otherwise
     */
    public boolean isGameEnded() {
        if (game == null)
            return false;
        else return game.isGameEnded();
    }

    /**
     * this method indicates if the game is completed
     *
     * @return false if game is null or isn't completed, true otherwise
     */
    public boolean isGameComplete() {
        if (game == null)
            return false;
        else try {
            return game.GameComplete();
        } catch (Exception ignored) {
            return false;
        }
    }

    //da modificare ogni volta che si usa con un nuovo caso
    public void update(Message message) {
        switch (message.getType()) {

            case ASK_TILE_DECISION:
                AskTileDecisionMessage tileDecisionMsg = (AskTileDecisionMessage) message;
                System.out.println("Player " + tileDecisionMsg.getSender() +
                        ", do you want to PLACE, DISCARD, or RESERVE this tile: " +
                        tileDecisionMsg.getTile());
                break;

            case ASK_TILE_PLACEMENT:
                AskTilePlacementMessage placementMsg = (AskTilePlacementMessage) message;
                System.out.println("Player " + placementMsg.getSender() +
                        ", choose where to place the tile: " + placementMsg.getTile());
                break;

            case ASK_EXPLORE:
                AskExploreMessage exploreMsg = (AskExploreMessage) message;
                System.out.println("Player " + exploreMsg.getSender() +
                        ", do you want to explore?");
                break;

            case ASK_WHICH_PLANET:
                AskWhichPlanetMessage whichPlanetMsg = (AskWhichPlanetMessage) message;
                System.out.println("Player " + whichPlanetMsg.getSender() +
                        ", choose a planet to explore from: " + whichPlanetMsg.getAvailablePlanets());
                break;

            case ASK_DRAW_CARD:
                AskDrawCardMessage drawMsg = (AskDrawCardMessage) message;
                System.out.println("Player " + drawMsg.getSender() + ", please draw the next adventure card.");
                break;

            case ROCKET_MOVED: // Add this case
                RocketMovedMessage rocketMovedMsg = (RocketMovedMessage) message;
                System.out.println("Player " + rocketMovedMsg.getPlayerNickname() +
                        " has moved their rocket by " + rocketMovedMsg.getStepsMoved() + " steps.");
                break;

            default:
                System.out.println("Message received of type: " + message.getType());
        }
    }

    @Override
    public void visit(AbandonedShip abandonedShip, Gameboard gameboard, Controller controller) {
        abandonedShip.playCard(gameboard,controller );
    }

    @Override
    public void visit(AbandonedStation abandonedStation, Gameboard gameboard,  Controller controller) {
        abandonedStation.playCard(gameboard, controller);
    }

    @Override
    public void visit(CombatZone combatZone, Gameboard gameboard,  Controller controller) {
        combatZone.playCard(gameboard, controller);
    }

    @Override
    public void visit(Epidemic epidemic, Gameboard gameboard,  Controller controller) {
        epidemic.playCard(gameboard, controller);
    }

    @Override
    public void visit(MeteorSwarm meteorSwarm, Gameboard gameboard,  Controller controller) {
        meteorSwarm.playCard(gameboard, controller);
    }

    @Override
    public void visit(OpenSpace openSpace, Gameboard gameboard,  Controller controller) {
        openSpace.playCard(gameboard, controller);
    }

    @Override
    public void visit(Pirates pirates, Gameboard gameboard,  Controller controller) {
        pirates.playCard(gameboard, controller);
    }

    @Override
    public void visit(Planets planets, Gameboard gameboard,  Controller controller) {
        planets.playCard(gameboard, controller);
    }

    @Override
    public void visit(Slavers slavers, Gameboard gameboard,  Controller controller) {
        slavers.playCard(gameboard, controller);
    }

    @Override
    public void visit(Smugglers smugglers, Gameboard gameboard,  Controller controller) {
        smugglers.playCard(gameboard, controller);
    }

    @Override
    public void visit(Sabotage sabotage, Gameboard gameboard,  Controller controller) {
        sabotage.playCard(gameboard, controller);
    }

    @Override
    public void visit(Stardust stardust, Gameboard gameboard,  Controller controller) {
        stardust.playCard(gameboard, controller);
    }
}