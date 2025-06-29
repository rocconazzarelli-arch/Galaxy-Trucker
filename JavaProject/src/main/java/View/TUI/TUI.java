package View.TUI;

import Message.*;
import Model.*;
import Controller.*;
import Network.*;
import Network.Rmi.GameServerImpl;
import Network.Rmi.RmiClientConnection;
import Network.Socket.SocketClientConnection;
import View.GuiRunner.GUI.Gui;
import View.GuiRunner.GUI.scene.gridbaseddraggable.GameSceneBuilder;
import View.View;
import javafx.stage.Stage;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.util.*;
import java.util.concurrent.BlockingQueue;


public class TUI implements View, Serializable {

    //Output stream
    private final GalaxyTruckersPrintStream out;
    //private Scanner in = new Scanner(System.in);
    private String[][] currentShipGrid;
    private boolean[][] validPositions;
    private String username;
    private String clientToken;
    private ClientConnection connection;
    private String gameRoom;
    private final BlockingQueue<String> inputQueue;



    public TUI(ClientConnection connection, String[][] currentShipGrid, BlockingQueue<String> inputQueue) {
        this.out = new GalaxyTruckersPrintStream();
        this.connection = connection;
        this.currentShipGrid = currentShipGrid;
        this.gameRoom = null;
        this.inputQueue = inputQueue;
    }

    // ============================================
    // === CONNECTION & LOBBY FLOW ================
    // ============================================


    /**
     * Initializes a new game.
     * This method performs the necessary setup and preparations for starting a new game.
     */

    @Override
    public void setNicknameConnection(String new_nickname)
    {
        System.out.println("Il tuo nickname di gioco è : " + new_nickname + " (se è diverso da ciò che hai inserito, vuol dire che era già stato scelto!)");
        this.connection.setNickname(new_nickname);
    }

    private int readIntegerNumberFromQueue()
    {
            try
            {
                String line = inputQueue.take();
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e)
            {
                out.println("Invalid input format. Please enter a valid number.");
                return -1;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return -1; // oppure gestisci come errore
            }
    }

    private String readLineFromQueue() {
        try {
            return inputQueue.take(); // blocca finché non c'è input
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    public  String readStringFromQueue() {
        try {
            return inputQueue.take().trim();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "";
        }
    }



    public void sendMessageTUI(Message message) {
        try {
            this.connection.sendMessageToServer(message);
        } catch (Exception e) {
            System.out.println("Errore nell'invio del messaggio: " + e.getMessage());
        }
    }


    // Start the TUI and handle connection info
    public void startViewAndConnection(ConnectionFactory connectionFactory) throws RemoteException {

        String galaxyTruckerLogo =
                "          ____     __       _           __       __      __  __    __       \n" +
                        " / ___|   /  \\    | |         /  \\     \\\\   / /  \\\\_/ /   \n" +
                        "| |  _   / /\\\\   | |        / /\\\\     \\\\ / /    \\   /   \n" +
                        "| |_| | / ____ \\  | |____   / ____\\\\     / / \\\\    | | \n" +
                        "\\____|/_/    \\\\ | _____| /_/     \\\\  /_/   \\\\    |_| \n" +
                        "  _______   _____     _     _   __    __   _____     _____       \n" +
                        " |__   __| |  __ \\  | |   | |  | |  / /  | ____|   |  __ \\     \n" +
                        "    | |    | |__) |  | |   | |  | | / /   | |___|   | |__) |    \n" +
                        "    | |    | | \\    | |   | |  | | \\\\  | |____   | | \\         \n" +
                        "    |_|    |_|  \\\\ | |___| |  |_|  \\\\ | _____|  |_|  \\\\      \n" +
                        "\n";



        out.println(ColorUI.YELLOW_TEXT + galaxyTruckerLogo + ColorUI.RESET);
        out.println("Welcome to Galaxy Trucker – The Space Trucking Adventure!");
        out.println("Starting the connection phase...");
        this.doConnection(connectionFactory);

    }


    public void setConnection(ClientConnection connection)
    {
        this.connection = connection;
    }

    /**
     * Asks the username
     */
    @Override
    public String askNickname() {
        boolean firstError = true;
        String input = null;
        out.println("Enter your username:");
        do {
            out.print(">>> ");
            input = readStringFromQueue();
        } while (input == null || input.isEmpty());
        TuiPrinter.clearConsole(out);
        this.username = input;
        return username;
    }

    /**
     * Asks the gameroom
     */
    public String askGameRoom() {
        out.println("Enter your game room:");
        String input;
        do {
            out.print(">>> ");
            input = readStringFromQueue();
        } while (input == null || input.isEmpty());

        TuiPrinter.clearConsole(out);
        return input;
    }


    @Override
    public void firstPlayerCommunication(String firstPlayer) {

        if (getUsername().equals(firstPlayer)) {
            out.println("You are the first player\n");
        } else {
            out.println("The first player is: " + firstPlayer + "\n");
        }
    }



    public boolean askIfCreateGameRoom() {
        out.println("Do you want to create a new game room? (y/n)");

        String input;
        do {
            out.print(">>> ");
            input = readStringFromQueue().toLowerCase();

            if (input.equals("y")) return true;
            if (input.equals("n")) return false;

            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);
    }



     /**
     * Notifies the user that the maximum number of players has been reached in the game room.
     * Typically called when a player attempts to join a full game.
     *
     * @param message the message to display to the user, explaining that the room is full
     */
    @Override
    public void maxPlayerReached(String message) {
        System.out.println(message);
    }


    /*
    Create connection!!
     */
    /**
     * Create connection!!
     */
    public void doConnection(ConnectionFactory connectionFactory) throws RemoteException {

        boolean validConnection = false;
        boolean firstError = true;
        int connection = -1;

        String username = askNickname();

        out.printf("Hi %s!%n", username);
        out.println("\nEnter the connection type (0 = Sockets or 1 = RMI):");

        do {
            out.print(">>> ");
            String input = readStringFromQueue(); // usa la queue

            try {
                connection = Integer.parseInt(input);
                if (connection >= 0 && connection <= 1) {
                    validConnection = true;
                } else {
                    firstError = promptInputError(firstError, "Invalid selection!");
                }
            } catch (NumberFormatException e) {
                firstError = promptInputError(firstError, "Invalid integer!");
            }
        } while (!validConnection);

        TuiPrinter.clearConsole(out);

        if (connection == 0) {
            out.println("You chose Socket connection\n");
        } else {
            out.println("You chose RMI connection\n");
        }

        String address = askAddress();
        out.println("\nServer Address: " + address);

        int port = askPort(connection);
        out.println("\nServer Port: " + port);



        boolean createRoom = askIfCreateGameRoom();

        String roomName = askGameRoom();

        if (createRoom) {
            this.gameRoom = roomName;
            out.println("\nCreating new game room: " + roomName);
        } else {
            out.println("\nJoining game room: " + roomName);
            this.gameRoom = roomName;
        }

        try {
            this.connection = connectionFactory.createConnection(connection, username, address, port, this, roomName);

            if (this.connection == null) {
                promptError("Connection failed unexpectedly.", true);
            }

        } catch (Exception e) {
            promptError(e.getMessage(), true);
        }

        if (this.connection == null) {
            promptError("Connection not established. Cannot send LearningFlight response.", true);
            return;
        }

        this.sendMessageTUI(new JoinGameMessage(username, roomName));
    }

    /**
     * Asks and verify the address
     *
     * @return a verified address
     */

    public String askAddress() {
        out.println("Enter the server address (default is \"localhost\"):");
        String address;
        do {
            out.print(">>> ");
            address = readStringFromQueue();
            if (address.isEmpty()) {
                return "localhost";
            }
            return address;
        } while (true);
    }

    /**
     * Asks and verify the port
     *
     * @param connection type to set the default port
     * @return a verified port
     */
    public int askPort(int connection) {
        int defaultPort = (connection == 0 ? 2727 : 7272);
        out.println("\nEnter the server port (default " + defaultPort + "):");

        do {
            out.print(">>> ");
            int port = readIntegerNumberFromQueue();
            if (port <= 0) return defaultPort;
            return port;
        } while (true);
    }

//    public void connectionResponse(ConnectionResponse response) {
//
//        TuiPrinter.clearConsole(out);
//        if (response.getStatus() == MessageStatus.ERROR) {
//
//
//            promptError(response.getMessage(), false);
//            out.println();
//            doConnection();
//        } else {
//            out.println("Connected to server with username " + getUsername());
//        }
//    }

    public void loadResponse() {

        TuiPrinter.clearConsole(out);
        out.println("You joined a loaded game.\nWaiting for other players!");

    }
/*
    public void lobbyJoinResponse(Response response) {

        TuiPrinter.clearConsole(out);

        // Corrected status check: Use response.getStatus() directly
        if (response.getStatus() == MessageStatus.ERROR) {
            out.println(response.getMessage()); // Print the error message
            out.println();
        } else {
            out.println("You joined the lobby!\n\nWait for the game to start...\n");
        }

    }

 */

    @Override
    public void playersLobbyUpdate(List<String> users) {

        out.println("Players in lobby: " + String.join(", ", users));

    }

    // ============================================
    // =============== GAME SETUP =================
    // ============================================


    //ASK_MAX_PLAYER
    @Override
    public void askPlayersNumber() {
        int numOfPlayers;

        do {
            out.print("How many players do you want to play with (between 2 and 4)? ");
            numOfPlayers = readIntegerNumberFromQueue();

            if (numOfPlayers < 2 || numOfPlayers > Game.MAX_PLAYERS) {
                out.println("Invalid number. Please enter a number between 2 and " + Game.MAX_PLAYERS + ".");
            }

        } while (numOfPlayers < 2 || numOfPlayers > Game.MAX_PLAYERS);

        sendMessageTUI(new MaxPlayersMessage(connection.getNickname(), numOfPlayers));
    }

    //ASK_LEARNING_FLIGHT
    @Override
    public void askLearningFlight() {
        out.println("Do you want to practice with a Learning Flight? (y/n)");
        String input;
        do {
            out.print(">>> ");
            input = readStringFromQueue().toLowerCase();
            if (input.equals("y") || input.equals("n")) break;
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        sendMessageTUI(new LearningFlightResponse(connection.getNickname(), input.equals("y")));
    }

    //ASK_NICKNAME
    @Override
    public void askNicknameControl() {
        boolean firstError = true;
        String input = null;

        out.println("Enter your username:");
        do {
            out.print(">>> ");
            try {
                input = inputQueue.take();  // aspetta finché non riceve input
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                out.println("❌ Input interrupted. Try again.");
                return;
            }
        } while (input == null || input.trim().isEmpty());

        String username = input.trim();
        TuiPrinter.clearConsole(out);
        sendMessageTUI(new JoinGameMessage(this.connection.getNickname(), username));

    }



    @Override
    public void showLoginResponse(boolean validNickname, boolean connectionEstablished) {
        if (!connectionEstablished) {
            System.out.println("For some stuff, it's impossible to establish a connection with the server.");
            System.exit(-1);
        } else if (!validNickname) {
            askNickname();
        } else {
            System.out.println("Connection successful.");
        }
    }

    @Override
    public void showPlayersList(List<String> players) {
        System.out.println("Player's list: ");
        for (String nickname : players) {
            System.out.println(nickname);
        }
    }

    // ============================================
    // ============ BUILDING PHASE ================
    // ============================================

    //ASK_TILE_DECISION
    @Override
    public void askTileDecision(String sender, String tile, int[] connectors) {
        boolean decisionMade = false;

        while (!decisionMade) {
            out.println(sender + ", you drew the tile: " + tile + ". These are the connectors [sx, up, dx, down] = " + Arrays.toString(connectors));
            out.println("What do you want to do?");
            out.println("1. PLACE");
            out.println("2. DISCARD");
            out.println("3. RESERVE");
            out.println("4. ROTATE");

            int choice = -1;
            do {
                out.print(">>> ");
                String input = readStringFromQueue(); // ✅ Usa la queue
                try {
                    choice = Integer.parseInt(input);
                    if (choice < 1 || choice > 4) {
                        out.println("Invalid input. Please enter a number between 1 and 4.");
                    }
                } catch (NumberFormatException e) {
                    out.println("Invalid input. Please enter a valid number.");
                }
            } while (choice < 1 || choice > 4);

            switch (choice) {
                case 1 -> {
                    sendMessageTUI(new TileDecisionResponseMessage(connection.getNickname(), TileDecisionType.PLACE, tile));
                    decisionMade = true;
                }
                case 2 -> {
                    sendMessageTUI(new TileDecisionResponseMessage(connection.getNickname(), TileDecisionType.DISCARD, tile));
                    decisionMade = true;
                }
                case 3 -> {
                    sendMessageTUI(new TileDecisionResponseMessage(connection.getNickname(), TileDecisionType.RESERVE, tile));
                    decisionMade = true;
                }
                case 4 -> {
                    sendMessageTUI(new RotateTileMessage(connection.getNickname()));
                }
            }
        }
    }



    //ASK_TILE_PLACEMENT
    @Override
    public void askTilePlacement(String sender, String tile, int[] connectors) {
        out.println(sender + ", where do you want to place the tile: " + tile + ". This are the connectors [sx, up, dx, down] = " + Arrays.toString(connectors));


        // Ask the user to select a tile (row and column)
        int row = askRow();
        int col = askColumn();

        sendMessageTUI(new TilePlacementResponseMessage(this.connection.getNickname(), row, col));
    }

    @Override
    public void updateShip(List<String> nickname, Map<String, TileInfo[][]> matrix, Map<String, Integer>  batteries, Map<String, Integer>  cargo, Map<String, Integer>  passengers, Map<String, Integer>  aliens, Map<String, Double> points) {
//        this.currentShipGrid = updatedMatrix;
//        showModelUpdate();
    }

    @Override
    public void printShipRepresentation(String shipRepresentation) {
        out.println(shipRepresentation);
    }

    @Override
    public void showModelUpdate() {
        //printShipWithSymbols(out, currentShipGrid, validPositions);
    }

    //ASK_PASSENGER_TYPE
    @Override
    public void askPassengerType(String sender, int row, int col) {

        out.println(sender + ", choose the type of passenger to add at (" + row + "," + col + "): ");
        out.println("1. Astronaut");
        out.println("2. Brown Alien");
        out.println("3. Purple Alien");

        int choice = -1;
        do {
            out.print(">>> ");
            String input = readStringFromQueue();
            try {
                choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= 3) {
                    break;
                } else {
                    out.println("Invalid input. Please enter 1, 2, or 3.");
                }
            } catch (NumberFormatException e) {
                out.println("Invalid input. Please enter a valid number.");
            }
        } while (true);

        switch (choice) {
            case 1 -> sendMessageTUI(new PassengerTypeStringMessage(this.connection.getNickname(), "ASTRONAUT", row, col));
            case 2 -> sendMessageTUI(new PassengerTypeStringMessage(this.connection.getNickname(), "BROWN", row, col));
            case 3 -> sendMessageTUI(new PassengerTypeStringMessage(this.connection.getNickname(), "PURPLE", row, col));
        }
    }

    // ============================================
    // === FLIGHT PHASE INTERACTIONS ==============
    // ============================================


    //ASK_DRAW_CARD
    @Override
    public void askDrawCard(String sender) {
        out.println(sender + ", press y if you want to draw a card.");

        String input;
        do {
            out.print(">>> ");
            input = readStringFromQueue().toLowerCase(); // ✅ legge dalla queue
            if (input.equals("y")) {
                break;
            }
            out.println("Invalid input. Please enter 'y'.");
        } while (true);

        sendMessageTUI(new DrawCardMessage(this.connection.getNickname()));
    }

    //ASK_SHOW_CARD
    @Override
    public void askShowCard(String sender, String cardString, String cardImageString, int cardID){
        out.println("Card drowned: " + cardString);
    }


    //ASK_RETIRE
    @Override
    public void askRetire(String sender) {
        out.println(sender + ", do you want to retire? (y/n)");
        String input;

        do {
            out.print(">>> ");
            input = readStringFromQueue().toLowerCase();  // ✅ legge dalla queue
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), input.equals("y")));
    }

    //ASK_EXPLORE
    @Override
    public void askExplore(String sender) {
        out.println(sender + ", do you want to explore? (y/n)");
        String input;

        do {
            out.print(">>> ");
            input = readStringFromQueue().toLowerCase();  // ✅ Usa la queue
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), input.equals("y")));
    }

    //ASK_WHICH_PLANET
    @Override
    public void askWhichPlanet(String sender, List<Integer> availablePlanets, List<List<Integer>> planetCargo) {
        out.println(sender + ", choose a planet:");

        for (int i = 0; i < availablePlanets.size(); i++) {
            out.println((i + 1) + ". " + planetCargo.get(i));
        }

        int choice = -1;
        while (choice < 1 || choice > availablePlanets.size()) {
            out.print("Enter choice (1-" + availablePlanets.size() + "): ");
            String input = readStringFromQueue();
            try {
                choice = Integer.parseInt(input);
                if (choice < 1 || choice > availablePlanets.size()) {
                    out.println("Invalid selection. Try again.");
                }
            } catch (NumberFormatException e) {
                out.println("Please enter a valid number.");
            }
        }

        sendMessageTUI(new WhichPlanetResponseMessage(this.connection.getNickname(), choice));
    }

    //ASK_BATTERY_TILE
    @Override
    public void askBatteryTile(String sender) {
        out.println(this.connection.getNickname() + ", choose a tile to remove a battery from:");

        int row = askRow();      // già usa queue
        int column = askColumn();

        sendMessageTUI(new TileToDeleteFromResponse(this.connection.getNickname(), row, column));
    }


    //ASK_PASSENGER_TILE
    @Override
    public void askPassengerTile(String sender) {
        out.println(sender + ", choose a tile to remove a passenger from:");

        int row = askRow();      // già usa queue
        int column = askColumn();

        sendMessageTUI(new TileToDeleteFromResponse(this.connection.getNickname(), row, column));
    }

    //ASK_KEEP_CARGO
    @Override
    public void askKeepCargo(String sender, int cargo) {
        out.println(sender + ", do you want to keep the cargo: " + cargo + "? (y/n)");
        String input;

        do {
            out.print(">>> ");
            input = readStringFromQueue().trim().toLowerCase();  // ✅ Usa la queue
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), input.equals("y")));
    }

    //ASK_CARGO_PLACEMENT
    @Override
    public void askCargoPlacement(String sender, int cargo) {
        out.println(sender + ", you received cargo with value: " + cargo);
        out.println("Please choose a storage tile to place your cargo:");

        int row = askRow();     // già usa queue
        int col = askColumn();

        sendMessageTUI(new TileToDeleteFromResponse(this.connection.getNickname(), row, col));
    }


    //ASK_USE_BATTERY_SHIELD
    @Override
    public void askUseBatteryShield(String sender, int direction) {
        String dirText = switch (direction) {
            case 0 -> "up";
            case 1 -> "right";
            case 2 -> "down";
            case 3 -> "left";
            default -> "unknown";
        };

        out.println(sender + ", a meteor is coming from " + dirText + ". Do you want to use a battery to activate the shield? (y/n)");

        String input;
        do {
            out.print(">>> ");
            input = readStringFromQueue().trim().toLowerCase(); // ✅ usa la queue
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), input.equals("y")));
    }

    //ASK_USE_BATTERY_DRILL
    @Override
    public void askUseBatteryDrill(String sender) {
        out.println(sender + ", do you want to use a battery to activate the drill? (y/n)");
        String input;

        do {
            out.print(">>> ");
            input = readStringFromQueue().trim().toLowerCase(); // ✅ usa la queue
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), input.equals("y")));
    }


    //ASK_USE_BATTERY_HEATER
    @Override
    public void askUseBatteryHeater(String sender) {
        out.println(sender + ", do you want to use a battery to activate the heater? (y/n)");
        String input;

        do {
            out.print(">>> ");
            input = readStringFromQueue().trim().toLowerCase();  // ✅ Usa la queue
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), input.equals("y")));
    }


    @Override
    public void askReEnterGame(String nickname) {
        out.println(nickname + ", do you want to re-enter the game? (y/n)");
        String input;

        do {
            out.print(">>> ");
            input = readStringFromQueue().trim().toLowerCase();  // ✅ usa la queue
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), input.equals("y")));
    }

    @Override
    public void updatePosition(String[] pathArray){
        StringBuilder sb = new StringBuilder("Gameboard: [");

        for (int i = 0; i < pathArray.length; i++) {
            if (pathArray[i] != null) {
                sb.append(pathArray[i]);
            } else {
                sb.append(" ");
            }

            if (i < pathArray.length - 1) {
                sb.append("|");
            }
        }

        sb.append("]");
        out.println(sb.toString());
    }


    @Override
    public void showFirstPlayerMessage(String message) {
        out.println(ColorUI.YELLOW_TEXT + "╔══════════════════════════════════╗" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "║ 🚀 FIRST PLAYER ANNOUNCEMENT!    ║" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "╚══════════════════════════════════╝" + ColorUI.RESET);
        out.println("🎉 " + message + " 🎉");
        out.println();
    }

    @Override
    public void showWinner(String winnerName, double score, Map<String, Double> finalScores) {
        out.println(ColorUI.YELLOW_TEXT + "╔═══════════════════════════════╗" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "║ GAME OVER • WE HAVE A WINNER! ║" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "╚═══════════════════════════════╝" + ColorUI.RESET);
        out.println("🎉 Congratulations " + winnerName + "! 🎉");
        out.println("⭐ Final Score: " + score + " points ⭐");
        out.println();
    }


    @Override
    public void showScoreBoard(Map<String, Integer> scoreBoardMap) {
        out.println(ColorUI.YELLOW_TEXT + "╔═════════════════════════╗" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "║ 📊 FINAL SCOREBOARD     ║" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "╚═════════════════════════╝" + ColorUI.RESET);
        scoreBoardMap.forEach((player, score) ->
                out.println("👨‍🚀 " + player + " → " + score + " points")
        );
        out.println();
    }

    @Override
    public void startBuildPhase(int hourglassTime, int maxFlips, List<String> faceDownTiles, List<String> playerArray, String playerColor) {
        out.println(ColorUI.YELLOW_TEXT + "╔══════════════════════════════╗" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "║   🚧 BUILD PHASE STARTED!    ║" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "╚══════════════════════════════╝" + ColorUI.RESET);
        if(hourglassTime != 0 && maxFlips != 0) {
            out.println("⏳ You have " + hourglassTime + " seconds and up to " + maxFlips + " hourglass flips.");
            out.println("💡 Start building your ship!");
        }else{ //learning flight
            out.println("🔧 Build Phase has started! You don't have a time limit, the flight will start when each player is done building their ship.");
        }
    }

    @Override
    public void updateFaceTileLists(String tileToRemove) {

    }

    @Override
    public void updatePlayerBoardTileGui(String nickname,String tileToAdd, int row, int column)
    {
    }

    @Override
    public void startGuiHourglassTimer(){
        out.println("The hourglass is starting");
    }

    @Override
    public void startFlightPhase(String[] pathArray, List<String> players, Map<String, TileInfo[][]> matrix, Map<String, Integer> batteries, Map<String, Integer> cargo, Map<String, Integer> passengers, Map<String, Integer> aliens, Map<String, Double> points, boolean isLearningFlight) {
        out.println(ColorUI.YELLOW_TEXT + "╔══════════════════════════════╗" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "║ 🚀 FLIGHT PHASE INITIATED!   ║" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "╚══════════════════════════════╝" + ColorUI.RESET);
        out.println("🛰️ Buckle up! Your ship is about to face the galaxy’s challenges!");
        out.println();
    }


    /**
     * @Override public void askColumnAndPositions() {
     * }
     **/


// ============================================
// === END GAME ===============================
// ============================================
    public void endGame(String outcome) {
        out.println(ColorUI.YELLOW_TEXT + outcome + ColorUI.RESET);
    }

// ============================================
// === HELPERS ================================
// ============================================

    public boolean promptInputError(boolean firstError, String errorMessage) {
        out.print(ColorUI.CLEAR_LINE);
        if (!firstError) {
            out.print(ColorUI.CLEAR_LINE);
        }
        out.println(errorMessage);
        return false;
    }

    public void promptError(String message, boolean waitForInput) {
        out.println(ColorUI.RED_TEXT + message + ColorUI.RESET);
        if (waitForInput) {
            out.println("Press Enter to continue...");
            readStringFromQueue();  // ✅ aspetta che l’utente prema INVIO
        }
    }

   /*
    public int readIntegerNumber() {
        Scanner in = new Scanner(System.in);

        int number;

        try {
            number = Integer.parseInt(in.nextLine());
        } catch (NumberFormatException ignored) {
            number = 0;
        }

        return number;
    }
    */




    public String getUsername() {
        return username;
    }

    public String getClientToken() {
        return clientToken;
    }

    public void setClientToken(String token) {
        this.clientToken = token;
    }

    /**
     * private boolean sendRequest(Message message) {
     * try {
     * // Send the message to the controller for processing
     * controller.handleMessage(message);
     * return true;  // Message handled successfully
     * } catch (IOException e) {
     * // Handle I/O specific errors
     * System.err.println("I/O error while sending the request: " + e.getMessage());
     * } catch (RemoteException e) {
     * // Handle RMI specific errors
     * System.err.println("Remote connection error: " + e.getMessage());
     * } catch (Exception e) {
     * // Handle other types of exceptions
     * System.err.println("An error occurred while sending the request: " + e.getMessage());
     * }
     * return false;  // Return false if any error occurred
     * }
     **/

    public int askRow() {
        int row = -1;
        while (true) {
            out.print("Enter row (between 5 and 9): ");
            row = readIntegerNumberFromQueue();
            if (row >= 5 && row <= 9) return row;
            out.println("Invalid input. Please enter a row between 5 and 9.");
        }
    }

    public int askColumn() {
        int col = -1;
        while (true) {
            out.print("Enter column (between 4 and 10): ");
            col = readIntegerNumberFromQueue();
            if (col >= 4 && col <= 10) return col;
            out.println("Invalid input. Please enter a column between 4 and 10.");
        }
    }


    @Override
    public void genericConfirmation(boolean gui, String message){

    }
    @Override
    public void genericError(boolean gui, String message){

    }


    @Override
    public void askStockIndex() {
        out.println("Enter index of the tile in your stock:");
        int stockIndex = readIntegerNumberFromQueue();  // ✅ Usa la queue
        sendMessageTUI(new PickTileMessage(connection.getNickname(), false, -1, true, stockIndex));
    }

    @Override
    public void askFaceUpIndex() {
        out.println("Enter index of the face-up tile you want to pick:");
        int faceUpIndex = readIntegerNumberFromQueue();  // ✅ Usa la queue
        sendMessageTUI(new PickTileMessage(connection.getNickname(), true, faceUpIndex, false, -1));
    }


    //metodo per simulare i tasti
    @Override
    public void simulateBuildingPhaseActions(boolean isLearningFlight) {

            // Stampa le opzioni che il giocatore può scegliere
            out.println("Choose an action:");
            out.println("1. Pick a tile");
            out.println("2. Pick a card");
            out.println("3. Finished building");
            if(!isLearningFlight){
                out.println("4. Flip hourglass");
            }


            // Leggi la scelta principale
            int choice = readIntegerNumberFromQueue();

            switch (choice) {
                case 1:
                    out.println("From where do you want to pick a tile?");
                    out.println("1. Face-down pile");
                    out.println("2. Face-up tiles");
                    out.println("3. Your stock");

                    int subChoice = readIntegerNumberFromQueue();  // ✅ sostituito
                    switch (subChoice) {
                        case 1:
                            sendMessageTUI(new PickTileMessage(connection.getNickname(), false, -1, false, -1));
                            break;
                        case 2:
                            sendMessageTUI(new PickTileMessage(connection.getNickname(), true, -1, false, -1));
                            break;
                        case 3:
                            sendMessageTUI(new PickTileMessage(connection.getNickname(), false, -1, true, -1));
                            break;
                        default:
                            out.println("Invalid choice. Returning to main menu.");
                            break;
                    }
                    break;

                case 2:
                    sendMessageTUI(new PickCardMessage(this.connection.getNickname(), 1));
                    break;

                case 4:
                    sendMessageTUI(new FlipHourglassMessage(this.connection.getNickname()));
                    break;

                case 3:
                    sendMessageTUI(new FinishedBuildingMessage(this.connection.getNickname()));
                    break;

                default:
                    out.println("Invalid choice. Please select a valid action.");
                    break;
            }

    }



    @Override
    public void addFaceUpTile(String tilePath) {
    }



}

