package Controller;

import Message.*;
import Model.*;
import Network.ClientConnection;
import Network.Rmi.RmiClientConnection;
import Network.Socket.*;
import View.GuiRunner.GUI.SceneController;
import observer.ViewObservable;
import observer.ViewObserver;

import java.io.Serializable;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import observer.ViewObservable;
//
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
    private boolean isLearningFlight = false;  // Flag per il volo di prova

    private final AtomicInteger finishedPlayers = new AtomicInteger(0);



    //Constructor
    public Controller(Game game){
        this.game = game;
        this.allGood = false;
        this.lobby = new ArrayList<>();
        this.refreshed = false;
    }

    public Controller() {}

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

    //Imposta il gioco nella fase di costruzione nave quindi azionando clessidra, e notificando i player dell'inizio della fase e delle azioni che possono fare
    public void startBuildPhase() {

        //setup iniziale così ho già in memoria gameboard e deck per dopo
        this.game.initializeGameBoard();
        this.game.initializeDeck();

        this.game.setGameState(GameState.BUILDING);


        //Avvia la prima clessidra
        int hourglassTime= 0;
        int maxFlips= 0;
        if(!this.isLearningFlight) {
            game.getBoard().startFirstHourglass();

            hourglassTime = 90; // secondi
            maxFlips = 3;       // flip totali (il primo parte subito, gli altri 2 possono essere girati)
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

        //simulazione
        for (Rocket rocket : game.getRockets()) {
            String nickname = rocket.getRocketPlayer().getNickname();
            // Avvia un thread per ogni giocatore
            this.update(new SimulazioneMessage(nickname, isLearningFlight));
        }
    }


    //metodo che imposta la fase di volo notificando i player notificandoli e aggiungendo i vari attributi(batterie, astronauti ecc.) alla playerboard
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
        for (Rocket rocket : game.getRockets()) {
            Player player = rocket.getRocketPlayer();
            if (player.hasCompletedAssembly()) {
                System.out.println(player.getNickname() + " ha completato la nave.");
            } else {
                incompletes.add(player);
            }
        }

        // Mischio i giocatori incompleti
        Collections.shuffle(incompletes);

        //preparo i giocatori che al termine della clessidra non hanno finito la nave
        for(Player p : incompletes){
            preparePlayerForGame(p);
            System.out.println(p.getNickname() + " didn't complete their ship. Player put in the Gameboard randomly at position: "+ p.getMyRocket().getBoardLocation());
            update(new GenericConfirmationMessage(p.getNickname(), true,"You didn't complete your ship. You will be put in the Gameboard randomly at position: "+ p.getMyRocket().getBoardLocation()));
        }

        System.out.println("You can play the first card!");

        //Passare tutte le cose che servono alla flight phase
        Map<String, String[][]> playerMatrixes = new HashMap<>();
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
            //cambio da matrice di tile a matrice di string
            Tile[][] matrix = p.getMyBoard().getMatrixBoard();
            int numRows = 10;
            int numCols = 11;

            String[][] idMatrix = new String[numRows][numCols];
            for (int i = 0; i < numRows; i++) {
                for (int j = 0; j < numCols; j++) {
                    if (matrix[i][j] != null) {
                        idMatrix[i][j] = matrix[i][j].getImageId();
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
    public void startLearningFlightPhase(){
        // Imposta lo stato su FLIGHT
        game.setGameState(GameState.FLIGHT);
        //Imposto tutte le carte come accessibili
        game.getDeck().initializeGameDeck();

        System.out.println("You can play the first card!");
        Map<String, String[][]> playerMatrixes = new HashMap<>();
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
            //cambio da matrice di tile a matrice di string
            Tile[][] matrix = p.getMyBoard().getMatrixBoard();
            int numRows = 10;
            int numCols = 10;

            String[][] idMatrix = new String[numRows][numCols];
            for (int i = 0; i < numRows; i++) {
                for (int j = 0; j < numCols; j++) {
                    if (matrix[i][j] != null) {
                        idMatrix[i][j] = matrix[i][j].getImageId();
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

    // Per gestire il caso in cui non viene azionata la seconda clessidra allora il giocatore che ha finito fa iniziare le ultime due una dopo l'altra
    //controllare che non ci siano già altre giocatori che hanno finito
    public void onPlayerFinished(String nickname) {
        Player player = game.getPlayerByNickname(nickname);
        player.setHasCompletedAssembly(true);
        preparePlayerForGame(player);

        //If it's the first player
        if(player.getMyRocket().getBoardLocation()== 23){
            int flips = game.getBoard().getHourglassFlip();
            if (flips == 1) {
                broadcast(new GenericConfirmationMessage(nickname, false,nickname + " è il primo a finire! Fa partire subito due clessidre."));
                game.getBoard().lastPlayerFlip(player.getMyRocket()); // 2° flip
                game.getBoard().lastPlayerFlip(player.getMyRocket()); // 3° flip

            } else if (flips == 2) {
                broadcast(new GenericConfirmationMessage(nickname, false,nickname + " ha finito e fa partire l'ultima clessidra."));
                game.getBoard().lastPlayerFlip(player.getMyRocket()); // 3° flip
            }
        }
    }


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

                if (game.getGameState() != GameState.LOGIN) {
                    this.update(new GenericErrorMessage(fullSender, false, "Cannot join. Current game state: " + game.getGameState()));
                    break;
                }

                String nickname = joinMessage.getSender();
                // Controlli su nickname "pulito"
                boolean isTaken = game.isNicknameTaken(nickname);
                boolean isValid = game.isValidNickname(nickname);

                if (isTaken || !isValid) {
                    String reason = isTaken ? "already taken" : "invalid";
                    this.update(new GenericErrorMessage(joinMessage.getSender() + ":NICKNAME_ERROR",
                            false,String.format("The nickname '%s' is %s.", nickname, reason)));
                    this.update(new AskNicknameMessage(joinMessage.getSender()));
                    break;
                }

                if (game.getLobbySize() >= game.getMaxPlayers()) {
                    this.update(new GenericErrorMessage(joinMessage.getSender() + ":LOBBY_FULL", false,
                            "Lobby is already full. Cannot join."));
                    break;
                }

                // registriamo il client (dopo tutti i controlli)
                System.out.println("JOIN_GAME ricevuto da " + nickname + " → conn: " + clientConnection);

                try {
                    game.addToLobby(nickname);
                    System.out.println("Player " + nickname + " added to the lobby.");

                    ArrayList<String> players = new ArrayList<>(game.getLobby());
                    this.broadcast(new ShowLobbyMessage(players));
                    this.update(new GenericConfirmationMessage(nickname, false,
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
                    this.update(new GenericErrorMessage(player1.getNickname(), false, "You can't pick a card to look at right now."));
                    break;
                }

                int subdeckIndex= pickCardMessage.getSubdeckIndex();
                Card card = game.getDeck().pickCardFrom(subdeckIndex);
                if (card != null) {
                    this.update(new GenericConfirmationMessage(player1.getNickname(), false,"The card is: " + card));
                }
                this.update(new SimulazioneMessage(player1.getNickname(), isLearningFlight));
                break;


            case PICK_TILE: //deve avere un tasto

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

                // If the player wants to pick from their personal STOCK
                if (pickTileMessage.isFromStock()) {
                    int stockIndex = pickTileMessage.getStockIndex();
                    Tile[] stock = player.getMyBoard().getStockInitialArray();

                    if (stock[0]== null && stock[1] == null){
                        this.update(new GenericErrorMessage(player.getNickname(), false, "No stock tiles available."));
                        this.update(new SimulazioneMessage(player.getNickname(), isLearningFlight));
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
                        //Asking to pick a tile
                        this.update(new AskStockIndexMessage(player.getNickname()));
                        return;
                    }else if (stockIndex < 0 || stockIndex >= stock.length || stock[stockIndex] == null) {
                        this.update(new GenericErrorMessage(player.getNickname(), false, "Invalid index or empty stock slot."));
                        this.update(new SimulazioneMessage(player.getNickname(), isLearningFlight));
                        break;
                    }

                    drawnTile = stock[stockIndex];
                    stock[stockIndex] = null;  // remove the tile from stock
                }

                // If the player wants to pick from face-up tiles
                else if (pickTileMessage.isFromFaceUp()) {
                    if (!game.hasFaceUpTiles()){
                        this.update(new GenericErrorMessage(player.getNickname(), false,"No face-up tiles available."));
                        this.update(new SimulazioneMessage(player.getNickname(), isLearningFlight));
                        break;
                    }
                    int index = pickTileMessage.getFaceUpIndex();
                    if(index == -1){
                        //Printing the current pile
                        for (int i = 0; i < game.getFaceUpTiles().size(); i++) {
                            Tile tile = game.getFaceUpTiles().get(i);
                            this.update(new GenericConfirmationMessage(player.getNickname(), false,i + ". " + tile + " [sx, up, dx, down] = " + Arrays.toString(tile.getConnectors())));
                        }
                        //Asking to pick a tile
                        this.update(new AskFaceUpIndexMessage(player.getNickname()));
                        return;
                    }else if (index < 0 || index >= game.getFaceUpTiles().size()) {
                        this.update(new GenericErrorMessage(player.getNickname(), false,"Invalid index for face-up tiles."));
                        this.update(new SimulazioneMessage(player.getNickname(), isLearningFlight));
                        break;
                    }

                    drawnTile = game.getFaceUpTiles().remove(index);
                    System.out.println("Tile picked from face-up pile.");
                }

                // Otherwise, draw from face-down deck
                else {
                    if (!game.hasFaceDownTiles()) {
                        this.update(new GenericErrorMessage(player.getNickname(), false,"No face-down tiles available."));
                        this.update(new SimulazioneMessage(player.getNickname(), isLearningFlight));
                        break;
                    }
                    drawnTile = game.drawTileFromFaceDown();
                    System.out.println("Tile randomly drawn from the face-down pile.");
                }

                // Assign the tile to the player
                player.setTileInHand(drawnTile);

                // Send message to the client to choose whether to place, discard, or reserve it
                this.update(new AskTileDecisionMessage(player.getNickname(), drawnTile.toString(), drawnTile.getConnectors()));

                break;

            case ROTATE_TILE: //deve avere un tasto

                Player rotatingPlayer = game.getPlayerByNickname(receivedMessage.getSender());
                Tile tileToRotate = rotatingPlayer.getTileInHand();

                if (tileToRotate == null) {
                    this.update(new GenericErrorMessage(rotatingPlayer.getNickname(), false,"No tile in hand to rotate."));
                    this.update(new SimulazioneMessage(rotatingPlayer.getNickname(), isLearningFlight));
                    break;
                }

                // Shift right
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
                    this.update(new SimulazioneMessage(currentPlayer.getNickname(), isLearningFlight));
                    break;
                }

                switch (decisionMessage.getDecision()) {
                    case DISCARD:
                        game.addToFaceUp(tile);
                        currentPlayer.setTileInHand(null);
                        System.out.println("Tile discarded and added to face-up pile.");
                        this.update(new SimulazioneMessage(currentPlayer.getNickname(), isLearningFlight));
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
                        this.update(new SimulazioneMessage(currentPlayer.getNickname(), isLearningFlight));
                        break;

                    case PLACE:
                        currentPlayer.getMyBoard().printPlayerBoard2(  currentPlayer.getNickname());
                        this.update(new GenericConfirmationMessage(currentPlayer.getNickname(), false, "Connectors:"));
                        for (int i = 0; i < currentPlayer.getMyBoard().getNumRows(); i++) {
                            for (int j = 0; j < currentPlayer.getMyBoard().getNumColumns(); j++) {
                                if (currentPlayer.getMyBoard().getMatrixTile(i, j) != null) {
                                    Tile currentTile = currentPlayer.getMyBoard().getMatrixTile(i, j);
                                    this.update(new GenericConfirmationMessage(currentPlayer.getNickname(), false,i + ". " + currentTile + " [sx, up, dx, down] = " + Arrays.toString(currentTile.getConnectors())));
                                }
                            }
                        }
                        this.update(new AskTilePlacementMessage(currentPlayer.getNickname(), tile.toString(), tile.getConnectors()));
                        break;
                }
                break;

            case PLACE_TILE:

                TilePlacementResponseMessage placementMessage = (TilePlacementResponseMessage) receivedMessage;
                Player placingPlayer = game.getPlayerByNickname(receivedMessage.getSender());
                Tile tileToPlace = placingPlayer.getTileInHand();

                if (tileToPlace == null) {
                    this.update(new GenericErrorMessage(placingPlayer.getNickname(), false, "No tile in hand to place."));
                    this.update(new SimulazioneMessage(placingPlayer.getNickname(), isLearningFlight));
                    break;
                }

                int row = placementMessage.getRow();
                int col = placementMessage.getCol();
                String pos = row + "," + col;

                Set<String> forbiddenPositions = new HashSet<>(List.of(
                        "5,4", "5,5", "5,7", "5,9", "5,10", "6,4", "6,10", "9,7"
                ));

                if (row < 5 || row > 9 || col < 4 || col > 10 || forbiddenPositions.contains(pos)) {
                    this.update(new GenericErrorMessage(placingPlayer.getNickname(), false, "Invalid position: " + pos));
                    this.update(new SimulazioneMessage(placingPlayer.getNickname(), isLearningFlight));
                    break;
                }

                // Check if the cell is already occupied
                if (placingPlayer.getMyBoard().getMatrixBoard()[row][col] != null) {
                    this.update(new GenericErrorMessage(placingPlayer.getNickname(), false, "A tile already exists at that position. "));
                    this.update(new SimulazioneMessage(placingPlayer.getNickname(), isLearningFlight));
                    break;
                }

                // Check if it's near another tile (if they are all null -> can't place the tile there)
                Tile[][] board = placingPlayer.getMyBoard().getMatrixBoard();
                if (board[row-1][col] == null && board[row+1][col] == null && board[row][col-1] == null && board[row][col+1] == null) {
                    this.update(new GenericErrorMessage(placingPlayer.getNickname(), false, "Tile must be adjacent to an existing tile."));
                    Tile tile1 = placingPlayer.getTileInHand();
                    game.addToFaceUp(tile1);
                    placingPlayer.setTileInHand(null); // remove tile from hand
                    this.update(new SimulazioneMessage(placingPlayer.getNickname(), isLearningFlight));
                    break;
                }

                // Place the tile
                placingPlayer.getMyBoard().addTile(tileToPlace, row, col);
                // Setting the parametres
                tileToPlace.setRow(row);
                tileToPlace.setCol(col);
                tileToPlace.setPlayerBoard(placingPlayer.getMyBoard());

                placingPlayer.setTileInHand(null); // remove tile from hand now that it's placed

                this.update(new SimulazioneMessage(placingPlayer.getNickname(), isLearningFlight));

                break;

            case OPTIONAL_FLIP_HOURGLASS:
                System.out.println("[SERVER] Ricevuto OPTIONAL_FLIP_HOURGLASS da " + receivedMessage.getSender());
                Player playerFlipping = game.getPlayerByNickname(receivedMessage.getSender());
                Rocket rocket = playerFlipping.getMyRocket();

                System.out.println("é stato usato l'optional flip hourglass");
                game.getBoard().optionalFlipByPlayer(rocket);

                for (String nick : connectedClients.keySet()) {
                    this.update(new FlipHourglassMessage(nick));
                }

                this.update(new SimulazioneMessage(receivedMessage.getSender(), isLearningFlight));

                break;


            case FINISHED_BUILDING:
                //quando client finirà nave, il controller riceverà il messaggio e sistemerà nave e girerà clessidre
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
                    //If everyone is done, then the flight phase starts
                    int finished = finishedPlayers.incrementAndGet();
                    if (finished == game.getRockets().size()) {
                        System.out.println("🚀 All players finished! Skipping remaining hourglass time.");
                        game.getBoard().stopHourglass(); // metodo che interrompe hourglassThread
                        startFlightPhase(); // avvia la fase di volo
                    }
                }
                break;

            case DRAW_CARD:
                System.out.println("Ricevuto DRAW_CARD");
                Player p2 = game.getPlayerByNickname(receivedMessage.getSender());

                if (game.getGameState() != GameState.FLIGHT) {
                    this.update(new GenericErrorMessage(p2.getNickname(), false,"Cannot start adventure phase, game is not in FLIGHT state."));
                    this.update(new SimulazioneMessage(receivedMessage.getSender(), isLearningFlight));
                    break;
                }

                //After the first card, we check these every time
                if(game.getDeck().getGameDeck().size() < 12 && !isLearningFlight || game.getDeck().getGameDeck().size() < 8 && isLearningFlight){
                    checkPlayersToEliminate();
                    System.out.println("sto per chiedere chi vuole ritirarsi");
                    askAllPlayersIfTheyWantToRetire(0).thenRun(() -> {
                        System.out.println("chiesto");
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

                    // Showing the card to everyone (con grafica)
                    this.broadcast(new AskShowCardMessage(p2.getNickname(), drawnCard.toString(), drawnCard.getImagePath(), drawnCard.getCardId()));

                    // Playing the card
                    drawnCard.accept(this, game.getBoard(), this);
                    //Passare tutte le cose che servono alla flight phase
                    Map<String, String[][]> playerMatrixes = new HashMap<>();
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
                        //cambio da matrice di tile a matrice di string
                        Tile[][] matrix = p.getMyBoard().getMatrixBoard();
                        int numRows = 10;
                        int numCols = 11;

                        String[][] idMatrix = new String[numRows][numCols];
                        for (int i = 0; i < numRows; i++) {
                            for (int j = 0; j < numCols; j++) {
                                if (matrix[i][j] != null) {
                                idMatrix[i][j] = matrix[i][j].getImageId();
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

                //Gli mostro la board per prendere la sua decisione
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
                    // Se l'aggiunta è fallita, reinvia il messaggio al client
                    this.update(new AskPassengerTypeMessage(sender2, rw, cl));
                }

                break;

                //GUI
            case TILE_DRAWN:
                TileDrawnMessage mesg = (TileDrawnMessage) receivedMessage;
                String drawn = mesg.getDrawnTile();
                String tileDrawn = drawn.substring(drawn.lastIndexOf('/') + 1);

                System.out.println("[CONTROLLER] il giocatore " + mesg.getSender() + "ha pescato la tile " + tileDrawn);

                game.getFaceDownTiles().removeIf(t -> t.getImageId().equals(tileDrawn));
                game.getFaceUpTiles().removeIf(t -> t.getImageId().equals(tileDrawn));

                // manda messaggio gui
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

                System.out.println("[CONTROLLER] il giocatore " + messg.getSender() + "ha aggiunto a faceUp la tile" + tileUp);

                Tile placedTile = null;
                for (Tile t : game.getAllTiles()) {
                    String tileImageName = t.getImageId().substring(t.getImageId().lastIndexOf('/') + 1);
                    if (tileImageName.equals(tileUp)) {
                        placedTile = t;
                        break;
                    }
                }
                game.getFaceUpTiles().add(placedTile);


                // manda messaggio gui
                for (String nickName : connectedClients.keySet()){
                    if (!nickName.equals(messg.getSender())) {
                        this.update(new UpdateTileMessage(nickName, up));
                    }
                }
                break;
            case PLACED_TILE_GUI:
                PlacedTileGuiMessage tpm = (PlacedTileGuiMessage) receivedMessage;
                String imageName = tpm.getPlacedTileId().substring(tpm.getPlacedTileId().lastIndexOf('/') + 1);  // estrae solo il nome del file
                int rotations= tpm.getNumberOfRotation();

                int row1 = tpm.getRow();
                int col1 = tpm.getCol();
                Player placePlayer = game.getPlayerByNickname(tpm.getSender());

                System.out.println("[CONTROLLER] il giocatore " + tpm.getSender() + "ha posizionato la tile" + imageName + "in (" + row1 + ","+ col1+ ")");

                Tile placedTile1 = null;
                for (Tile t : game.getAllTiles()) {
                    String tileImageName = t.getImageId().substring(t.getImageId().lastIndexOf('/') + 1);
                    if (tileImageName.equals(imageName)) {
                        placedTile1 = t;
                        break;
                    }
                }

                //ruotiamo la tile
                for(int i=0; i<rotations; i++){
                    placedTile1.rotate();
                }

                placedTile1.setRow(row1);
                placedTile1.setCol(col1);
                placedTile1.setPlayerBoard(placePlayer.getMyBoard());
                placePlayer.getMyBoard().addTile(placedTile1, row1, col1);

                //mandare messaggio di aggiornamento alle altre gui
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
                        this.update(new GenericErrorMessage(nick.concat(":ALREADY_IN_GAME"), false,
                                "Player " + nick + " is already in the game."));
                    }
                } else {
                    this.update(new GenericErrorMessage(nick.concat(":REENTER_FAILED"), false,
                            "Re-entry not allowed at this stage of the game: " + game.getGameState()));
                }
                break;
        }
    }

    private void drawAndPlayCard(Player p2) {
        Card drawnCard = game.getDeck().drawCard();

        if ((game.getDeck().getGameDeck().isEmpty()) || (drawnCard == null)) {
            this.broadcast(new GenericConfirmationMessage(p2.getNickname(), false,"No more cards to draw."));
            endGame();
            return;
        }
        if (game.getRockets().isEmpty()) {
            this.broadcast(new GenericConfirmationMessage(p2.getNickname(), true, "All players were eliminated."));
            endGame();
            return;
        }

        // Showing the card to everyone (con grafica)
        this.broadcast(new AskShowCardMessage(p2.getNickname(), drawnCard.toString(), drawnCard.getImagePath(), drawnCard.getCardId()));

        // Playing the card
        drawnCard.accept(this, game.getBoard(), this);
        //Passare tutte le cose che servono alla flight phase
        Map<String, String[][]> playerMatrixes = new HashMap<>();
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
            //cambio da matrice di tile a matrice di string
            Tile[][] matrix = p.getMyBoard().getMatrixBoard();
            int numRows = 10;
            int numCols = 11;

            String[][] idMatrix = new String[numRows][numCols];
            for (int i = 0; i < numRows; i++) {
                for (int j = 0; j < numCols; j++) {
                    if (matrix[i][j] != null) {
                        idMatrix[i][j] = matrix[i][j].getImageId();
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
            update(new UpdateShipMessage(nickname1, players, playerMatrixes, batteriesMap, cargoMap, passengersMap, aliensMap, pointsMap));
        }
    }


    //metodo da usare per ogni giocatore che finisce la playerBoard
    // o per tutti quelli che non l'hanno finita quando finisce il timer (poi capire in che ordine)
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

        // Inserisci colore nel path
        game.getBoard().setPathArray(chosenPosition, player.getColor());

        // Setup della board del giocatore
        PlayerBoard board = player.getMyBoard();
        board.checkBoardConnections();
        board.setNumberBatteries();
        board.setPassengerPower(); // va a chiedere anche alieni ecc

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
        game.getBoard().orderPlayer(); //riordino il rocketArray
        Player firstPlayer = game.getRockets().get(0).getRocketPlayer();
        this.update(new AskDrawCardMessage(firstPlayer.getNickname())); // messaggio di richiesta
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


//    public CompletableFuture<String> askPassengerTypeAsync(String playerNickname, AskPassengerTypeMessage message) {
//        CompletableFuture<String> future = new CompletableFuture<>();
//        pendingPassengerTypeResponses.put(playerNickname, future::complete);
//        this.update(message);
//        return future;
//    }

    public CompletableFuture<Boolean> askKeepCargoAsync(String player, AskKeepCargoMessage message) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();
        pendingYesNoResponses.put(player, future::complete);
        this.update(message);
        return future;
    }

    public CompletableFuture<TileToDeleteFromResponse> askTilePlacementAsync(String player, String actionType, Message message) {
        CompletableFuture<TileToDeleteFromResponse> future = new CompletableFuture<>();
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
     * @return List of nicknames (players who are waiting in the lobby)
     */
    public List<String> getLobby() {
        return lobby;
    }



    public void checkPlayersToEliminate() {
        List<Rocket> rockets = game.getRockets();
        List<Player> toEliminate = new ArrayList<>();

        if (rockets.isEmpty()){
            endGame();
            return;
        }

        // Il primo è quello più avanti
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

    public void eliminatedPlayer(Player player) {
        System.out.println(player.getNickname() + " is eliminated from the game.");
        broadcast (new GenericConfirmationMessage(player.getNickname(), true,player.getNickname() + " is eliminated from the game."));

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
        update(new GenericConfirmationMessage(player.getNickname(), false, "(eliminated) Your score is: " + player.getScore()));

        if(game.getRockets().isEmpty()){
            this.broadcast(new GenericConfirmationMessage("all", true,"All players were eliminated."));
            endGame();
        }
    }


    public void endGame() {
        game.getBoard().orderPlayer();
        game.setGameState(GameState.END);

        System.out.println("=== END OF THE GAME ===");
        this.calcPoints();

        System.out.println("=== FINAL SCORES ===");
        broadcast(new GenericConfirmationMessage("all", false, "=== FINAL SCORES ==="));

        Player winner = null;
        double highestScore = -1;

        //new list
        List<Player> allPlayers = new ArrayList<>();
        for (Rocket rocket : game.getRockets()) {
            allPlayers.add(rocket.getRocketPlayer());
        }
        allPlayers.addAll(eliminatedPlayers);
        // Ordering the list based on the score
        allPlayers.sort((p1, p2) -> Double.compare(p2.getScore(), p1.getScore()));

        // Printing scores for all the players
        for (Player pl : allPlayers) {
            if(eliminatedPlayers.contains(pl)){
                broadcast(new GenericConfirmationMessage(pl.getNickname(), false,pl.getNickname() + " (eliminated) score is: " + pl.getScore()));
            }else{
                broadcast(new GenericConfirmationMessage(pl.getNickname(), false,pl.getNickname() + " score is: " + pl.getScore()));
            }

            // Check if this player has the highest score
            if (pl.getScore() > highestScore) {
                highestScore = pl.getScore();
                winner = pl;
            }
        }

        // Display the winner of the game
        if (winner != null) {
            System.out.println("=== WINNER ===");
            System.out.println("Congratulations " + winner.getNickname() + "! You have won with " + highestScore + " points!");

            Map<String, Double> finalScores = new HashMap<>();
            for (Player player : allPlayers) {
                finalScores.put(player.getNickname(), player.getScore());
            }

            //invio messaggio a tutti i client
            for(String nickname : connectedClients.keySet()){
                update(new WinnerMessage(nickname, winner.getNickname(), highestScore, finalScores));

            }
        }
    }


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
            if(isLearningFlight){
                bestShipPlayer.addScore(2);
                this.update(new GenericConfirmationMessage(bestShipPlayer.getNickname(), true,bestShipPlayer.getNickname()+" ha la nave miglione, gli si aggiungono 2 punti"));
            }else{
                bestShipPlayer.addScore(4);
                this.update(new GenericConfirmationMessage(bestShipPlayer.getNickname(),true, bestShipPlayer.getNickname()+" ha la nave miglione, gli si aggiungono 4 punti"));
            }
        }
    }


    /**
     * Chiamato dal controller ogni volta che vuole inviare un messaggio al client
     * Usa la mappa connected clients e trova il destinatario e chiama il metodo notify sul client
     * @param message
     */


    /**
     * Metodo che il server chiama ogni pochi secondi per verificare
     * lo stato di ogni client collegato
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






    public void update(Message message) {

        String cleanNickname = message.getSender();

        if (cleanNickname.contains(":")) {
            cleanNickname = cleanNickname.split(":")[0];  // rimuove eventuali ":qualcosa"
        }


        ClientConnection client = this.connectedClients.get(cleanNickname);


        if (client != null) {
            client.notifyClient(message);


        } else {
            System.out.println("NO such client registered with the name: " + cleanNickname);

        }

        //System.out.println("Sent message type: " + message.getType() + " to " + cleanNickname);
    }



    //metodo per mandare messaggi generali a tutti i client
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



    //PARTE RMI
    /**
     *
     * @param nickname
     * Salva client anche nel controller che ha una mappa nickname e stub
     * serve a rispondere al client dopo aver elaborato un messaggio.
     */
    public void registerClient(String nickname, ClientConnection clientConnection) {
        if (nickname.contains(":")) {
            nickname = nickname.split(":")[0];  // PULIZIA PRIMA del put
        }

        System.out.println("🆕 Registrazione client con chiave: " + nickname);
        this.connectedClients.put(nickname, clientConnection);
        this.lobby.add(nickname);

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