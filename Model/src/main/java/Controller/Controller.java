package Controller;

import Exceptions.Game.TooManyPlayersException;
import Message.*;
import Model.*;
import RMI.GameClientInterface;

import java.rmi.RemoteException;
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

    //Imposta il gioco nella fase di costruzione nave quindi azionando clessidra, e notificando i player dell'inizio della fase e delle azioni che possono fare
    //(da collegare all'RMI)
    public void startBuildPhase() {
        // 1. Imposta lo stato su BUILDING
        game.setGameState(GameState.BUILDING);

        // 2. Collega il controller alla gameboard (serve per il passaggio a fase FLIGHT)
        game.getBoard().setController(this);

        // 3. Avvia la prima clessidra
        game.getBoard().startFirstHourglass();

        // 4. Invia a ciascun giocatore il messaggio di inizio costruzione
        int hourglassTime = 90; // secondi
        int maxFlips = 3;       // flip totali (il primo parte subito, gli altri 2 possono essere girati)

        for (Rocket rocket : game.getPlayers()) {
            String nickname = rocket.getRocketPlayer().getNickname();
            update(new StartBuildPhaseMessage(nickname, hourglassTime, maxFlips));
        }

        System.out.println("Building Phase Started !");
    }

    //metodo che imposta la fase di volo notificando i player notificandoli e aggiungedo i vari attributi(batterie, astronauti ecc.) alla playerboard
    //
    public void startFlightPhase() {
        // Imposta lo stato su FLIGHT
        game.setGameState(GameState.FLIGHT);

        //lista giocatori che non hanno finito la nave
        List<Player> incompletes = new ArrayList<>();

        // Prepara i giocatori che hanno finito la nave (dalla GUI)
        for (Rocket rocket : game.getPlayers()) {
            Player player = rocket.getRocketPlayer();
            if (player.hasCompletedAssembly()) {
                System.out.println(player.getNickname() + " ha completato la nave.");
            } else {
                incompletes.add(player);
            }


            update(new StartFlightPhaseMessage(player.getNickname()));
        }

        //mischio i giocatori incompleti
        Collections.shuffle(incompletes);

        //preparo i giocatori che al termine della clessidra non hanno finito la nave
        for(Player p : incompletes){
            preparePlayerForGame(p);
            System.out.println(p.getNickname() + " didn't complete his ship. Player put in the Gameboard Randomly!.");
        }

        System.out.println("Flight Phase Started !");
    }
//Per gestire il caso in cui non viene azionata la seconda clessidra allora il giocatore che ha finito fa iniziare le ultime due una dopo l'altra
    public void onPlayerFinished(String nickname) {
        Player player = game.getPlayerByNickname(nickname);
        player.setHasCompletedAssembly(true);
        preparePlayerForGame(player);

        int flips = game.getBoard().getHourglassFlip();

        if (flips == 1) {
            System.out.println(nickname + " è il primo a finire! Fa partire subito due clessidre.");
            game.getBoard().optionalFlipByPlayer(player.getMyRocket()); // 2° flip

            // Dopo il secondo, fai partire anche il 3° subito
            new Timer().schedule(new TimerTask() {
                @Override
                public void run() {
                    game.getBoard().optionalFlipByPlayer(player.getMyRocket()); // 3° flip → startFlightPhase()
                }
            }, 90_000); // 90 secondi dopo
        } else if (flips == 2) {
            System.out.println(nickname + " ha finito e fa partire l'ultimo flip.");
            game.getBoard().optionalFlipByPlayer(player.getMyRocket()); // 3° flip
        }
    }




    public void onMessageReceived(Message receivedMessage) {
        //System.out.println("Ricevuto messaggio da: " + receivedMessage.getSender() + " Di tipo: " + receivedMessage.getType().toString());
        switch (receivedMessage.getType()) {

            //case da finire di implementare
            /**case MAX_PLAYERS_FOR_GAME:



                MaxPlayersMessage maxPlayersMessage = (MaxPlayersMessage) receivedMessage;


                if (game.getGameState() == GameState.LOGIN) {


                    if (game.getMaxPlayers() > 1) {


                        this.update(new GenericErrorMessage(maxPlayersMessage.getSender().concat(":GENERIC"),


                                "The players for this game are already set."));


                    } else if (!game.isInBounds(maxPlayersMessage.getPlayers())) {


                        allGood = false;


                        this.update(new GenericErrorMessage(maxPlayersMessage.getSender().concat(":OUT_OF_BOUNDS"),


                                "The number is not within the correct bounds. It must be 2 <= players <= " + Game.MAX_PLAYERS));


                    } else {


                        game.setMaxPlayers(maxPlayersMessage.getPlayers());


                        allGood = true;


                        ArrayList<String> players = new ArrayList<>();


                        for (Rocket p : game.getPlayers()) {


                            players.add(p.getRocketPlayer().getNickname());


                        }


                        this.update(new ShowLobbyMessage(players));


                    }


                } else {


                    this.update(new GenericErrorMessage(maxPlayersMessage.getSender().concat(":GENERIC"),


                            "This message type: " + receivedMessage.getType() +


                                    " is not available for this game state: " + game.getGameState()));


                }


                System.out.println("allGood is " + allGood);


                break;





            case USER_INFO:


                UserInfoForLoginMessage userInfoForLoginMessage = (UserInfoForLoginMessage) receivedMessage;


                if (game.getGameState() == GameState.LOGIN) {


                    if (game.isNicknameTaken(userInfoForLoginMessage.getUsername())) {


                        this.update(new GenericErrorMessage(userInfoForLoginMessage.getSender().concat(":NICKNAME"),


                                "Username is already taken."));


                        this.update(new AskNicknameMessage("Controller"));


                    } else {


                        try {


                            game.addToGame(String.valueOf(new Player(userInfoForLoginMessage.getUsername())));


                        } catch (TooManyPlayersException exception) {


                            this.update(new GenericErrorMessage(userInfoForLoginMessage.getSender().concat(":GENERIC"),


                                    exception.getMessage()));


                        }





                        if (game.getMaxPlayers() != 1 && game.getPlayers().size() == game.getMaxPlayers()) {


                            initGame(game);


                            this.update(new GenericModelChangeMessage());


                        }


                    }


                } else {


                    this.update(new GenericErrorMessage(userInfoForLoginMessage.getSender().concat(":GENERIC"),


                            "This message type: " + receivedMessage.getType() +


                                    " is not available for this game state: " + game.getGameState()));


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


                        game.addToGame(nickname);


                        System.out.println("Player " + nickname + " added to the game.");





                        ArrayList<String> players = new ArrayList<>();


                        for (Rocket r : game.getPlayers()) {


                            players.add(r.getRocketPlayer().getNickname());


                        }





                        this.update(new ShowLobbyMessage(players));





                        if (players.size() == game.getMaxPlayers()) {


                            game.setGameState(GameState.STARTING);


                            this.update(new StartGameMessage(players));


                            System.out.println("Game is starting!");


                        }


                    }


                } else {


                    this.update(new GenericErrorMessage(joinMessage.getSender().concat(":INVALID_STATE"),


                            "Cannot join. Current game state: " + game.getGameState()));


                }


                break;





            case MOVE_ROCKET:


                if (game.getGameState() == GameState.IN_GAME) {


                    Player currentPlayer = game.getPlayerInTurn();


                    Rocket currentRocket = currentPlayer.getMyRocket();


                    int steps = currentPlayer.getPickedCard().getSteps();





                    Gameboard.movePlayer(currentRocket, steps);


                    this.update(new RocketMovedMessage(currentPlayer.getNickname(), steps));


                    this.update(new AskActionMessage(currentPlayer.getNickname()));


                } else {


                    System.out.println("MOVE_ROCKET received but game not in correct state.");


                }


                break;





            case NEXT_PLAYER:


                if (game.getGameState() == GameState.IN_GAME) {


                    Player activePlayer = game.getPlayerInTurn();


                    Player nextPlayer = game.getNextPlayer();


                    game.setPlayerInTurn(nextPlayer);





                    this.update(new NextPlayerMessage(nextPlayer.getNickname()));


                    System.out.println("Now it's " + nextPlayer.getNickname() + "'s turn.");


                    this.update(new AskActionMessage(nextPlayer.getNickname()));


                } else {


                    this.update(new GenericErrorMessage("SYSTEM",


                            "Cannot move to next player. The game is not in PLAYING state."));


                }


                break;





            case END_GAME:


                System.out.println("=== END OF THE GAME ===");


                calcPoints();





                System.out.println("=== FINAL SCORES ===");


                for (Rocket rocket : game.getPlayers()) {


                    Player p = rocket.getRocketPlayer();


                    System.out.println(p.getNickname() + ": " + p.getScore() + " points");


                }


                break;





            case RE_ENTER_GAME:


                ReEnterGameMessage reEnterMessage = (ReEnterGameMessage) receivedMessage;


                String nickname = reEnterMessage.getNickname();





                if (game.getGameState() == GameState.LOGIN || game.getGameState() == GameState.PRE_GAME) {


                    boolean playerInGame = false;


                    Player existingPlayer = null;





                    for (Rocket rocket : game.getPlayers()) {


                        if (rocket.getRocketPlayer().getNickname().equals(nickname)) {


                            playerInGame = true;


                            existingPlayer = rocket.getRocketPlayer();


                            break;


                        }


                    }





                    if (!playerInGame) {


                        this.update(new GenericErrorMessage(nickname.concat(":NOT_IN_GAME"),


                                "Player " + nickname + " was not in the game."));


                    } else {


                        if (!lobby.contains(nickname)) {


                            lobby.add(nickname);


                            System.out.println(nickname + " has been added back to the lobby.");


                        }





                        this.update(new GenericModelChangeMessage());





                        if (game.getMaxPlayers() == lobby.size() && !refreshed) {


                            game.setGameState(GameState.STARTING);


                            this.update(new StartGameMessage(lobby));


                            System.out.println("Game is starting!");


                        }


                    }


                } else {


                    this.update(new GenericErrorMessage(nickname.concat(":REENTER_FAILED"),


                            "Re-entry not allowed at this stage of the game: " + game.getGameState()));


                }


                break;
             */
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
            case ROTATE_TILE:
                Player rotatingPlayer = game.getPlayerByNickname(receivedMessage.getSender());
                Tile tileToRotate = rotatingPlayer.getTileInHand();

                if (tileToRotate == null) {
                    System.out.println("Error: no tile in hand to rotate.");
                    break;
                }

                // Shift right
                tileToRotate.rotate();

                System.out.println("Tile rotated to the right for player: " + rotatingPlayer.getNickname());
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
            case FLIP_HOURGLASS:
                Player playerFlipping = game.getPlayerByNickname(receivedMessage.getSender());

                Rocket rocket = playerFlipping.getMyRocket();
                game.getBoard().optionalFlipByPlayer(rocket);

                break;

            case DRAW_CARD:

                if (game.getGameState() != GameState.FLIGHT) {
                    System.out.println("Cannot start adventure phase, game is not in FLIGHT state.");
                    break;
                }

                game.getBoard().orderPlayer(); //riordino il rocketArray
                checkPlayersToEliminate();
                askAllPlayersIfTheyWantToRetire();

                Card drawnCard = game.getDeck().drawCard();

                if (drawnCard == null) {
                    System.out.println("No more cards to draw.");
                    // Move to END phase
                    endGame();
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
                    System.out.println("No pending yes/no response expected from " + sender);
                }
                break;

            case BOOLEAN_RESPONSE:
                BooleanResponseMessage booleanResponse = (BooleanResponseMessage) receivedMessage;
                String sender = booleanResponse.getSender();

                if (pendingYesNoResponses.containsKey(sender)) {
                    Consumer<Boolean> callback = pendingYesNoResponses.remove(sender);
                    callback.accept(booleanResponse.getAnswer());
                } else {
                    System.out.println("No pending yes/no response expected from " + sender);
                }
                break;

            case TILE_PLACEMENT:

                TilePlacementResponseMessage response = (TilePlacementResponseMessage) receivedMessage;
                String p = response.getSender();

                // BATTERY
                String batteryKey = makeKey(p, "BATTERY");
                if (pendingTileResponses.containsKey(batteryKey)) {
                    pendingTileResponses.remove(batteryKey).accept(response);
                    break;
                }

                // CARGO
                String cargoKey = makeKey(p, "CARGO");
                if (pendingTileResponses.containsKey(cargoKey)) {
                    pendingTileResponses.remove(cargoKey).accept(response);
                    break;
                }

                //PASSENGER
                String passengerKey = makeKey(p, "PASSENGER");
                if (pendingTileResponses.containsKey(passengerKey)) {
                    pendingTileResponses.remove(passengerKey).accept(response);
                    break;
                }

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

            case PASSENGER_TYPE_RESPONSE:
                PassengerTypeStringMessage response1 = (PassengerTypeStringMessage) receivedMessage;
                String sender2 = response1.getSender();
                String choice = response1.getChoice();

                if (pendingPassengerTypeResponses.containsKey(sender2)) {
                    pendingPassengerTypeResponses.remove(sender2).accept(choice);
                } else {
                    System.out.println("No pending passenger type response for " + sender2);
                }
                break;


            case FINISHED_BUILDING:
                FinishedBuildingMessage msg = (FinishedBuildingMessage) receivedMessage;
                onPlayerFinished(msg.getSender());
            break;

        case NEXT_PLAYER:
            if (game.getGameState() == GameState.IN_GAME) {
                Player activePlayer = game.getPlayerInTurn();
                Player nextPlayer = game.getNextPlayer();
                game.setPlayerInTurn(nextPlayer);

                this.update(new NextPlayerMessage(nextPlayer.getNickname()));
                System.out.println("Now it's " + nextPlayer.getNickname() + "'s turn.");
                this.update(new AskActionMessage(nextPlayer.getNickname()));
            } else {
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

    private void initGame(Game game) {
    }

//metodo da usare per ogni giocatore che finisce la playerBoard
    // o per tutti quelli che non l'hanno finita quando finisce il timer ( poi capire in che ordine)
    public void preparePlayerForGame(Player player) {
        int[] possiblePositions = {0, 3, 5, 6};
        Integer chosenPosition = null;

        for (int pos : possiblePositions) {
            if (game.getBoard().getPathArray()[pos] == null) {
                chosenPosition = pos;
                break;
            }
        }

        if (chosenPosition == null) {
            System.out.println("Error: all starting positions are occupied.");
            return;
        }

        Rocket rocket = player.getMyRocket();
        rocket.setBoardLocation(chosenPosition);
        rocket.setNumRounds(0);

        // Inserisci colore nel path
        game.getBoard().setPathArray(chosenPosition, player.getColor());

        // Setup della board del giocatore
        PlayerBoard board = player.getMyBoard();
        board.checkBoardConnections();
        board.setNumberBatteries();
        board.setPassengerPower(this); // va a chiedere anche alieni ecc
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
    public void askPlanetChoice(String nickname, AskWhichPlanetMessage message, Consumer<Integer> callback) {
        planetChoices.put(nickname, callback);
        update(message);
    }
    public void askTilePlacement(String player, String actionType, Message message, Consumer<TilePlacementResponseMessage> callback) {
        pendingTileResponses.put(makeKey(player, actionType), callback);
        this.update(message);
    }
    public void askKeepCargo(String nickname, AskKeepCargoMessage message, Consumer<Boolean> callback) {
        pendingYesNoResponses.put(nickname, callback);
        this.update(message);
    }
    public void askUseShield(String player, int direction, Consumer<Boolean> callback) {
        pendingYesNoResponses.put(player, callback);
        this.update(new AskUseBatteryShieldMessage(player, direction));
    }
    private String makeKey(String player, String actionType) {
        return player + "_" + actionType;
    }
    public void askPassengerType(String player, AskPassengerTypeMessage message, Consumer<String> callback) {
        pendingPassengerTypeResponses.put(player, callback);
        this.update(message);
    }

    private void checkPlayersToEliminate() {
        List<Rocket> rockets = game.getPlayers();
        List<Player> toEliminate = new ArrayList<>();

        if (rockets.isEmpty()){
            endGame();
            return;
        }

        Rocket leader = rockets.get(0);  // Il primo è quello più avanti
        int leaderPos = rockets.get(0).getNumRounds();

        for (int i = 0; i < rockets.size(); i++) {
            Rocket rocket = rockets.get(i);
            Player player = rocket.getRocketPlayer();
            PlayerBoard board = player.getMyBoard();

            //Controllo se la CHU ha ancora almeno un umano
            boolean hasAstronauts = false;
            Tile[][] matrix = board.getMatrixBoard();
            Tile cHU = matrix[7][7];
            if (cHU instanceof CentralHousingUnit && ((CentralHousingUnit)cHU).countPassengers() > 0) {
                hasAstronauts = true;
            }

            // Verifica doppiaggio (non per il primo)
            boolean isDoubled = false;
            if (rockets.get(i).getNumRounds() < leaderPos) {
                isDoubled = true;
            }

            if (!hasAstronauts || isDoubled) {
                toEliminate.add(player);
            }
        }

        for (Player p : toEliminate) {
            eliminatedPlayer(p);
        }
    }

    public void askAllPlayersIfTheyWantToRetire() {
        for (Rocket rocket : game.getPlayers()) {
            Player player = rocket.getRocketPlayer();
            this.askPlayer(player.getNickname(), new AskRetireMessage(player.getNickname()), answer -> {
                if (answer) {
                    eliminatedPlayer(player);
                }
            });
        }
    }
    public void eliminatedPlayer(Player player) {
        System.out.println(player.getNickname() + " is eliminated from the game.");

        //punti: he can only sell his cargo at half the price
        Tile[][] matrixBoard = player.getMyBoard().getMatrixBoard();
        for (int row = 0; row < matrixBoard.length; row++) {
            for (int col = 0; col < matrixBoard[0].length; col++) {
                Tile tile = matrixBoard[row][col];
                if (tile instanceof Storage) {
                    Storage storage = (Storage) tile;
                    int value = (storage.checkTotalValue())/2; //così è intero non decimale!
                    player.addScore(value);
                }
            }
        }
        // Salva il giocatore nella lista separata
        eliminatedPlayers.add(player);
        // Rimuove il suo Rocket dalla lista dei giocatori attivi
        game.getBoard().deletePlayer(player);
        System.out.println("The score is: " + player.getScore());
    }

    public void endGame() {
        game.getBoard().orderPlayer();
        game.setGameState(GameState.END);

        System.out.println("=== END OF THE GAME ===");
        this.calcPoints();

        System.out.println("=== FINAL SCORES ===");
        for (Rocket rocket : game.getPlayers()) {
            Player pl = rocket.getRocketPlayer();
            System.out.println(pl.getNickname() + ": " + pl.getScore() + " points");
        }
        if (!eliminatedPlayers.isEmpty()) {
            System.out.println("=== ELIMINATED PLAYERS SCORES===");
            for (Player retired : eliminatedPlayers) {
                System.out.println(retired.getNickname() + " (eliminated) - " + retired.getScore() + " points");
            }
        }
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

    /**
     * Chiamato dal controller ogni volta che vuole inviare un messaggio al client
     * Usa la mappa connected clients e trova il destinatario e chiama il metodo notify sul client
     * @param message
     */
    public void update(Message message) {
        String nickname = message.getSender(); //chi riceve il messaggio

        //invio con RMI, ricevo un messaggio dal controller e lo invio al client corretto
        GameClientInterface client = connectedClients.get(nickname);
        if (client != null) {
            try {
                client.notify(message); // invio effettivo
            } catch (RemoteException e) {
                System.out.println("Error sending the message to " + nickname + ": " + e.getMessage());
            }
        } else {
            System.out.println("NO such client registered with the name: " + nickname);
        }
        // per debug
        System.out.println("Sent message type: " + message.getType() + " to " + nickname);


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

            case START_FLIGHT_PHASE:
                System.out.println("Flight Phase Started !");
                break;

                //per settare i passengers
            case ASK_PASSENGER_TYPE:
                AskPassengerTypeMessage askMsg = (AskPassengerTypeMessage) message;
                System.out.println("Player " + askMsg.getSender() + ", choose a passenger type: ASTRONAUTS, BROWN, or PURPLE.");
                break;
            case PASSENGER_TYPE_RESPONSE:
                PassengerTypeStringMessage reply = (PassengerTypeStringMessage) message;
                System.out.println("Player " + reply.getSender() + " chose passenger type: " + reply.getChoice());
                break;
        }
    }


    //PARTE RMI
    private final Map<String, GameClientInterface> connectedClients = new HashMap<>();

    /**
     *
     * @param nickname
     * @param client
     * Salva client anche nel controller che ha una mappa nickname e stub
     * serve a rispondere al client dopo aver elaborato un messaggio.
     */
    public void registerClient(String nickname, GameClientInterface client) {
        connectedClients.put(nickname, client);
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

