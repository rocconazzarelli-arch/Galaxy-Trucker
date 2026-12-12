package Controller;

import Message.*;
import Model.*;
import Network.ClientConnection;


import java.io.Serializable;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import observer.ViewObservable;

public class Controller implements CardVisitor, Serializable {
    private Game game;
    boolean allGood;
    private List<String> lobby = new ArrayList<>();
    boolean refreshed;
    private List<Player> onlinePlayers = new ArrayList<>();
    private List<Player> offlinePlayers = new ArrayList<>();
    private Map<String, Consumer<Boolean>> pendingYesNoResponses = new HashMap<>();
    private Map<String, Consumer<Integer>> planetChoices= new HashMap<>();
    //private Map<String, Consumer<TilePlacementResponseMessage>> pendingTileResponses = new HashMap<>();
    private Map<String, Consumer<TileToDeleteFromResponse>> pendingTileDeleteResponses = new HashMap<>();
    private List<Player> eliminatedPlayers = new ArrayList<>();
    private Map<String, Consumer<String>> pendingPassengerTypeResponses = new HashMap<>();
    private Set<String> firstPlayerMessagesSent = new HashSet<>();
    private Map<String, Consumer<Boolean>> pendingReEnterResponses = new HashMap<>();

    protected final Map<String, ClientConnection> connectedClients = new HashMap<>();
    private boolean isLearningFlight = false;  // Flag for the trial flight

    private final AtomicInteger finishedPlayers = new AtomicInteger(0);


    /**
     * Main constructor for the controller
     * @param game
     */
    public Controller(Game game){
        this.game = game;
        this.allGood = false;
        this.lobby = new ArrayList<>();
        this.refreshed = false;
    }

    public Controller() {}

    /**
     * Method getter for returning the game
     * @return the game requested
     */
    public Game getGame(){return game;}

    //Online and Offline players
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

    //Learning flight
    public boolean isLearningFlight() {
        return this.isLearningFlight;
    }
    public void setLearningFlight(boolean isLearningFlight) {
        this.isLearningFlight = isLearningFlight;
    }

    //true if at least one of the four cells around the position holds a tile; the cells outside the board count as empty
    private static boolean touchesATile(Tile[][] board, int row, int col) {
        return row > 0 && board[row-1][col] != null
                || row < board.length - 1 && board[row+1][col] != null
                || col > 0 && board[row][col-1] != null
                || col < board[row].length - 1 && board[row][col+1] != null;
    }

    //Puts the game in the ship-building phase: starts the hourglass and tells the players that the phase has begun and what they can do
    public void startBuildPhase() {

        //first setup, so that gameboard and deck are already in memory for later
        this.game.initializeGameBoard();
        this.game.initializeDeck();

        this.game.setGameState(GameState.BUILDING);


        //Starts the first hourglass
        int hourglassTime= 0;
        int maxFlips= 0;
        if(!this.isLearningFlight) {
            game.getBoard().startFirstHourglass();

            hourglassTime = 90; // seconds
            maxFlips = 3;       // flips in total (the first starts at once, the other 2 can be turned)
        }
        System.out.println("Players connected: " + game.getRockets().size());
        for (Rocket rocket : game.getRockets()) {
            String nickname = rocket.getRocketPlayer().getNickname();
            System.out.println(nickname);
            List<String> players = game.getRockets().stream()
                    .map(Rocket::getRocketPlayer)
                    .map(Player::getNickname)
                    .collect(Collectors.toList());
            List<String> tileIds = game.getFaceDownTiles()
                    .stream()
                    .map(Tile::getImageId)
                    .toList();
            String color = rocket.getRocketPlayer().getColor();
            update(new StartBuildPhaseMessage(nickname,hourglassTime, maxFlips, tileIds, players, color));
        }

        System.out.println("Building Phase Started !");

        //simulation
        for (Rocket rocket : game.getRockets()) {
            String nickname = rocket.getRocketPlayer().getNickname();
            // Starts one thread for each player
            this.update(new SimulationMessage(nickname, isLearningFlight));
        }
    }


    //method that starts the flight phase: notifies the players and adds the various attributes (batteries, astronauts, etc.) to the playerboard
    public void startFlightPhase() {

        // Sets the state to FLIGHT
        game.setGameState(GameState.FLIGHT);
        //Makes all the cards accessible
        game.getDeck().initializeGameDeck();

        // List of the players who have not finished their ship
        List<Player> incompletes = new ArrayList<>();

        // Debug
        System.out.println("[DEBUG] Transitioning to FLIGHT phase. Preparing players...");

        // Prepares the players who have finished their ship (from the GUI)
        for (Rocket rocket : game.getRockets()) {
            Player player = rocket.getRocketPlayer();
            if (player.hasCompletedAssembly()) {
                System.out.println(player.getNickname() + " has completed the ship.");
            } else {
                incompletes.add(player);
            }
        }

        // Shuffles the players who are not finished
        Collections.shuffle(incompletes);

        //prepares the players who have not finished their ship when the hourglass runs out
        for(Player p : incompletes){
            preparePlayerForGame(p);
            System.out.println(p.getNickname() + " didn't complete their ship. Player put in the Gameboard randomly at position: "+ p.getMyRocket().getBoardLocation());
            update(new GenericConfirmationMessage(p.getNickname(), true, "You didn't complete your ship. You will be put in the Gameboard randomly at position: "+ p.getMyRocket().getBoardLocation()));
        }

        System.out.println("You can play the first card!");


        /**
         * Maps used to pass all the neccessary tools to play the game using the adventure cards in the FlightPhase
         * Assigning each player each a matrix of their ship, various characters of the game and starting the adventure
         * card from the first player.
         */
        Map<String, TileInfo[][]> playerMatrixes = new HashMap<>();
        Map<String, Integer> batteriesMap = new HashMap<>();
        Map<String, Integer> cargoMap = new HashMap<>();
        Map<String, Integer> passengersMap = new HashMap<>();
        Map<String, Integer> aliensMap = new HashMap<>();
        Map<String, Double> pointsMap = new HashMap<>();

        List<String> players = game.getRockets().stream()
                .map(Rocket::getRocketPlayer)
                .map(Player::getNickname)
                .collect(Collectors.toList());

        for(String nickname: connectedClients.keySet()) {
            Player p = game.getPlayerByNickname(nickname);

            Tile[][] matrix = p.getMyBoard().getMatrixBoard();
            int numRows = 10;
            int numCols = 11;

            TileInfo[][] idMatrix = new TileInfo[numRows][numCols];
            for (int i = 0; i < numRows; i++) {
                for (int j = 0; j < numCols; j++) {
                    if (matrix[i][j] != null) {
                        String id = matrix[i][j].getImageId();
                        int rotations = matrix[i][j].getRotations();
                        idMatrix[i][j] = new TileInfo(id, rotations);
                    }
                }
            }
            playerMatrixes.put(nickname, idMatrix);
            batteriesMap.put(nickname, p.getMyBoard().getNumberBatteries());
            cargoMap.put(nickname, p.getMyBoard().countTotalCargo());
            passengersMap.put(nickname, p.getMyBoard().checkPassengersPower());
            aliensMap.put(nickname, p.getMyBoard().getAlienNumber());
            pointsMap.put(nickname, p.getScore());
        }
        for(String nickname: connectedClients.keySet()){
            update(new StartFlightPhaseMessage(nickname, game.getBoard().getPathArray(),players, playerMatrixes, batteriesMap, cargoMap
                    , passengersMap, aliensMap,pointsMap, isLearningFlight));
        }
        startNextAdventureCard();
    }

    /**
     * Method for the learning flight that sets the game in the flight phase after tha learning flight building phase
     */
    public void startLearningFlightPhase(){
        // Sets the state to FLIGHT
        game.setGameState(GameState.FLIGHT);
        //Makes all the cards accessible
        game.getDeck().initializeGameDeck();

        System.out.println("You can play the first card!");
        Map<String, TileInfo[][]> playerMatrixes = new HashMap<>();
        Map<String, Integer> batteriesMap = new HashMap<>();
        Map<String, Integer> cargoMap = new HashMap<>();
        Map<String, Integer> passengersMap = new HashMap<>();
        Map<String, Integer> aliensMap = new HashMap<>();
        Map<String, Double> pointsMap = new HashMap<>();

        List<String> players = game.getRockets().stream()
                .map(Rocket::getRocketPlayer)
                .map(Player::getNickname)
                .collect(Collectors.toList());

        for(String nickname: connectedClients.keySet()) {
            Player p = game.getPlayerByNickname(nickname);
            //from a matrix of tiles to a matrix of strings
            Tile[][] matrix = p.getMyBoard().getMatrixBoard();
            int numRows = 10;
            int numCols = 10;

            TileInfo[][] idMatrix = new TileInfo[numRows][numCols];
            for (int i = 0; i < numRows; i++) {
                for (int j = 0; j < numCols; j++) {
                    if (matrix[i][j] != null) {
                        String id = matrix[i][j].getImageId();
                        int rotations = matrix[i][j].getRotations();
                        idMatrix[i][j] = new TileInfo(id, rotations);
                    }
                }
            }
            playerMatrixes.put(nickname, idMatrix);
            batteriesMap.put(nickname, p.getMyBoard().getNumberBatteries());
            cargoMap.put(nickname, p.getMyBoard().countTotalCargo());
            passengersMap.put(nickname, p.getMyBoard().checkPassengersPower());
            aliensMap.put(nickname, p.getMyBoard().getAlienNumber());
            pointsMap.put(nickname, p.getScore());
        }
        for(String nickname: connectedClients.keySet()){
            update(new StartFlightPhaseMessage(nickname, game.getBoard().getPathArray(), players, playerMatrixes, batteriesMap, cargoMap, passengersMap, aliensMap, pointsMap, isLearningFlight));
        }
        startNextAdventureCard();
    }

    /**
     *  Method that works when the first player finish his ship and actions
     *  the last or last two hourglass.
     * @param nickname string of the assigned nickname associated to the connected client
     */
    public void onPlayerFinished(String nickname) {
        Player player = game.getPlayerByNickname(nickname);
        player.setHasCompletedAssembly(true);
        preparePlayerForGame(player);

        //If it's the first player
        if(player.getMyRocket().getBoardLocation()== 23){
            int flips = game.getBoard().getHourglassFlip();
            if (flips == 1) {
                broadcast(new GenericConfirmationMessage(nickname, false,nickname + " is the first to finish! Two hourglasses start at once."));
                game.getBoard().lastPlayerFlip(player.getMyRocket()); // 2° flip
                game.getBoard().lastPlayerFlip(player.getMyRocket()); // 3° flip

            } else if (flips == 2) {
                broadcast(new GenericConfirmationMessage(nickname, false,nickname + " has finished and starts the last hourglass."));
                game.getBoard().lastPlayerFlip(player.getMyRocket()); // 3° flip
            }
        }
    }

    /**
     * Main method that controls the logic of the game
     * @param receivedMessage the message received from the sender
     * @param clientConnection the connected client
     * @throws Exception if message is not received from the server
     */


    public void onMessageReceived(Message receivedMessage, ClientConnection clientConnection) throws Exception {

        switch (receivedMessage.getType()) {

            case MAX_PLAYERS_FOR_GAME:
                MaxPlayersMessage maxPlayersMessage = (MaxPlayersMessage) receivedMessage;

                if (game.getGameState() == GameState.LOGIN) {

                    if (game.getMaxPlayers() > 1) {
                        this.update(new GenericErrorMessage(maxPlayersMessage.getSender().concat(":GENERIC"), false,  "The players for this game are already set at : " + game.getMaxPlayers()));
                    } else if (!game.isInBounds(maxPlayersMessage.getPlayers())) {
                        allGood = false;
                        this.update(new GenericErrorMessage(
                                maxPlayersMessage.getSender().concat(":OUT_OF_BOUNDS"), false,
                                "The number is not within the correct bounds. It must be 2 <= players <= " + Game.MAX_PLAYERS
                        ));
                    } else {
                        int numPlayers = maxPlayersMessage.getPlayers();
                        game.setMaxPlayers(numPlayers);
                        allGood = true;
                    }

                } else {
                    this.update(new GenericErrorMessage(
                            maxPlayersMessage.getSender().concat(":GENERIC"), false,
                            "This message type: " + receivedMessage.getType() +
                                    " is not available for this game state: " + game.getGameState()
                    ));
                }

                System.out.println("allGood is " + allGood);
                break;

            case LEARNING_FLIGHT:
                LearningFlightResponse lfMess= (LearningFlightResponse) receivedMessage;
                if(lfMess.getResponse()){
                    this.isLearningFlight = true;
                }
                break;

            case JOIN_GAME:
                JoinGameMessage joinMessage = (JoinGameMessage) receivedMessage;
                String fullSender = joinMessage.getSender();

//                if (game.getGameState() != GameState.LOGIN) {
//                    this.update(new GenericErrorMessage(fullSender, false, "Cannot join. Current game state: " + game.getGameState()));
//                    break;
//                }

                String nickname = joinMessage.getSender();
                boolean isTaken = game.isNicknameTaken(nickname);
                boolean isValid = game.isValidNickname(nickname);

                if (!isValid) {

                    String reason = isValid ? "already taken" : "invalid";
                    this.update(new GenericErrorMessage(joinMessage.getSender() + ":NICKNAME_ERROR",
                            false,String.format("The nickname '%s' is %s.", nickname, reason)));
                    this.update(new AskNicknameMessage(joinMessage.getSender()));
                    break;
                }

                if (game.getLobbySize() >= game.getMaxPlayers()) {
                    this.update(new GenericErrorMessage(joinMessage.getSender() + ":LOBBY_FULL", false,
                            "Lobby is already full. Cannot join."));
                    this.update(new MaxPlayerReached(nickname, "Max number of player reached for this lobby!!"));
                    break;
                }

                // register the client (after all the checks)
                System.out.println("JOIN_GAME received from " + nickname + " → conn: " + clientConnection);

                try {
                    game.addToLobby(nickname);
                    System.out.println("Player " + nickname + " added to the lobby.");

                    if (joinMessage.getChanged())
                    {
                        this.update(new NewNicknameUpdate(fullSender, fullSender, joinMessage.getChanged()));
                    }

                    ArrayList<String> players = new ArrayList<>(game.getLobby());
                    this.broadcast(new ShowLobbyMessage(players));
                    this.update(new GenericConfirmationMessage(nickname,false,
                            "Added successfully. Current lobby: " + players));

                    if (players.size() == 1 && firstPlayerMessagesSent.add(nickname)) {
                        this.update(new FirstPlayerMessage(nickname, "Welcome, you are the first player to join!"));
                        this.update(new AskMaxPlayersMessage(nickname, "How many players do you want for this game?"));
                        this.update(new AskLearningFlightMessage(nickname));
                    }

                    if (players.size() == game.getMaxPlayers() && players.size() > 1) {
                        game.addFromLobbyToGame();
                        this.startBuildPhase();
                    }

                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                break;


            case PICK_CARD:
                PickCardMessage pickCardMessage = (PickCardMessage) receivedMessage;
                Player player1 = game.getPlayerByNickname(receivedMessage.getSender());

                if (game.getGameState() != GameState.BUILDING) {
                    this.update(new GenericErrorMessage(player1.getNickname(), true,"You can't pick a card to look at right now."));
                    break;
                }

                int subdeckIndex= pickCardMessage.getSubdeckIndex();
                Card card = game.getDeck().pickCardFrom(subdeckIndex);
                if (card != null) {
                    this.update(new GenericConfirmationMessage(player1.getNickname(), false,"The card is: " + card));
                }
                this.update(new SimulationMessage(player1.getNickname(), isLearningFlight));
                break;


            case PICK_TILE:

                PickTileMessage pickTileMessage = (PickTileMessage) receivedMessage;
                Player player = game.getPlayerByNickname(receivedMessage.getSender());

                if (game.getGameState() != GameState.BUILDING) {
                    this.update(new GenericErrorMessage(player.getNickname(), false,"You can't pick a tile right now."));
                    break;
                }

                if (player.getTileInHand() != null) {
                    this.update(new GenericErrorMessage(player.getNickname(), false,"The player already has a tile in hand"));
                    break;
                }

                Tile drawnTile;

                if (pickTileMessage.isFromStock()) {
                    int stockIndex = pickTileMessage.getStockIndex();
                    Tile[] stock = player.getMyBoard().getStockInitialArray();

                    if (stock[0]== null && stock[1] == null){
                        this.update(new GenericErrorMessage(player.getNickname(), false,"No stock tiles available."));
                        this.update(new SimulationMessage(player.getNickname(), isLearningFlight));
                        break;
                    }

                    if (stockIndex == -1){
                        //Printing the current stock
                        for (int i = 0; i < stock.length; i++) {
                            if (stock[i] != null) {
                                Tile tile = stock[i];
                                this.update(new GenericConfirmationMessage(player.getNickname(), false, i + ". " + tile + " [sx, up, dx, down] = " + Arrays.toString(tile.getConnectors())));
                            }
                        }

                        this.update(new AskStockIndexMessage(player.getNickname()));
                        return;
                    }else if (stockIndex < 0 || stockIndex >= stock.length || stock[stockIndex] == null) {
                        this.update(new GenericErrorMessage(player.getNickname(), false, "Invalid index or empty stock slot."));
                        this.update(new SimulationMessage(player.getNickname(), isLearningFlight));
                        break;
                    }

                    drawnTile = stock[stockIndex];
                    stock[stockIndex] = null;
                }


                else if (pickTileMessage.isFromFaceUp()) {
                    if (!game.hasFaceUpTiles()){
                        this.update(new GenericErrorMessage(player.getNickname(), false,"No face-up tiles available."));
                        this.update(new SimulationMessage(player.getNickname(), isLearningFlight));
                        break;
                    }
                    int index = pickTileMessage.getFaceUpIndex();
                    if(index == -1){
                        //Printing the current pile
                        for (int i = 0; i < game.getFaceUpTiles().size(); i++) {
                            Tile tile = game.getFaceUpTiles().get(i);
                            this.update(new GenericConfirmationMessage(player.getNickname(), false,i + ". " + tile + " [sx, up, dx, down] = " + Arrays.toString(tile.getConnectors())));
                        }

                        this.update(new AskFaceUpIndexMessage(player.getNickname()));
                        return;
                    }else if (index < 0 || index >= game.getFaceUpTiles().size()) {
                        this.update(new GenericErrorMessage(player.getNickname(), false,"Invalid index for face-up tiles."));
                        this.update(new SimulationMessage(player.getNickname(), isLearningFlight));
                        break;
                    }

                    drawnTile = game.getFaceUpTiles().remove(index);

                    this.broadcast(new UpdateTileMessage(pickTileMessage.getSender(), drawnTile.getImageId()));

                    System.out.println("Tile picked from face-up pile.");

                    for (String nickName : connectedClients.keySet()){
                        if (!nickName.equals(player.getNickname())) {
                            this.update(new UpdateTileMessage(nickName, drawnTile.getImageId()));
                        }
                    }
                }


                else {
                    if (!game.hasFaceDownTiles()) {
                        this.update(new GenericErrorMessage(player.getNickname(), false,"No face-down tiles available."));
                        this.update(new SimulationMessage(player.getNickname(), isLearningFlight));
                        break;
                    }
                    drawnTile = game.drawTileFromFaceDown();
                    System.out.println("Tile randomly drawn from the face-down pile.");
                    for (String nickName : connectedClients.keySet()){
                        if (!nickName.equals(player.getNickname())) {
                            this.update(new UpdateTileMessage(nickName, drawnTile.getImageId()));
                        }
                    }
                }

                // Assign the tile to the player
                player.setTileInHand(drawnTile);

                // Send message to the client to choose whether to place, discard, or reserve it
                this.update(new AskTileDecisionMessage(player.getNickname(), drawnTile.toString(), drawnTile.getConnectors()));

                break;

            case ROTATE_TILE:

                Player rotatingPlayer = game.getPlayerByNickname(receivedMessage.getSender());
                Tile tileToRotate = rotatingPlayer.getTileInHand();

                if (tileToRotate == null) {
                    this.update(new GenericErrorMessage(rotatingPlayer.getNickname(), false,"No tile in hand to rotate."));
                    this.update(new SimulationMessage(rotatingPlayer.getNickname(), isLearningFlight));
                    break;
                }


                tileToRotate.rotate();
                System.out.println("Tile rotated to the right for player: " + rotatingPlayer.getNickname());

                this.update(new GenericConfirmationMessage(rotatingPlayer.getNickname(), false,"New connectors [sx, up, dx, down] = " + Arrays.toString(tileToRotate.getConnectors())));

                this.update(new AskTileDecisionMessage(rotatingPlayer.getNickname(), tileToRotate.toString(), tileToRotate.getConnectors()));
                break;


            case TILE_DECISION:

                TileDecisionResponseMessage decisionMessage = (TileDecisionResponseMessage) receivedMessage;
                Player currentPlayer = game.getPlayerByNickname(decisionMessage.getSender());
                Tile tile = currentPlayer.getTileInHand();

                if (tile == null) {
                    this.update(new GenericErrorMessage(currentPlayer.getNickname(), false,"No tile in hand to decide on."));
                    this.update(new SimulationMessage(currentPlayer.getNickname(), isLearningFlight));
                    break;
                }

                switch (decisionMessage.getDecision()) {
                    case DISCARD:
                        game.addToFaceUp(tile);
                        currentPlayer.setTileInHand(null);
                        //System.out.println("Tile discarded and added to face-up pile.");
                        for (String nickName : connectedClients.keySet()){
                            if (!nickName.equals(currentPlayer.getNickname())) {
                                this.update(new UpdateTileMessage(nickName, tile.getImageId()));
                            }
                        }
                        System.out.println("Tile discarded and added to face-up pile.");

                        this.update(new SimulationMessage(currentPlayer.getNickname(), isLearningFlight));
                        break;

                    case RESERVE:
                        boolean success = currentPlayer.getMyBoard().addToStock(tile);
                        if (!success) {
                            this.update(new GenericErrorMessage(currentPlayer.getNickname(),false, "Stock is full, tile discarded instead."));
                            game.addToFaceUp(tile);
                        } else {
                            System.out.println("Tile reserved successfully.");
                        }
                        currentPlayer.setTileInHand(null);
                        this.update(new SimulationMessage(currentPlayer.getNickname(), isLearningFlight));
                        break;

                    case PLACE:
                        currentPlayer.getMyBoard().printPlayerBoard2(  currentPlayer.getNickname());
                        this.update(new GenericConfirmationMessage(currentPlayer.getNickname(), false, "Connectors:"));
                        for (int i = 0; i < currentPlayer.getMyBoard().getNumRows(); i++) {
                            for (int j = 0; j < currentPlayer.getMyBoard().getNumColumns(); j++) {
                                if (currentPlayer.getMyBoard().getMatrixTile(i, j) != null) {
                                    Tile currentTile = currentPlayer.getMyBoard().getMatrixTile(i, j);
                                    this.update(new GenericConfirmationMessage(currentPlayer.getNickname(), false,i + ". " + currentTile + " [left, up, right, down] = " + Arrays.toString(currentTile.getConnectors())));
                                }
                            }
                        }
                        this.update(new AskTilePlacementMessage(currentPlayer.getNickname(), tile.toString(), tile.getConnectors()));
                        //this.update(new SimulationMessage(currentPlayer.getNickname(), isLearningFlight));
                        break;
                }
                break;

            case PLACE_TILE:

                TilePlacementResponseMessage placementMessage = (TilePlacementResponseMessage) receivedMessage;
                Player placingPlayer = game.getPlayerByNickname(receivedMessage.getSender());
                Tile tileToPlace = placingPlayer.getTileInHand();

                if (tileToPlace == null) {
                    this.update(new GenericErrorMessage(placingPlayer.getNickname(), false,"No tile in hand to place."));
                    this.update(new SimulationMessage(placingPlayer.getNickname(), isLearningFlight));
                    break;
                }

                int row = placementMessage.getRow();
                int col = placementMessage.getCol();
                String pos = row + "," + col;

                Set<String> forbiddenPositions = new HashSet<>(List.of(
                        "5,4", "5,5", "5,7", "5,9", "5,10", "6,4", "6,10", "9,7"
                ));

                if (row < 5 || row > 9 || col < 4 || col > 10 || forbiddenPositions.contains(pos)) {
                    this.update(new GenericErrorMessage(placingPlayer.getNickname(), false,"Invalid position: " + pos));
                    this.update(new SimulationMessage(placingPlayer.getNickname(), isLearningFlight));
                    break;
                }

                // Check if the cell is already occupied
                if (placingPlayer.getMyBoard().getMatrixBoard()[row][col] != null) {
                    this.update(new GenericErrorMessage(placingPlayer.getNickname(), false, "A tile already exists at that position. "));
                    this.update(new SimulationMessage(placingPlayer.getNickname(), isLearningFlight));
                    break;
                }

                Tile[][] board = placingPlayer.getMyBoard().getMatrixBoard();
                if (!touchesATile(board, row, col)) {
                    this.update(new GenericErrorMessage(placingPlayer.getNickname(), false, "Tile must be adjacent to an existing tile."));
                    Tile tile1 = placingPlayer.getTileInHand();
                    game.addToFaceUp(tile1);
                    placingPlayer.setTileInHand(null); // remove tile from hand
                    this.update(new SimulationMessage(placingPlayer.getNickname(), isLearningFlight));
                    break;
                }

                placingPlayer.getMyBoard().addTile(tileToPlace, row, col);

                tileToPlace.setRow(row);
                tileToPlace.setCol(col);
                tileToPlace.setPlayerBoard(placingPlayer.getMyBoard());

                placingPlayer.setTileInHand(null);

                this.update(new SimulationMessage(placingPlayer.getNickname(), isLearningFlight));

                break;

            case OPTIONAL_FLIP_HOURGLASS:
                System.out.println("[SERVER] OPTIONAL_FLIP_HOURGLASS received from " + receivedMessage.getSender());
                Player playerFlipping = game.getPlayerByNickname(receivedMessage.getSender());
                Rocket rocket = playerFlipping.getMyRocket();

                System.out.println("the optional hourglass flip was used");
                game.getBoard().optionalFlipByPlayer(rocket);

                for (String nick : connectedClients.keySet()) {
                    this.update(new FlipHourglassMessage(nick));
                }

                this.update(new SimulationMessage(receivedMessage.getSender(), isLearningFlight));

                break;


            case FINISHED_BUILDING:

                FinishedBuildingMessage msg = (FinishedBuildingMessage) receivedMessage;
                Player playerDone = game.getPlayerByNickname(msg.getSender());

                this.update(new GenericConfirmationMessage(msg.getSender(), false,"This is your PlayerBoard"));
                playerDone.getMyBoard().printPlayerBoard2( playerDone.getNickname());

                for (Rocket other : game.getRockets()) {
                    if (!other.getRocketPlayer().getNickname().equals(playerDone.getNickname())) {
                        this.update(new GenericConfirmationMessage(msg.getSender(), false, "This is "+other.getRocketPlayer().getNickname()+" PlayerBoard"));
                        other.getRocketPlayer().getMyBoard().printPlayerBoard2( playerDone.getNickname());
                    }
                }

                if(isLearningFlight){
                    playerDone.setHasCompletedAssembly(true);
                    preparePlayerForGame(playerDone);
                }else{
                    onPlayerFinished(msg.getSender());

                    int finished = finishedPlayers.incrementAndGet();
                    if (finished == game.getRockets().size()) {
                        System.out.println("🚀 All players finished! Skipping remaining hourglass time.");
                        game.getBoard().stopHourglass();
                        startFlightPhase();
                    }
                }
                break;

            case DRAW_CARD:

                Player p2 = game.getPlayerByNickname(receivedMessage.getSender());

                if (game.getGameState() != GameState.FLIGHT) {
                    this.update(new GenericErrorMessage(p2.getNickname(), false,"Cannot start adventure phase, game is not in FLIGHT state."));
                    this.update(new SimulationMessage(receivedMessage.getSender(), isLearningFlight));
                    break;
                }

                if(game.getDeck().getGameDeck().size() < 12 && !isLearningFlight || game.getDeck().getGameDeck().size() < 8 && isLearningFlight){
                    checkPlayersToEliminate();
                    askAllPlayersIfTheyWantToRetire(0).thenRun(() -> {
                        drawAndPlayCard(p2);
                    });
                }else {
                    Card drawnCard = game.getDeck().drawCard();

                    if ((game.getDeck().getGameDeck().isEmpty()) || (drawnCard == null)) {
                    this.broadcast(new GenericConfirmationMessage(p2.getNickname(), false,"No more cards to draw."));
                    endGame();
                    break;
                    }
                    if (game.getRockets().isEmpty()) {
                    this.broadcast(new GenericConfirmationMessage(p2.getNickname(), true,"All players were eliminated."));
                    endGame();
                    break;
                    }

                    this.broadcast(new AskShowCardMessage(p2.getNickname(), drawnCard.toString(), drawnCard.getImagePath(), drawnCard.getCardId()));


                    drawnCard.accept(this, game.getBoard(), this);

                    Map<String, TileInfo[][]> playerMatrixes = new HashMap<>();
                    Map<String, Integer> batteriesMap = new HashMap<>();
                    Map<String, Integer> cargoMap = new HashMap<>();
                    Map<String, Integer> passengersMap = new HashMap<>();
                    Map<String, Integer> aliensMap = new HashMap<>();
                    Map<String, Double> pointsMap = new HashMap<>();

                    List<String> players = game.getRockets().stream()
                        .map(Rocket::getRocketPlayer)
                        .map(Player::getNickname)
                        .collect(Collectors.toList());

                    for(String nickname1: connectedClients.keySet()) {
                        Player p = game.getPlayerByNickname(nickname1);
                        //from a matrix of tiles to a matrix of strings
                        Tile[][] matrix = p.getMyBoard().getMatrixBoard();
                        int numRows = 10;
                        int numCols = 11;

                        TileInfo[][] idMatrix = new TileInfo[numRows][numCols];
                        for (int i = 0; i < numRows; i++) {
                            for (int j = 0; j < numCols; j++) {
                                if (matrix[i][j] != null) {
                                    String id = matrix[i][j].getImageId();
                                    int rotations = matrix[i][j].getRotations();
                                    idMatrix[i][j] = new TileInfo(id, rotations);
                                }
                            }
                        }
                        playerMatrixes.put(nickname1, idMatrix);
                        batteriesMap.put(nickname1, p.getMyBoard().getNumberBatteries());
                        cargoMap.put(nickname1, p.getMyBoard().countTotalCargo());
                        passengersMap.put(nickname1, p.getMyBoard().checkPassengersPower());
                        aliensMap.put(nickname1, p.getMyBoard().getAlienNumber());
                        pointsMap.put(nickname1, p.getScore());
                    }
                    for(String nickname1: connectedClients.keySet()){
                        Player p1 = game.getPlayerByNickname(nickname1);
                        if(!eliminatedPlayers.contains(nickname1)){
                            p1.getMyBoard().printPlayerBoard2(nickname1);
                        }
                        System.out.println("Mando UpdateShipMessage");
                        update(new UpdateShipMessage(nickname1, players, playerMatrixes, batteriesMap, cargoMap, passengersMap, aliensMap, pointsMap));
                    }
                }

                break;

            case BOOLEAN_RESPONSE:
                BooleanResponseMessage booleanResponse = (BooleanResponseMessage) receivedMessage;
                String sender1 = booleanResponse.getSender();

                if (pendingYesNoResponses.containsKey(sender1)) {
                    Consumer<Boolean> callback = pendingYesNoResponses.remove(sender1);
                    callback.accept(booleanResponse.getAnswer());
                } else {
                    this.update(new GenericErrorMessage(sender1, false,"No pending yes/no response expected from " + sender1));
                }
                break;


            case WHICH_PLANET_RESPONSE:
                WhichPlanetResponseMessage planetChoiceMsg = (WhichPlanetResponseMessage) receivedMessage;
                String sender = planetChoiceMsg.getSender();
                int planetId = planetChoiceMsg.getChosenPlanet();

                if (planetChoices.containsKey(sender)) {
                    planetChoices.remove(sender).accept(planetId);
                } else {
                    this.update(new GenericErrorMessage(sender, false,"No pending planet choice for: " + sender));
                }
                break;

            case TILE_PLACEMENT:
                TileToDeleteFromResponse response = (TileToDeleteFromResponse) receivedMessage;
                String p = response.getSender();
                Player p1 = game.getPlayerByNickname(p);

                //Shows the board so the player can decide
                this.update(new GenericConfirmationMessage(response.getSender(),false, "This is your PlayerBoard"));
                p1.getMyBoard().printPlayerBoard2( p1.getNickname());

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

                this.update(new GenericErrorMessage(p, false,"No pending tile placement action found for: " + p));
                break;

            case PASSENGER_TYPE_RESPONSE:
                PassengerTypeStringMessage response1 = (PassengerTypeStringMessage) receivedMessage;
                String sender2 = response1.getSender();
                Player sender2Player = game.getPlayerByNickname(sender2);
                String choice = response1.getChoice();
                int rw = response1.getRow();
                int cl = response1.getCol();

                Tile hu = sender2Player.getMyBoard().getMatrixTile(rw, cl);
                boolean added = ((HousingUnit)hu).setPassengers(choice, this);

                if (!added) {
                    // If the tile could not be added, sends the message to the client again
                    this.update(new AskPassengerTypeMessage(sender2, rw, cl));
                }

                break;

                //GUI
            case TILE_DRAWN:

                TileDrawnMessage mesg = (TileDrawnMessage) receivedMessage;
                String drawn = mesg.getDrawnTile();
                String tileDrawn = drawn.substring(drawn.lastIndexOf('/') + 1);

                System.out.println("[CONTROLLER] player " + mesg.getSender() + " drew the tile " + tileDrawn);

                game.getFaceDownTiles().removeIf(t -> t.getImageId().equals(tileDrawn));
                game.getFaceUpTiles().removeIf(t -> t.getImageId().equals(tileDrawn));

                // sends a GUI message
                for (String nickName : connectedClients.keySet()){
                    if (!nickName.equals(mesg.getSender())) {
                        this.update(new UpdateTileMessage(nickName, drawn));
                    }
                }

                break;

            case TILE_UP:
                TileUpMessage messg = (TileUpMessage) receivedMessage;
                String up = messg.getUpTile();
                String tileUp = up.substring(up.lastIndexOf('/') + 1);

                System.out.println("[CONTROLLER] player " + messg.getSender() + " added to faceUp the tile " + tileUp);

                Tile placedTile = null;
                for (Tile t : game.getAllTiles()) {
                    String tileImageName = t.getImageId().substring(t.getImageId().lastIndexOf('/') + 1);
                    if (tileImageName.equals(tileUp)) {
                        placedTile = t;
                        break;
                    }
                }

                game.getFaceUpTiles().add(placedTile);


                // sends a GUI message
                for (String nickName : connectedClients.keySet()){
                    if (!nickName.equals(messg.getSender())) {
                        this.update(new UpdateTileMessage(nickName, up));
                    }
                }
                break;




            case PLACED_TILE_GUI:
                PlacedTileGuiMessage tpm = (PlacedTileGuiMessage) receivedMessage;
                String imageName = tpm.getPlacedTileId().substring(tpm.getPlacedTileId().lastIndexOf('/') + 1);  // keeps only the file name
                int rotations= tpm.getNumberOfRotation();

                int row1 = tpm.getRow();
                int col1 = tpm.getCol();
                Player placePlayer = game.getPlayerByNickname(tpm.getSender());

                System.out.println("[CONTROLLER] player " + tpm.getSender() + " placed the tile " + imageName + " in (" + row1 + ","+ col1+ ")");

                Tile placedTile1 = null;
                for (Tile t : game.getAllTiles()) {
                    String tileImageName = t.getImageId().substring(t.getImageId().lastIndexOf('/') + 1);
                    if (tileImageName.equals(imageName)) {
                        placedTile1 = t;
                        break;
                    }
                }


                for(int i=0; i<rotations; i++){
                    placedTile1.rotate();
                }

                placedTile1.setRow(row1);
                placedTile1.setCol(col1);
                placedTile1.setPlayerBoard(placePlayer.getMyBoard());
                placePlayer.getMyBoard().addTile(placedTile1, row1, col1);


                for (String nickName : connectedClients.keySet()){
                    if (!nickName.equals(tpm.getSender())) {
                        this.update(new PlayerBoardTileGuiMessage(nickName, tpm.getPlacedTileId(), row1, col1));
                    }
                }
                break;


            case END_GAME:
                System.out.println("=== END OF THE GAME ===");
                calcPoints();

                System.out.println("=== FINAL SCORES ===");
                for (Rocket r : game.getRockets()) {
                    Player pl = r.getRocketPlayer();
                    System.out.println(pl.getNickname() + ": " + pl.getScore() + " points");
                }
                break;



            case RE_ENTER_GAME:

                ReEnterGameMessage reEnterMessage = (ReEnterGameMessage) receivedMessage;
                String nick = reEnterMessage.getNickname();

                if (game.getGameState() == GameState.LOGIN || game.getGameState() == GameState.PRE_GAME) {
                    boolean playerInGame = false;
                    Player existingPlayer = null;

                    // Check if the player is already in the game
                    for (Rocket r2 : game.getRockets()) {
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
                                false,"Player " + nick + " is already in the game."));
                    }
                } else {
                    this.update(new GenericErrorMessage(nick.concat(":REENTER_FAILED"),
                            false,"Re-entry not allowed at this stage of the game: " + game.getGameState()));
                }
                break;
        }
    }

    /**
     * Method used to show the next adventure card from the deck, with al the due controls if the deck is empty or if the
     * players were eliminted before the deck is finished
     * @param p2 player who drew the card
     *
     */

    private void drawAndPlayCard(Player p2) {
        Card drawnCard = game.getDeck().drawCard();

        if ((game.getDeck().getGameDeck().isEmpty()) || (drawnCard == null)) {
            this.broadcast(new GenericConfirmationMessage(p2.getNickname(),false,"No more cards to draw."));
            endGame();
            return;
        }
        if (game.getRockets().isEmpty()) {
            this.broadcast(new GenericConfirmationMessage(p2.getNickname(),true,"All players were eliminated."));
            endGame();
            return;
        }

        // Showing the card to everyone (with graphics)
        this.broadcast(new AskShowCardMessage(p2.getNickname(), drawnCard.toString(), drawnCard.getImagePath(), drawnCard.getCardId()));

        // Playing the card
        drawnCard.accept(this, game.getBoard(), this);

        Map<String, TileInfo[][]> playerMatrixes = new HashMap<>();
        Map<String, Integer> batteriesMap = new HashMap<>();
        Map<String, Integer> cargoMap = new HashMap<>();
        Map<String, Integer> passengersMap = new HashMap<>();
        Map<String, Integer> aliensMap = new HashMap<>();
        Map<String, Double> pointsMap = new HashMap<>();

        List<String> players = game.getRockets().stream()
                .map(Rocket::getRocketPlayer)
                .map(Player::getNickname)
                .collect(Collectors.toList());

        for(String nickname1: connectedClients.keySet()) {
            Player p = game.getPlayerByNickname(nickname1);

            Tile[][] matrix = p.getMyBoard().getMatrixBoard();
            int numRows = 10;
            int numCols = 11;

            TileInfo[][] idMatrix = new TileInfo[numRows][numCols];
            for (int i = 0; i < numRows; i++) {
                for (int j = 0; j < numCols; j++) {
                    if (matrix[i][j] != null) {
                        String id = matrix[i][j].getImageId();
                        int rotations = matrix[i][j].getRotations(); // or getRotation(), depending on its definition
                        idMatrix[i][j] = new TileInfo(id, rotations);
                    }
                }
            }
            playerMatrixes.put(nickname1, idMatrix);
            batteriesMap.put(nickname1, p.getMyBoard().getNumberBatteries());
            cargoMap.put(nickname1, p.getMyBoard().countTotalCargo());
            passengersMap.put(nickname1, p.getMyBoard().checkPassengersPower());
            aliensMap.put(nickname1, p.getMyBoard().getAlienNumber());
            pointsMap.put(nickname1, p.getScore());
        }
        for(String nickname1: connectedClients.keySet()){
            Player p1 = game.getPlayerByNickname(nickname1);
            if(!eliminatedPlayers.contains(nickname1)){
                p1.getMyBoard().printPlayerBoard2(nickname1);
            }
            System.out.println("Mando UpdateShipMessage2");
            update(new UpdateShipMessage(nickname1, players, playerMatrixes, batteriesMap, cargoMap, passengersMap, aliensMap, pointsMap));
        }
    }

    /**
     *
     * @param player each player that finished the playerboard.
     * Sets players for the game
     *
     */

    //method to call for each player who finishes the playerBoard
    // or for everyone who has not finished it when the timer ends (the order is decided later)
    public void preparePlayerForGame(Player player) {
        int[] possiblePositions;
        if(isLearningFlight){
            possiblePositions = new int[]{17, 15, 14, 13};
        }else{
            possiblePositions = new int[]{23, 20, 18, 17};
        }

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

        // Inserts the colour in the path
        game.getBoard().setPathArray(chosenPosition, player.getColor());

        // Setup of the player's board
        PlayerBoard board = player.getMyBoard();
        board.checkBoardConnections();
        board.setNumberBatteries();
        board.setPassengerPower(); // also asks for aliens etc.

        if(isLearningFlight){
            int numPlayers;
            switch(chosenPosition) {
                case 17: numPlayers = 1; break;
                case 15: numPlayers = 2; break;
                case 14: numPlayers = 3; break;
                case 13: numPlayers = 4; break;
                default: numPlayers = 0; break;
            }
            if(game.getMaxPlayers()==numPlayers && numPlayers!=0){
                startLearningFlightPhase();
            }

        }
    }


    public void startNextAdventureCard() {
        game.getBoard().orderPlayer(); // sorts the rocketArray again
        Player firstPlayer = game.getRockets().get(0).getRocketPlayer();
        this.update(new AskDrawCardMessage(firstPlayer.getNickname())); // request message
    }


    public CompletableFuture<Boolean> askPlayerAsync(String nickname, Message message) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();

        pendingYesNoResponses.put(nickname, answer -> {
            future.complete(answer);
        });

        this.update(message);
        return future;
    }
    /**
     * Asynchronously asks the player to choose a planet and returns the selected planet index.
     * @param nickname the nickname of the player to ask.
     * @param message the message prompting the player to choose a planet.
     * @return a CompletableFuture<Integer> that completes with the ID/index of the chosen planet.
     */

    public CompletableFuture<Integer> askPlanetChoiceAsync(String nickname, Message message) {
        CompletableFuture<Integer> future = new CompletableFuture<>();

        planetChoices.put(nickname, choice -> {
            future.complete(choice);
        });

        this.update(message);
        return future;
    }

    /**
     * Asynchronously asks the player whether to keep a cargo and returns their yes/no response.
     *
     * @param player the nickname of the player to ask.
     * @param message the message prompting the player for cargo confirmation.
     * @return a CompletableFuture<Boolean> that completes with {@code true} if the player wants to keep the cargo, {@code false} otherwise.
     */

    public CompletableFuture<Boolean> askKeepCargoAsync(String player, AskKeepCargoMessage message) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();
        pendingYesNoResponses.put(player, future::complete);
        this.update(message);
        return future;
    }

    /**
     * Asynchronously asks the player to choose a tile to remove or replace as part of a specific action.
     *
     * @param player the nickname of the player to ask.
     * @param actionType the type of action that requires tile placement (e.g., "BATTERY", "CARGO", "PASSENGER").
     * @param message the message prompting the player for the tile placement decision.
     * @return a  CompletableFuture<TileToDeleteFromResponse> that completes with the tile placement decision.
     */

    public CompletableFuture<TileToDeleteFromResponse> askTilePlacementAsync(String player, String actionType, Message message) {
        CompletableFuture<TileToDeleteFromResponse> future = new CompletableFuture<>();
        pendingTileDeleteResponses.put(makeKey(player, actionType), future::complete);
        this.update(message);
        return future;
    }
    private String makeKey(String player, String actionType) {
        return player + "_" + actionType;
    }

    /**
     * Asynchronously asks the player whether to use a shield to block damage from a specific direction.
     *
     * @param player the nickname of the player to ask.
     * @param direction the direction of the incoming damage (e.g., 0=left, 1=up, 2=right, 3=down).
     * @return a CompletableFuture<Boolean> that completes with {true} if the shield should be used, {false} otherwise.
     */


    public CompletableFuture<Boolean> askUseShieldAsync(String player, int direction) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();
        pendingYesNoResponses.put(player, future::complete);
        this.update(new AskUseBatteryShieldMessage(player, direction));
        return future;
    }


    /**
     * getter method for lobby of the game
     * @return List of nicknames (players who are waiting in the lobby)
     */
    public List<String> getLobby() {
        return lobby;
    }

    /**
     * Method that checks who are the players to eliminate, based on the various parameters of the game (eg. if the central housing unit has 2 astronauts)
     */

    public void checkPlayersToEliminate() {
        List<Rocket> rockets = game.getRockets();
        List<Player> toEliminate = new ArrayList<>();

        if (rockets.isEmpty()){
            endGame();
            return;
        }

        int leaderPos = rockets.get(0).getNumRounds();

        for (int i = 0; i < rockets.size(); i++) {
            Rocket rocket = rockets.get(i);
            Player player = rocket.getRocketPlayer();
            PlayerBoard board = player.getMyBoard();

            boolean hasAstronauts = false;
            Tile[][] matrix = board.getMatrixBoard();
            Tile cHU = matrix[7][7];
            if (cHU instanceof CentralHousingUnit && ((CentralHousingUnit)cHU).countPassengers() > 0) {
                hasAstronauts = true;
            }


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
    /**
     * Asynchronously asks each player, in order, if they want to retire from the game.
     * Skips players who are currently offline. If a player chooses to retire, they are eliminated from the game.
     *
     * @param index the index of the current player in the list of rockets.
     * @return a CompletableFuture<Void> that completes when all players have been asked.
     */


    public CompletableFuture<Void> askAllPlayersIfTheyWantToRetire(int index) {
        List<Rocket> rockets = game.getRockets();
        if (index >= rockets.size()) return CompletableFuture.completedFuture(null);

        Player player = rockets.get(index).getRocketPlayer();
        if(!this.eliminatedPlayers.contains(player)){
            if(offlinePlayers.contains(player)){
                askAllPlayersIfTheyWantToRetire(index + 1);
            }

            return this.askPlayerAsync(player.getNickname(), new AskRetireMessage(player.getNickname()))
                    .thenCompose(answer -> {
                        if (answer) {
                            eliminatedPlayer(player);
                        }
                        return askAllPlayersIfTheyWantToRetire(index + 1);
                    });

        }else{
            return CompletableFuture.completedFuture(null);
        }
    }

    /**
     * Method that make the game continue when there are players who have been eliminated, making the game continue
     * if possible
     * @param player who has been eliminated from the game
     */

    public void eliminatedPlayer(Player player) {
        System.out.println(player.getNickname() + " is eliminated from the game.");
        broadcast (new GenericConfirmationMessage(player.getNickname(), true,player.getNickname() + " is eliminated from the game."));

        //points: he can only sell his cargo at half the price
        Tile[][] matrixBoard = player.getMyBoard().getMatrixBoard();
        for (int row = 0; row < matrixBoard.length; row++) {
            for (int col = 0; col < matrixBoard[0].length; col++) {
                Tile tile = matrixBoard[row][col];
                if (tile instanceof Storage) {
                    Storage storage = (Storage) tile;
                    int value = (storage.checkTotalValue())/2; // an integer, not a decimal
                    player.addScore(value);
                }
            }
        }

        eliminatedPlayers.add(player);

        game.getBoard().deletePlayer(player);
        System.out.println("The score is: " + player.getScore());
        update(new GenericConfirmationMessage(player.getNickname(), false, "(eliminated) Your score is: " + player.getScore()));

        if(game.getRockets().isEmpty()){
            this.broadcast(new GenericConfirmationMessage("all", true,"All players were eliminated."));
            endGame();
        }
    }

    /**
     * Method that ensures the correct end of the game
     * calculating the various scores of the players and printing the winner and the point of each
     * Alive player
     * */

    public void endGame() {
        game.getBoard().orderPlayer();
        game.setGameState(GameState.END);

        System.out.println("=== END OF THE GAME ===");
        this.calcPoints();

        System.out.println("=== FINAL SCORES ===");
        broadcast(new GenericConfirmationMessage("all", false, "=== FINAL SCORES ==="));

        Player winner = null;
        double highestScore = -1;

        List<Player> allPlayers = new ArrayList<>();
        for (Rocket rocket : game.getRockets()) {
            allPlayers.add(rocket.getRocketPlayer());
        }
        allPlayers.addAll(eliminatedPlayers);

        allPlayers.sort((p1, p2) -> Double.compare(p2.getScore(), p1.getScore()));

        for (Player pl : allPlayers) {
            if(eliminatedPlayers.contains(pl)){
                broadcast(new GenericConfirmationMessage(pl.getNickname(), false,pl.getNickname() + " (eliminated) score is: " + pl.getScore()));
            }else{
                broadcast(new GenericConfirmationMessage(pl.getNickname(), false,pl.getNickname() + " score is: " + pl.getScore()));
            }

            if (pl.getScore() > highestScore) {
                highestScore = pl.getScore();
                winner = pl;
            }
        }

        if (winner != null) {
            System.out.println("=== WINNER ===");
            System.out.println("Congratulations " + winner.getNickname() + "! You have won with " + highestScore + " points!");

            Map<String, Double> finalScores = new HashMap<>();
            for (Player player : allPlayers) {
                finalScores.put(player.getNickname(), player.getScore());
            }

            //sends the message to every client
            for(String nickname : connectedClients.keySet()){
                update(new WinnerMessage(nickname, winner.getNickname(), highestScore, finalScores));

            }
        }
    }

    /**
     * Method used to calculate the points of each player based on the rules of the game
     */
    public void calcPoints() {
        int index = 0;
        int[] arrivalPoints = new int[4];

        if (isLearningFlight) {
            arrivalPoints = new int[] {4, 3, 2, 1};
        } else {
            arrivalPoints = new int[] {8, 6, 4, 2};
        }

        Player bestShipPlayer = null;
        int minOpenConnectors = Integer.MAX_VALUE;

        for (Rocket rocket : game.getRockets()) {
            Player player = rocket.getRocketPlayer();

            if (index < arrivalPoints.length) {
                player.addScore(arrivalPoints[index]);
            }

            int openConnectors = player.getMyBoard().countOpenConnectors();
            if (openConnectors < minOpenConnectors) {
                minOpenConnectors = openConnectors;
                bestShipPlayer = player;
            }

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


        if (bestShipPlayer != null) {
            if(isLearningFlight){
                bestShipPlayer.addScore(2);
                this.update(new GenericConfirmationMessage(bestShipPlayer.getNickname(), true,bestShipPlayer.getNickname()+" has the best ship and gains 2 points"));
            }else{
                bestShipPlayer.addScore(4);
                this.update(new GenericConfirmationMessage(bestShipPlayer.getNickname(),true, bestShipPlayer.getNickname()+" has the best ship and gains 4 points"));
            }
        }
    }


    /**
     * Called by the controller each time it wants to send a message to the client
     * Uses the map of connected clients to find the recipient and calls notify on that client
     * @param message
     */


    /**
     * Method called by the server every few seconds to check
     * the state of each connected client
     */
//
//    public void checkAlivePlayers() {
//        List<Rocket> toMoveOffline = new ArrayList<>();
//        List<Rocket> toMoveOnline = new ArrayList<>();
//
//        for (Rocket rocket : game.getRockets()) {
//            Player player = rocket.getRocketPlayer();
//
//
//            ClientConnection connection = connectedClients.get(player.getNickname());
//
//            if (connection == null) {
//                continue;
//            }
//
//            boolean reachable = connection.ping();
//
//            if (reachable && offlinePlayers.contains(player)){
//                toMoveOnline.add(rocket);
//            } else if (!reachable && onlinePlayers.contains(player)) {
//                toMoveOffline.add(rocket);
//            }
//        }
//
//        for (Rocket rocket : toMoveOffline) {
//            Player player = rocket.getRocketPlayer();
//            setOffline(player);
//            System.out.println("[DISCONNECTION] " + player.getNickname() + " is now OFFLINE.");
//        }
//
//        for (Rocket rocket: toMoveOnline) {
//            Player player = rocket.getRocketPlayer();
//            setOnline(player);
//            System.out.println("[RECONNECTED] " + player.getNickname() + " is now ONLINE.");
//        }
//    }


    /**
     * Method that communicates to the player through the use of the server
     * @param message that arrives at the right player
     */
    public void update(Message message) {

        String cleanNickname = message.getSender();

        if (cleanNickname.contains(":")) {
            cleanNickname = cleanNickname.split(":")[0];
        }

        ClientConnection client = this.connectedClients.get(cleanNickname);


        if (client != null) {
            client.notifyClient(message);


        } else {
            System.out.println("NO such client registered with the name: " + cleanNickname);

        }

    }


    /**
     *
     * @param message
     * Sends a message to all client in the game
     */
    public void broadcast(Message message) {
        for (String nickname : this.connectedClients.keySet()) {
            ClientConnection client = this.connectedClients.get(nickname);
            client.notifyClient(message);
        }
    }

    public Map<String, ClientConnection> getConnectedClients()
    {
        return this.connectedClients;
    }




    /**
     * Method that saves the player and assigns him a connection
     * @param nickname
     */
    public void registerClient(String nickname, ClientConnection clientConnection) {
        if (nickname.contains(":")) {
            nickname = nickname.split(":")[0];
        }

        System.out.println("Registering client with key: " + nickname);
        this.connectedClients.put(nickname, clientConnection);
        this.lobby.add(nickname);

    }


    /**
     * Visits an AbandonedShip card and exectues its effect on the gameboard via the controller
     *
     * @param abandonedShip card to play
     * @param gameboard where the effect is applied
     * @param controller managing the game flow
     */
    @Override
    public void visit(AbandonedShip abandonedShip, Gameboard gameboard, Controller controller) {
        abandonedShip.playCard(gameboard,controller );

    }

    /**
     * Visits an AbandonedStation card and executes its effect on the gameboard via the controller.
     *
     * @param abandonedStation
     * @param gameboard
     * @param controller
     */

    @Override
    public void visit(AbandonedStation abandonedStation, Gameboard gameboard,  Controller controller) {
        abandonedStation.playCard(gameboard, controller);
    }

    /**
     * Visits a CombatZone card and executes its effect on the gameboard via the controller.
     *
     * @param combatZone the CombatZone card to play.
     * @param gameboard the gameboard where the effect is applied.
     * @param controller the controller managing the game flow.
     */

    @Override
    public void visit(CombatZone combatZone, Gameboard gameboard,  Controller controller) {
        combatZone.playCard(gameboard, controller);
    }

    /**
     * Visits an Epidemic card and executes its effect on the gameboard via the controller.
     *
     * @param epidemic the Epidemic card to play.
     * @param gameboard the gameboard where the effect is applied.
     * @param controller the controller managing the game flow.
     */

    @Override
    public void visit(Epidemic epidemic, Gameboard gameboard,  Controller controller) {
        epidemic.playCard(gameboard, controller);
    }

    /**
     * Visits a MeteorSwarm card and executes its effect on the gameboard via the controller.
     *
     * @param meteorSwarm the MeteorSwarm card to play.
     * @param gameboard the gameboard where the effect is applied.
     * @param controller the controller managing the game flow.
     */

    @Override
    public void visit(MeteorSwarm meteorSwarm, Gameboard gameboard,  Controller controller) {
        meteorSwarm.playCard(gameboard, controller);
    }

    /**
     * Visits an OpenSpace card and executes its effect on the gameboard via the controller.
     *
     * @param openSpace the OpenSpace card to play.
     * @param gameboard the gameboard where the effect is applied.
     * @param controller the controller managing the game flow.
     */

    @Override
    public void visit(OpenSpace openSpace, Gameboard gameboard,  Controller controller) {
        openSpace.playCard(gameboard, controller);
    }

    /**
     * Visits a Pirates card and executes its effect on the gameboard via the controller.
     *
     * @param pirates the Pirates card to play.
     * @param gameboard the gameboard where the effect is applied.
     * @param controller the controller managing the game flow.
     */

    @Override
    public void visit(Pirates pirates, Gameboard gameboard,  Controller controller) {
        pirates.playCard(gameboard, controller);
    }

    /**
     * Visits a Planets card and executes its effect on the gameboard via the controller.
     *
     * @param planets the Planets card to play.
     * @param gameboard the gameboard where the effect is applied.
     * @param controller the controller managing the game flow.
     */

    @Override
    public void visit(Planets planets, Gameboard gameboard,  Controller controller) {
        planets.playCard(gameboard, controller);
    }

    /**
     * Visits a Slavers card and executes its effect on the gameboard via the controller.
     *
     * @param slavers the Slavers card to play.
     * @param gameboard the gameboard where the effect is applied.
     * @param controller the controller managing the game flow.
     */

    @Override
    public void visit(Slavers slavers, Gameboard gameboard,  Controller controller) {
        slavers.playCard(gameboard, controller);
    }

    /**
     * Visits a Smugglers card and executes its effect on the gameboard via the controller.
     *
     * @param smugglers the Smugglers card to play.
     * @param gameboard the gameboard where the effect is applied.
     * @param controller the controller managing the game flow.
     */

    @Override
    public void visit(Smugglers smugglers, Gameboard gameboard,  Controller controller) {
        smugglers.playCard(gameboard, controller);
    }

    /**
     * Visits a Stardust card and executes its effect on the gameboard via the controller.
     *
     * @param stardust the Stardust card to play.
     * @param gameboard the gameboard where the effect is applied.
     * @param controller the controller managing the game flow.
     */

    @Override
    public void visit(Stardust stardust, Gameboard gameboard,  Controller controller) {
        stardust.playCard(gameboard, controller);
    }

}