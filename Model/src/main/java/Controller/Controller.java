package Controller;
import View.View;

import Message.*;
import Model.*;
import Network.ClientConnection;
import Network.socket.*;

import java.io.Serializable;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class Controller implements CardVisitor, Serializable {
    private Game game;
    boolean allGood;
    private List<String> lobby = new ArrayList<>();
    boolean refreshed;
    private List<Player> onlinePlayers = new ArrayList<>();
    private List<Player> offlinePlayers = new ArrayList<>();
    private Map<String, Consumer<Boolean>> pendingYesNoResponses = new HashMap<>();
    private Map<String, Consumer<Integer>> planetChoices= new HashMap<>();
    private Map<String, Consumer<TilePlacementResponseMessage>> pendingTileResponses = new HashMap<>();
    private Map<String, Consumer<TileToDeleteFromResponse>> pendingTileDeleteResponses = new HashMap<>();
    private List<Player> eliminatedPlayers = new ArrayList<>();
    private Map<String, Consumer<String>> pendingPassengerTypeResponses = new HashMap<>();
    private final Map<String, Consumer<Integer>> pendingMaxPlayersRequests = new HashMap<>();
    private Set<String> firstPlayerMessagesSent = new HashSet<>();
    private Map<String, Consumer<Boolean>> pendingReEnterResponses = new HashMap<>();
    private final Map<String, ClientConnection> connectedClients = new HashMap<>();
    private View view;



    //Constructor
    public Controller(Game game, View view){
        this.view = view;
        this.game = game;
        this.allGood = false;
        this.lobby = new ArrayList<>();
        this.refreshed = false;
    }

    public Controller() {}

    public Game getGame(){return game;}

    public List<Player> getOnlinePlayers() {
        return onlinePlayers;
    }
    public void setOnline(Player player){
        if (offlinePlayers.contains(player)) {
            offlinePlayers.remove(player);}
        onlinePlayers.add(player);
    }
    public List<Player> getOfflinePlayers() {
        return offlinePlayers;
    }
    public void setOffline(Player player){
        if (onlinePlayers.contains(player)) {
            onlinePlayers.remove(player);}
        offlinePlayers.add(player);
    }

    //Imposta il gioco nella fase di costruzione nave quindi azionando clessidra, e notificando i player dell'inizio della fase e delle azioni che possono fare
    public void startBuildPhase() {

        //setup iniziale così ho già in memoria gameboard e deck per dopo
        game.initializeGameBoard();
        game.initializeDeck();


        // 1. Imposta lo stato su BUILDING
        game.setGameState(GameState.BUILDING);

        // 2. Collega il controller alla gameboard (serve per il passaggio a fase FLIGHT)
        game.getBoard().setController(this);

        // 3. Avvia la prima clessidra
        game.getBoard().startFirstHourglass();

        // 4. Invia a ciascun giocatore il messaggio di inizio costruzione
        int hourglassTime = 90; // secondi
        int maxFlips = 3;       // flip totali (il primo parte subito, gli altri 2 possono essere girati)

        System.out.println("Players connected: " + game.getPlayers().size());
        for (Rocket rocket : game.getPlayers()) {
            String nickname = rocket.getRocketPlayer().getNickname();
            System.out.println(nickname);
            broadcast(new StartBuildPhaseMessage(nickname,hourglassTime, maxFlips));
        }

        System.out.println("Building Phase Started !");
    }

    //metodo che imposta la fase di volo notificando i player notificandoli e aggiungedo i vari attributi(batterie, astronauti ecc.) alla playerboard
    public void startFlightPhase() {
        // Imposta lo stato su FLIGHT
        game.setGameState(GameState.FLIGHT);
        //Imposto tutte le carte come accessibili
        game.getDeck().initializeGameDeck();

        // Lista giocatori che non hanno finito la nave
        List<Player> incompletes = new ArrayList<>();

        // Debug
        System.out.println("[DEBUG] Transitioning to FLIGHT phase. Preparing players...");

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

        // Mischio i giocatori incompleti
        Collections.shuffle(incompletes);

        //preparo i giocatori che al termine della clessidra non hanno finito la nave
        for(Player p : incompletes){
            preparePlayerForGame(p);
            System.out.println(p.getNickname() + " didn't complete their ship. Player put in the Gameboard randomly at position: "+ p.getMyRocket().getBoardLocation());
        }

        System.out.println("You can play the first card.");
        startNextAdventureCard();
    }
    // Per gestire il caso in cui non viene azionata la seconda clessidra allora il giocatore che ha finito fa iniziare le ultime due una dopo l'altra
    public void onPlayerFinished(String nickname) {
        Player player = game.getPlayerByNickname(nickname);
        player.setHasCompletedAssembly(true);
        preparePlayerForGame(player);

        int flips = game.getBoard().getHourglassFlip();

        if (flips == 1) {
            System.out.println(nickname + " è il primo a finire! Fa partire subito due clessidre.");
            game.getBoard().optionalFlipByPlayer(player.getMyRocket()); // 2° flip

            //Waiting
            try{
                Thread.sleep(10_000); //da mettere a 90 secondi
            } catch (InterruptedException e) {
                System.out.println("The hourglass has been interrupted");
            }
            game.getBoard().optionalFlipByPlayer(player.getMyRocket()); // 3° flip

        } else if (flips == 2) {
            System.out.println(nickname + " ha finito e fa partire l'ultima clessidra.");
            game.getBoard().optionalFlipByPlayer(player.getMyRocket()); // 3° flip
        }
    }


    public void onMessageReceived(Message receivedMessage, ClientConnection clientConnection) throws Exception {
        System.out.println("[DEBUG][Controller] Ricevuto messaggio: " + receivedMessage.getType() + " da " + receivedMessage.getSender());

        switch (receivedMessage.getType()) {
            case MAX_PLAYERS_FOR_GAME:
                MaxPlayersMessage maxPlayersMessage = (MaxPlayersMessage) receivedMessage;
                System.out.println("[DEBUG] game.getMaxPlayers() attuale: " + game.getMaxPlayers());
                System.out.println("[DEBUG] game.getGameState(): " + game.getGameState());


                if (game.getGameState() == GameState.LOGIN) {

                    if (game.getMaxPlayers() > 0) {
                        this.update(new GenericErrorMessage(
                                maxPlayersMessage.getSender().concat(":GENERIC"),
                                "The players for this game are already set."
                        ));
                    } else if (!game.isInBounds(maxPlayersMessage.getPlayers())) {
                        allGood = false;
                        this.update(new GenericErrorMessage(
                                maxPlayersMessage.getSender().concat(":OUT_OF_BOUNDS"),
                                "The number is not within the correct bounds. It must be 2 <= players <= " + Game.MAX_PLAYERS
                        ));
                    } else {
                        int numPlayers = maxPlayersMessage.getPlayers();
                        game.setMaxPlayers(numPlayers);
                        allGood = true;

                        // Optionally: preallocate lobby or game player list (empty but with initial capacity)
                        game.initializeEmptyLobby(numPlayers);  // You can define this method in Game

                        // Send an empty lobby list back
                        this.broadcast(new ShowLobbyMessage(new ArrayList<>()));
                    }

                } else {
                    this.update(new GenericErrorMessage(
                            maxPlayersMessage.getSender().concat(":GENERIC"),
                            "This message type: " + receivedMessage.getType() +
                                    " is not available for this game state: " + game.getGameState()
                    ));
                }

                System.out.println("allGood is " + allGood);
                break;

//            case USER_INFO:
//                UserInfoForLoginMessage userInfoForLoginMessage = (UserInfoForLoginMessage) receivedMessage;
//
//                if (game.getGameState() == GameState.LOGIN) {
//                    // Check if the nickname is already taken
//                    if (game.isNicknameTaken(userInfoForLoginMessage.getUsername())) {
//                        this.update(new GenericErrorMessage(userInfoForLoginMessage.getSender().concat(":NICKNAME"),
//                                "Username is already taken."));
//                        this.update(new AskNicknameMessage(receivedMessage.getSender()));
//                    } else {
//                        try {
//                            // Add the player to the lobby and move them to the game once the lobby is full
//                            game.addToLobby(userInfoForLoginMessage.getUsername());
//
//                            if (game.getPlayers().size() == Game.MAX_PLAYERS) {
//                                // Once the lobby is full, start the game
//                                game.addFromLobbyToGame();
//                                startBuildPhase();  // start the building phase
//                                this.update(new GenericModelChangeMessage());  // Notify of model change
//                            }
//                        } catch (Exception e) {
//                            throw new RuntimeException(e);
//                        }
//                    }
//                } else {
//                    // Handle invalid message type for the current game state
//                    this.update(new GenericErrorMessage(userInfoForLoginMessage.getSender().concat(":GENERIC"),
//                            "This message type: " + receivedMessage.getType() +
//                                    " is not available for this game state: " + game.getGameState()));
//                }
//                break;

            case JOIN_GAME:

                JoinGameMessage joinMessage = (JoinGameMessage) receivedMessage;

                if (game.getGameState() != GameState.LOGIN) {
                    String errorMessage = String.format("Cannot join. Current game state: %s", game.getGameState());
                    this.update(new GenericErrorMessage(joinMessage.getSender() + ":INVALID_STATE", errorMessage));
                    break;
                }

                String nickname = joinMessage.getNickname();
/**
                // Check if nickname is taken or invalid
                if (game.isNicknameTaken(nickname) || !game.isValidNickname(nickname)) {
                    String reason = game.isNicknameTaken(nickname) ? "already taken" : "invalid";
                    String errorMessage = String.format("The nickname '%s' is %s.", nickname, reason);
                    this.update(new GenericErrorMessage(joinMessage.getSender() + ":NICKNAME_ERROR", errorMessage));
                    this.update(new AskNicknameMessage(joinMessage.getSender()));
                    break;
                }
**/
                // Check if the lobby is already full BEFORE adding
                //if it's the first player, "maxPlayers" =1
                if (game.getLobbySize() >= game.getMaxPlayers()) {
                    this.update(new GenericErrorMessage(joinMessage.getSender() + ":LOBBY_FULL", "Lobby is already full. Cannot join."));
                    break;
                }

                try {
                    game.addToLobby(nickname);
                    System.out.println("Player " + nickname + " added to the lobby."); //scrive anche se non è stato aggiunto

                    // Build player list
                    ArrayList<String> players = new ArrayList<>(game.getLobby());

                    // Send lobby updated
                    this.broadcast(new ShowLobbyMessage(players));

                    // Confirm player has been added successfully
                    this.update(new GenericConfirmationMessage(nickname + ":ADDED_TO_LOBBY", "Added successfully. Current lobby: " + players));

                    // If this is the first player
                    if (players.size() == 1 && !firstPlayerMessagesSent.contains(nickname)) {
                        this.update(new FirstPlayerMessage(nickname, "Welcome, you are the first player to join!"));
                        firstPlayerMessagesSent.add(nickname);
                        this.update(new AskMaxPlayersMessage(nickname, "How many players do you want for this game?")); //Mettere a posto i messaggi
                    }


                    // If lobby is full after adding, start game
                    if (game.getLobbySize() == game.getMaxPlayers()) {
                        game.addFromLobbyToGame();
                        startBuildPhase();
                        this.broadcast(new GenericModelChangeMessage());
                        System.out.println("Game is starting! Build phase begins.");
                    }

                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                break;

            case PICK_CARD:

                PickCardMessage pickCardMessage = (PickCardMessage) receivedMessage;
                Player player1 = game.getPlayerByNickname(receivedMessage.getSender());

                if (game.getGameState() != GameState.BUILDING) {
                    System.out.println("You can't pick a card to look at right now.");
                    break;
                }

                int subdeckIndex= pickCardMessage.getSubdeckIndex();
                Card card = game.getDeck().pickCardFrom(subdeckIndex);
                if (card != null) {
                    //Showing the cart to the player
                    //da fare
                }
                break;


            case PICK_TILE: //deve avere un tasto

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

            case ROTATE_TILE: //deve avere un tasto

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

            case EXPLORE:


                ExplorResponse exploreResponse = (ExplorResponse)receivedMessage;

                Player player = game.getPlayerByNickname(receivedMessage.getSender());

                String answer = exploreResponse.getAnswer();

                if(answer.equals("y"))
                {
                    int number_of_players = player.getMyBoard().checkPassengersPower();
                    this.game.getBoard().movePlayer(player.getMyRocket(), number_of_players);
                    this.game.getBoard().orderPlayer();
                    this.checkPlayersToEliminate();
                    System.out.println("Movements done!!!");
                }
                else
                {
                    System.out.println("No movements done!");
                }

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

                if (row < 5 || row > 9 || col < 4 || col > 10 || forbiddenPositions.contains(pos)) {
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
                placingPlayer.getMyBoard().addTile(tileToPlace, row, col);
                //setting the parametres
                tileToPlace.setRow(row);
                tileToPlace.setCol(col);
                tileToPlace.setPlayerBoard(placingPlayer.getMyBoard());

                placingPlayer.setTileInHand(null); // remove tile from hand now that it's placed

                System.out.println("Tile placed at position: " + pos);
                break;

            case OPTIONAL_FLIP_HOURGLASS:
                Player playerFlipping = game.getPlayerByNickname(receivedMessage.getSender());

                Rocket rocket = playerFlipping.getMyRocket();
                //debug
                System.out.println("[DEBUG] " + playerFlipping.getNickname() + " is attempting to flip the hourglass. Current flips: " + game.getBoard().getHourglassFlip());
                game.getBoard().optionalFlipByPlayer(rocket);
                    break;

            case FINISHED_BUILDING: //quando client finirà nave, il controller riceverà il messaggio e sistemerà nave e girerà clessidre
                FinishedBuildingMessage msg = (FinishedBuildingMessage) receivedMessage;
                onPlayerFinished(msg.getSender());
                break;

            case DRAW_CARD:
                if (game.getGameState() != GameState.FLIGHT) {
                    System.out.println("Cannot start adventure phase, game is not in FLIGHT state.");
                    break;
                }

                //After the first card, we check these every time
                if(game.getDeck().getGameDeck().size() < 12 ){
                    checkPlayersToEliminate();
                    askAllPlayersIfTheyWantToRetire(0);
                }

                Card drawnCard = game.getDeck().drawCard();
//

                if ((game.getDeck().getGameDeck().size() == 0) || (drawnCard == null)) {
                    System.out.println("No more cards to draw.");
                    // Move to END phase
                    endGame();
                    break;
                }

                // Showing the card to everyone (con grafica)
                System.out.println("Card drawn: " + drawnCard);

                // Playing the card
                drawnCard.accept(this, game.getBoard(), this);
                // drawnCard.accept(new CardEffectVisitor(), game.getBoard(), this);

                break;

            case BOOLEAN_RESPONSE:


                BooleanResponseMessage booleanResponse = (BooleanResponseMessage) receivedMessage;
                String sender1 = booleanResponse.getSender();



                if (pendingYesNoResponses.containsKey(sender1)) {
                    Consumer<Boolean> callback = pendingYesNoResponses.remove(sender1);
                    callback.accept(booleanResponse.getAnswer());
                } else {
                    System.out.println("No pending yes/no response expected from " + sender1);
                }
                break;


            case USE_BATTERY_SHIELD:

                UseBatteryResponse useBatteryShieldResponse = (UseBatteryResponse) receivedMessage;
                String sender = useBatteryShieldResponse.getSender();
                Player shieldPlayer = game.getPlayerByNickname(sender);

                shieldPlayer.getMyBoard().removeBatteries(this);

                System.out.println("A battery has been removed from the " + sender + "'s playerboard!!");

                break;

            case CARGO_PLACEMENT_RESPONSE:
                CargoPlacementResponse cargoPlacementResponse = (CargoPlacementResponse) cargoPlacementResponse;

                String sender = cargoPlacementResponse.getSender();

                int row = cargoPlacementResponse.getRow();
                int col = cargoPlacementResponse.getCol();
                Storage tile = cargoPlacementResponse.getTile();

                // Step 5: Add the cargo to the storage.
                boolean success = tile.addCargo(cargoPlacementResponse.getCargo());
                if (success) {
                    System.out.println("Cargo placed successfully on the storage tile.");
                 } else {
                    System.out.println("Error: Unable to place cargo.");
                 }



            case WHICH_PLANET_RESPONSE:
                WhichPlanetResponseMessage planetChoiceMsg = (WhichPlanetResponseMessage) receivedMessage;
                String sender = planetChoiceMsg.getSender();
                int planetId = planetChoiceMsg.getChosenPlanet();

                if (planetChoices.containsKey(sender)) {
                    planetChoices.remove(sender).accept(planetId);
                } else {
                    System.out.println("No pending planet choice for: " + sender);
                }



                break;

            case TILE_PLACEMENT:
                TileToDeleteFromResponse response = (TileToDeleteFromResponse) receivedMessage;
                String p = response.getSender();

                // BATTERY
                String batteryKey = makeKey(p, "BATTERY");
                if (pendingTileDeleteResponses.containsKey(batteryKey)) {
                    pendingTileDeleteResponses.remove(batteryKey).accept(response);
                    break;
                }

                // CARGO
                String cargoKey = makeKey(p, "CARGO");
                if (pendingTileDeleteResponses.containsKey(cargoKey)) {
                    pendingTileDeleteResponses.remove(cargoKey).accept(response);
                    break;
                }

                //PASSENGER
                String passengerKey = makeKey(p, "PASSENGER");
                System.out.println("Received key: " + passengerKey);
                if (pendingTileDeleteResponses.containsKey(passengerKey)) {
                    pendingTileDeleteResponses.remove(passengerKey).accept(response);
                    break;
                }

                System.out.println("No pending tile placement action found for: " + p);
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

            case PASSENGER_TILE_RESPONSE:

                PassengerTileResponse response = (PassengerTileResponse)receivedMessage;
                Player player = this.game.getPlayerByNickname(response.getSender());
                String sender = response.getSender();
                int answer = response.getAnswer();
                int passengerChoice = response.getPassengerChoice();
                Tile selectedTile = response.getSelectedTile();

                if (selectedTile instanceof HousingUnit housingTile) {

                    if (answer == 1)
                    {
                        //Add
                        if(housingTile.countPassengers() <= 2 || !housingTile.hasAlien())
                        {
                            if (passengerChoice == 1) {
                                // Add an astronaut
                                housingTile.addAstronauts();
                                System.out.println("Astronaut added successfully!");
                            } else if (passengerChoice == 2) {
                                // Add an alien
                                housingTile.addAlien();
                                System.out.println("Alien added successfully!");
                            } else {
                                System.out.println("Invalid choice. No passenger added.");
                            }
                        }
                    }
                    else
                    {
                        //Remove
                        if (housingTile.countPassengers() > 0) {
                            // Remove the passenger (either an astronaut or alien)
                            housingTile.removeAstronauts();  // Assume this handles removing a passenger
                            System.out.println("Passenger removed successfully!");
                        } else {
                            System.out.println("No passengers to remove.");
                        }
                    }

                }
                else
                {
                    System.out.println("The selected tile is not an housing unit!");
                }


//          case MOVE_PHASE:
//
//                if (game.getGameState() != GameState.BUILDING) {
//                    System.out.println("Cannot move to FLIGHT phase. Current state: " + game.getGameState());
//                    break;
//                }
//
//                System.out.println("Moving to FLIGHT phase...");
//
//                // Update the game state
//                game.setGameState(GameState.FLIGHT);
//
//                System.out.println("Game is now in FLIGHT phase.");
//                break;

            case END_GAME:
                System.out.println("=== END OF THE GAME ===");
                calcPoints();

                System.out.println("=== FINAL SCORES ===");
                for (Rocket r : game.getPlayers()) {
                    Player p1 = r.getRocketPlayer();
                    System.out.println(p1.getNickname() + ": " + p1.getScore() + " points");
                }
                break;



            case RE_ENTER_GAME:
                ReEnterGameMessage reEnterMessage = (ReEnterGameMessage) receivedMessage;
                String nick = reEnterMessage.getNickname();

                if (game.getGameState() == GameState.LOGIN || game.getGameState() == GameState.PRE_GAME) {
                    boolean playerInGame = false;
                    Player existingPlayer = null;

                    // Check if the player is already in the game
                    for (Rocket r2 : game.getPlayers()) {
                        if (r2.getRocketPlayer().getNickname().equals(nick)) {
                            playerInGame = true;
                            existingPlayer = r2.getRocketPlayer();
                            break;
                        }
                    }

                    // If the player is not in the game, ask if they want to re-enter
                    if (!playerInGame) {
                        this.update(new AskReEnterGameMessage(receivedMessage.getSender(), nick));
                    } else {
                        this.update(new GenericErrorMessage(nick.concat(":ALREADY_IN_GAME"),
                                "Player " + nick + " is already in the game."));
                    }
                } else {
                    this.update(new GenericErrorMessage(nick.concat(":REENTER_FAILED"),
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

    //metodo da usare per ogni giocatore che finisce la playerBoard
    // o per tutti quelli che non l'hanno finita quando finisce il timer (poi capire in che ordine)
    public void preparePlayerForGame(Player player) {
        int[] possiblePositions = {23, 20, 18, 17};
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
        System.out.println("Location of "+rocket.getRocketPlayer().getNickname()+": " + chosenPosition);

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
        game.getBoard().orderPlayer(); //riordino il rocketArray
        Player firstPlayer = game.getPlayers().get(0).getRocketPlayer();
        this.update(new AskDrawCardMessage(firstPlayer.getNickname())); // messaggio di richiesta
    }

    // Method to ask the player for the maximum number of players in the game
    public void askMaxPlayers(String playerNickname, AskMaxPlayersMessage message, Consumer<Integer> callback) {
        // Save the callback associated with the player
        pendingMaxPlayersRequests.put(playerNickname, callback);
        // Send the message to the player asking for the number of players
        this.update(message);
    }

    public CompletableFuture<Boolean> askPlayerAsync(String nickname, Message message) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();

        pendingYesNoResponses.put(nickname, answer -> {
            future.complete(answer);
        });

        this.update(message);
        return future;
    }


    public CompletableFuture<Integer> askPlanetChoiceAsync(String nickname, Message message) {
        CompletableFuture<Integer> future = new CompletableFuture<>();

        planetChoices.put(nickname, choice -> {
            future.complete(choice);
        });

        this.update(message);
        return future;
    }


    public CompletableFuture<String> askPassengerTypeAsync(String playerNickname, AskPassengerTypeMessage message) {
        CompletableFuture<String> future = new CompletableFuture<>();
        pendingPassengerTypeResponses.put(playerNickname, future::complete);
        this.update(message);
        return future;
    }

    public CompletableFuture<Boolean> askKeepCargoAsync(String player, AskKeepCargoMessage message) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();
        pendingYesNoResponses.put(player, future::complete);
        this.update(message);
        return future;
    }

    public CompletableFuture<TileToDeleteFromResponse> askTilePlacementAsync(String player, String actionType, Message message) {
        CompletableFuture<TileToDeleteFromResponse> future = new CompletableFuture<>();
        String key = makeKey(player, actionType);
        System.out.println("Expected key: " + key);
        pendingTileDeleteResponses.put(makeKey(player, actionType), future::complete);
        this.update(message);
        return future;
    }
    private String makeKey(String player, String actionType) {
        return player + "_" + actionType;
    }

    public CompletableFuture<Boolean> askUseShieldAsync(String player, int direction) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();
        pendingYesNoResponses.put(player, future::complete);
        this.update(new AskUseBatteryShieldMessage(player, direction));
        return future;
    }

    public void askReEnterGame(String playerNickname, Consumer<Boolean> onResponse) {
        pendingReEnterResponses.put(playerNickname, onResponse);
        this.update(new AskReEnterGameMessage("Controller", playerNickname));
    }

    /**
     * getter method for lobby
     *
     * @return List of nicknames (players who are waiting in the lobby)
     */
    public List<String> getLobby() {
        return lobby;
    }



    public void checkPlayersToEliminate() {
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

    public void askAllPlayersIfTheyWantToRetire(int index) {
        List<Rocket> rockets = game.getPlayers();
        if (index >= rockets.size()) return;

        Player player = rockets.get(index).getRocketPlayer();
        if(offlinePlayers.contains(player)){
            askAllPlayersIfTheyWantToRetire(index + 1);
        }else{
            this.askPlayerAsync(player.getNickname(), new AskRetireMessage(player.getNickname()))
                    .thenAccept(answer -> {
                        if (answer) {
                            eliminatedPlayer(player);
                        }
                        askAllPlayersIfTheyWantToRetire(index + 1);  // CHIAMA IL PROSSIMO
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

        Player winner = null;
        double highestScore = -1;

        // Print scores for all players and find the highest score
        for (Rocket rocket : game.getPlayers()) {
            Player pl = rocket.getRocketPlayer();
            System.out.println(pl.getNickname() + ": " + pl.getScore() + " points");

            // Check if this player has the highest score
            if (pl.getScore() > highestScore) {
                highestScore = pl.getScore();
                winner = pl;
            }
        }

        // Check if there are eliminated players and print their scores
        if (!eliminatedPlayers.isEmpty()) {
            System.out.println("=== ELIMINATED PLAYERS SCORES ===");
            for (Player retired : eliminatedPlayers) {
                System.out.println(retired.getNickname() + " (eliminated) - " + retired.getScore() + " points");
            }
        }

        // Display the winner of the game
        if (winner != null) {
            System.out.println("=== WINNER ===");
            System.out.println("Congratulations " + winner.getNickname() + "! You have won with " + highestScore + " points!");

            //invio messaggio a tutti i client
            broadcast(new WinnerMessage("all", winner.getNickname(), highestScore));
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

    //da modificare ogni volta che si usa con un nuovo caso

    /**
     * Chiamato dal controller ogni volta che vuole inviare un messaggio al client
     * Usa la mappa connected clients e trova il destinatario e chiama il metodo notify sul client
     * @param message
     */


    /**
     * metodo che il server chiama ogni pochi secondi per verificare
     * lo stato di ogni client collegato
     */

    public void checkAlivePlayers() {
        List<Rocket> toMoveOffline = new ArrayList<>();
        List<Rocket> toMoveOnline = new ArrayList<>();

        for (Rocket rocket : game.getPlayers()) {
            Player player = rocket.getRocketPlayer();


            ClientConnection connection = connectedClients.get(player.getNickname());

            if (connection == null) {
                continue;
            }

            boolean reachable = connection.ping();

            if (reachable && offlinePlayers.contains(player)){
                toMoveOnline.add(rocket);
            } else if (!reachable && onlinePlayers.contains(player)) {
                toMoveOffline.add(rocket);
            }
        }

        for (Rocket rocket : toMoveOffline) {
            Player player = rocket.getRocketPlayer();
            setOffline(player);
            System.out.println("[DISCONNECTION] " + player.getNickname() + " is now OFFLINE.");
        }

        for (Rocket rocket: toMoveOnline) {
            Player player = rocket.getRocketPlayer();
            setOnline(player);
            System.out.println("[RECONNECTED] " + player.getNickname() + " is now ONLINE.");
        }
    }






    public void update(Message message) {

        String nickname = message.getSender();
        String cleanNickname = nickname.split(":")[0];// Prendi solo la parte prima dei ":"

        System.out.println("[DEBUG][Controller] Update del messaggio " + message.getType() + " al client: " + nickname);

        ClientConnection client = connectedClients.get(cleanNickname);
        System.out.println(client);
        if (client != null) {
            client.notifyClient(message);
        } else {
            System.out.println("NO such client registered with the name: " + cleanNickname);
        }

        System.out.println("Sent message type: " + message.getType() + " to " + cleanNickname);
/**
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
            case TILE_PLACEMENT:
                TilePlacementResponseMessage tileResp = (TilePlacementResponseMessage) message;
                System.out.println("Player " + tileResp.getSender() + " chose to place a tile at: (" + tileResp.getRow() + ", " + tileResp.getCol() + ")");
                break;
            case ASK_DRAW_CARD:
                AskDrawCardMessage drawMsg = (AskDrawCardMessage) message;
                System.out.println("Player " + drawMsg.getSender() + ", draw the next adventure card.");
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

            case ASK_KEEP_CARGO:
                AskKeepCargoMessage keepCargoMsg = (AskKeepCargoMessage) message;
                System.out.println("Player " + keepCargoMsg.getSender() + ", do you want to place the cargo of value " + keepCargoMsg.getCargoType());
                break;
            case ASK_CARGO_TILE:
                AskCargoPlacementMessage cargoMsg = (AskCargoPlacementMessage) message;
                System.out.println("Player " + cargoMsg.getSender() + ", choose where to place cargo value: " + cargoMsg.getCargoType());
                break;

            case ASK_BATTERY_TILE:
                AskBatteryTileMessage batteryMsg = (AskBatteryTileMessage) message;
                System.out.println("Player " + batteryMsg.getSender() + ", choose the tile from which to remove a battery.");
                break;
            case ASK_PASSENGER_TILE:
                AskPassengerTileMessage passMsg = (AskPassengerTileMessage) message;
                System.out.println("Player " + passMsg.getSender() +
                        ", choose a tile to remove a passenger from.");
                break;

            case ASK_USE_BATTERY_SHIELD:
                AskUseBatteryShieldMessage shieldMsg = (AskUseBatteryShieldMessage) message;
                System.out.println("Player " + shieldMsg.getSender() + ", do you want to use a battery to activate your shield from direction " + shieldMsg.getDirection() + "?");
                break;
            case ASK_USE_BATTERY_DRILL:
                AskUseBatteryDrillMessage drillMsg = (AskUseBatteryDrillMessage) message;
                System.out.println("Player " + drillMsg.getSender() + ", do you want to use a battery to power the drill?");
                break;
            case ASK_USE_BATTERY_HEATER:
                AskUseBatteryHeaterMessage heaterMsg = (AskUseBatteryHeaterMessage) message;
                System.out.println("Player " + heaterMsg.getSender() + ", do you want to use a battery to power the heater?");
                break;

            case START_FLIGHT_PHASE:
                System.out.println("Flight Phase Started!");
                break;

            //per settare i passengers
            case ASK_PASSENGER_TYPE:
                AskPassengerTypeMessage askMsg = (AskPassengerTypeMessage) message;
                System.out.println("Player " + askMsg.getSender() + ", choose a passenger type: ASTRONAUTS, BROWN, or PURPLE for tile at row "
                    + askMsg.getRow() + ", column " + askMsg.getColumn() + ".");
                break;
            case PASSENGER_TYPE_RESPONSE:
                PassengerTypeStringMessage reply = (PassengerTypeStringMessage) message;
                System.out.println("Player " + reply.getSender() + " chose passenger type: " + reply.getChoice());
                break;

            // Handle the new ASK_MAX_PLAYERS case
            case ASK_MAX_PLAYERS:
                AskMaxPlayersMessage maxPlayersMsg = (AskMaxPlayersMessage) message;
                System.out.println("Player " + maxPlayersMsg.getSender() +
                        ", how many players should be in the game? Please specify a number.");
                break;

            // Handle the new ASK_REENTER_GAME case
            case ASK_RE_ENTER_GAME:
                AskReEnterGameMessage reEnterMsg = (AskReEnterGameMessage) message;
                System.out.println("Player " + reEnterMsg.getSender() +
                        ", would you like to re-enter the game? Please confirm.");
                break;
        }
 **/





    }
    //metodo per mandare messaggi generali a tutti i client
    public void broadcast(Message message) {
        System.out.println("[DEBUG][Controller] Broadcast del messaggio " + message.getType() + " ai client registrati:");
        for (String nickname : connectedClients.keySet()) {
            ClientConnection client = connectedClients.get(nickname);
            client.notifyClient(message);
        }
    }

    public Map<String, ClientConnection> getConnectedClients()
    {
        return this.connectedClients;
    }



    //PARTE RMI
    /**
     *
     * @param nickname
     * Salva client anche nel controller che ha una mappa nickname e stub
     * serve a rispondere al client dopo aver elaborato un messaggio.
     */
    public void registerClient(String nickname, ClientConnection clientConnection) {
        this.connectedClients.put(nickname, clientConnection);
        System.out.println("[Controller] Client " + nickname + " registered in controller.");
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
    public void visit(Stardust stardust, Gameboard gameboard,  Controller controller) {
        stardust.playCard(gameboard, controller);
    }

    public void addSocketClientHandler(SocketClientConnection handler) {
    }
}