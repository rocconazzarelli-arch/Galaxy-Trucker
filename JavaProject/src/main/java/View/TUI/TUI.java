package View.TUI;

import Message.*;
import Model.*;
import Controller.*;
import Network.*;
import View.GuiRunner.GUI.Gui;
import View.GuiRunner.GUI.scene.gridbaseddraggable.GameSceneBuilder;
import View.View;

import java.util.*;

import static View.TUI.TuiPrinter.printShipWithSymbols;

public class TUI implements View {

    //Output stream
    private final GalaxyTruckersPrintStream out;
    //private Scanner in = new Scanner(System.in);
    private Tile[][] currentShipGrid;
    private boolean[][] validPositions;
    private String username;
    private String clientToken;
    private ClientConnection connection;
    private String gameRoom;



    public TUI(ClientConnection connection, Tile[][] currentShipGrid) {
        this.out = new GalaxyTruckersPrintStream();
        this.connection = connection;
        this.currentShipGrid = currentShipGrid;
        this.gameRoom = null;
    }

    // ============================================
    // === CONNECTION & LOBBY FLOW ================
    // ============================================


    /**
     * Initializes a new game.
     * This method performs the necessary setup and preparations for starting a new game.
     */


    public void initGame() {
    }


    public void sendMessageTUI(Message message) {
        try {
            this.connection.sendMessageToServer(message);
        } catch (Exception e) {
            System.out.println("Errore nell'invio del messaggio: " + e.getMessage());
        }
    }


    // Start the TUI and handle connection info
    public void startViewAndConnection() {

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
        this.doConnection();

    }


    public void setConnection(ClientConnection connection)
    {
        this.connection = connection;
    }

    public void setCurrentShipGrid(Tile[][] currentShipGrid)
    {
        this.currentShipGrid = currentShipGrid;
    }

    /**
     * Asks the username
     */
    @Override
    public String askNickname() {
        Scanner in = new Scanner(System.in);
        boolean firstError = true;
        String input = null;
        out.println("Enter your username:");
        do {
            out.print(">>> ");
            input = in.nextLine();
//            if (!Game.isValidNickname(input) || Game.isNicknameTaken(input)) {
//                firstError = promptInputError(firstError, "Invalid username!");
//                input = null;
//            }
        } while (input == null);
        TuiPrinter.clearConsole(out);
        this.username = input; // store username!


        return username;
    }


    /**
     * Asks the gameroom
     */
    public String askGameRoom() {
        boolean firstError = true;
        String input = null;
        Scanner in = new Scanner(System.in);
        out.println("Enter your game room:");
        do {
            out.print(">>> ");
            input = in.nextLine();
//            if (!Game.isValidNickname(input) || Game.isNicknameTaken(input)) {
//                firstError = promptInputError(firstError, "Invalid username!");
//                input = null;
//            }
        } while (input == null);
        TuiPrinter.clearConsole(out);
        String gameRoom = input; // store username!

        return gameRoom;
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
        Scanner in = new Scanner(System.in);

        String input;
        do {
            out.print(">>> ");
            input = in.nextLine().trim().toLowerCase();

            if (input.equals("y")) {
                return true;
            } else if (input.equals("n")) {
                return false;
            } else {
                out.println("Invalid input. Please enter 'y' or 'n'.");
            }
        } while (true);
    }





    /*
    Create connection!!
     */
    public void doConnection() {

        boolean validConnection = false;
        boolean firstError = true;
        int connection = -1;

        String username = askNickname();
        Scanner in = new Scanner(System.in);

        out.printf("Hi %s!%n", username);
        out.println("\nEnter the connection type (0 = Sockets or 1 = RMI):");

        do {
            out.print(">>> ");

            if (in.hasNextInt()) {
                connection = in.nextInt();
                in.nextLine();

                if (connection >= 0 && connection <= 1) {
                    validConnection = true;
                } else {
                    firstError = promptInputError(firstError, "Invalid selection!");
                }
            } else {
                in.nextLine();
                firstError = promptInputError(firstError, "Invalid integer!");
            }
        } while (!validConnection);

        TuiPrinter.clearConsole(out);

        if (connection == 0)
        {
            out.println("You chose Socket connection\n");
        }
        else
        {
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

            this.connection = ConnectionFactory.createConnection(connection, username, address, port, this, roomName);

            //this.connection.getServer().roomManager.getControllerByPlayer(username).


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


        String address;
        Scanner in = new Scanner(System.in);
        boolean firstError = true;

        out.println("Enter the server address (default is \"localhost\"):");

        do {
            out.print(">>> ");

            if (in.hasNextLine())
            {
                address = in.nextLine();
                return address;
                /**
                if (address.isEmpty())
                {
                    return "localhost";
                }
                else
                {
                    in.nextLine();
                    firstError = promptInputError(firstError, "Invalid address!");
                }
                 **/
            }
        } while (true);
    }

    /**
     * Asks and verify the port
     *
     * @param connection type to set the default port
     * @return a verified port
     */
    public int askPort(int connection)
    {

        Scanner in = new Scanner(System.in);
        int defaultPort = (connection == 0 ? 2727 : 7272);
        out.println("\nEnter the server port (default " + defaultPort + "):");
        in.reset();

        do {
            out.print(">>> ");

            if (in.hasNextInt()) {
                int port = in.nextInt();
                in.nextLine();

                return port;
            }
        } while (true);
    }

    public void connectionResponse(ConnectionResponse response) {

        TuiPrinter.clearConsole(out);
        if (response.getStatus() == MessageStatus.ERROR) {


            promptError(response.getMessage(), false);
            out.println();
            doConnection();
        } else {
            out.println("Connected to server with username " + getUsername());
        }
    }

    public void loadResponse() {

        TuiPrinter.clearConsole(out);
        out.println("You joined a loaded game.\nWaiting for other players!");

    }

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
            numOfPlayers = readIntegerNumber();

            if (numOfPlayers < 2 || numOfPlayers > Game.MAX_PLAYERS) {
                out.println("Invalid number. Please enter a number between 2 and " + Game.MAX_PLAYERS + ".");
            }

        } while (numOfPlayers < 2 || numOfPlayers > Game.MAX_PLAYERS);

        sendMessageTUI(new MaxPlayersMessage(connection.getNickname(), numOfPlayers));
    }

    //ASK_LEARNING_FLIGHT
    @Override
    public void askLearningFlight(){
        Scanner in = new Scanner(System.in);
        out.println("Do you want to practice with a Learning Flight? (y/n)");
        String input;
        do {
            out.print(">>> ");
            input = in.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);
        if (input.equals("y")) {
            sendMessageTUI(new LearningFlightResponse(connection.getNickname(), true));
        }else{
            sendMessageTUI(new LearningFlightResponse(connection.getNickname(), false));
        }

    }

    //ASK_NICKNAME
    @Override
    public void askNicknameControl(){
        boolean firstError = true;
        String input = null;
        Scanner in = new Scanner(System.in);
        out.println("Enter your username:");
        do {
            out.print(">>> ");
            input = in.nextLine();
        } while (input == null);
        TuiPrinter.clearConsole(out);
        this.username = input; // store username!

        sendMessageTUI(new JoinGameMessage(this.connection.getNickname(), this.username));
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
    public void askTileDecision(String sender, Tile tile) {
        boolean decisionMade = false;
        Scanner in = new Scanner(System.in);

        while (!decisionMade) {
            out.println(sender + ", you drew the tile: " + tile + ". These are the connectors [sx, up, dx, down] = " + Arrays.toString(tile.getConnectors()));
            out.println("What do you want to do?");
            out.println("1. PLACE");
            out.println("2. DISCARD");
            out.println("3. RESERVE");
            out.println("4. ROTATE");

            int choice = -1;
            do {
                out.print(">>> ");
                if (in.hasNextInt()) {
                    choice = in.nextInt();
                    in.nextLine(); // Consume newline
                } else {
                    in.nextLine(); // Consume invalid input
                    out.println("Invalid input. Please enter 1, 2, 3, or 4.");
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
    public void askTilePlacement(String sender, Tile tile) {
        out.println(sender + ", where do you want to place the tile: " + tile + ". This are the connectors [sx, up, dx, down] = " + Arrays.toString(tile.getConnectors()));


        // Ask the user to select a tile (row and column)
        int row = askRow();
        int col = askColumn();

        sendMessageTUI(new TilePlacementResponseMessage(this.connection.getNickname(), row, col));
    }

    @Override
    public void updateShip(UpdateShipMessage msg) {
        this.currentShipGrid = msg.getShipGrid();
        showModelUpdate();
    }

    @Override
    public void printShipRepresentation(String shipRepresentation) {
        out.println(shipRepresentation);
    }

    @Override
    public void showModelUpdate() {
        printShipWithSymbols(out, currentShipGrid, validPositions);
    }

    //ASK_PASSENGER_TYPE
    @Override
    public void askPassengerType(String sender, int row, int col) {

        out.println(sender + ", choose the type of passenger to add at (" + row + "," + col + "): ");
        out.println("1. Astronaut");
        out.println("2. Brown Alien");
        out.println("3. Purple Alien");

        int choice = -1;
        Scanner in = new Scanner(System.in);
        do {
            out.print(">>> ");
            if (in.hasNextInt()) {
                choice = in.nextInt();
                in.nextLine();
                if (choice >= 1 && choice <= 3) {
                    break;
                }
            } else {
                in.nextLine();
            }
            out.println("Invalid input. Please enter 1, 2, or 3.");
        } while (true);

        if( choice == 1) {
            sendMessageTUI(new PassengerTypeStringMessage(this.connection.getNickname(), "ASTRONAUT"));
        }

        if( choice == 2) {
            sendMessageTUI(new PassengerTypeStringMessage(this.connection.getNickname(), "BROWN"));
        }

        if( choice == 3) {
            sendMessageTUI(new PassengerTypeStringMessage(this.connection.getNickname(), "PURPLE"));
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
        Scanner in = new Scanner(System.in);
        do {
            out.print(">>> ");
            input = in.nextLine().trim().toLowerCase();
            if (input.equals("y")) {
                break;
            }
            out.println("Invalid input. Please enter 'y'.");
        } while (true);

        if (input.equals("y")) {
            sendMessageTUI(new DrawCardMessage(this.connection.getNickname()));
        }
    }

    //ASK_SHOW_CARD
    @Override
    public void askShowCard(String sender, Card card){
        out.println("Card drowned: " + card.getCardName());
    }


    //ASK_RETIRE
    @Override
    public void askRetire(String sender) {
        out.println(sender + ", do you want to retire? (y/n)");
        String input;
        Scanner in = new Scanner(System.in);
        do {
            out.print(">>> ");
            input = in.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        if (input.equals("y")) {
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), true));
        } else
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), false));
    }


    //ASK_EXPLORE
    @Override
    public void askExplore(String sender) {
        out.println(sender + ", do you want to explore? (y/n)");
        String input;
        Scanner in = new Scanner(System.in);
        do {
            out.print(">>> ");
            input = in.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        if (input.equals("y")) {
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), true));
        } else
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), false));
    }

    //ASK_WHICH_PLANET
    @Override
    public void askWhichPlanet(String sender, List<Integer> availablePlanets) {
        out.println(sender + ", choose a planet:");
        Scanner in = new Scanner(System.in);

        for (int i = 0; i < availablePlanets.size(); i++) {
            out.println((i + 1) + ". " + availablePlanets.get(i));
        }

        int choice = -1;
        while (choice < 1 || choice > availablePlanets.size()) {
            out.print("Enter choice (1-" + availablePlanets.size() + "): ");
            if (in.hasNextInt()) {
                choice = in.nextInt();
                in.nextLine();
            } else {
                in.nextLine();
                out.println("Please enter a valid number.");
            }
        }
        sendMessageTUI(new WhichPlanetResponseMessage(this.connection.getNickname(), choice));
    }


    //ASK_BATTERY_TILE
    @Override
    public void askBatteryTile(String sender, Controller controller) {

        out.println(this.connection.getNickname() + ", choose a tile to remove a battery from:");

        //Stampo la sua board
        //Player player=  controller.getGame().getPlayerByNickname(sender);
        //player.getMyBoard().printPlayerBoard2(controller);

        // Ask the user to select a row and column where to place/take a battery
        int row = askRow();  // Method to ask for row
        int column = askColumn();  // Method to ask for column

        sendMessageTUI(new TileToDeleteFromResponse(this.connection.getNickname(), row, column));
    }


    //ASK_PASSENGER_TILE
    @Override
    public void askPassengerTile(String sender, Controller controller) {

        out.println(sender + ", choose a tile to remove a passenger from:");
        //Stampo la sua board
//        Player player=  controller.getGame().getPlayerByNickname(sender);
//        player.getMyBoard().printPlayerBoard2(controller);

        // Ask the user to select a row and column where to take a passenger
        int row = askRow();  // Method to ask for row
        int column = askColumn();  // Method to ask for column

        sendMessageTUI(new TileToDeleteFromResponse(this.connection.getNickname(), row, column));
    }


    //ASK_KEEP_CARGO
    @Override
    public void askKeepCargo(String sender, int cargo) {
        Scanner in = new Scanner(System.in);
        out.println(sender + ", do you want to keep the cargo: "+cargo+"? (y/n)");
        String input;
        do {
            out.print(">>> ");
            input = in.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        if (input.equals("y")) {
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), true));
        } else
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), false));
    }

    //ASK_CARGO_PLACEMENT
    @Override
    public void askCargoPlacement(String sender, int cargo, Controller controller) {

        out.println(sender + ", you received cargo with value: " + cargo);
        out.println("Please choose a storage tile to place your cargo:");

        //Stampo la sua board
//        Player player=  controller.getGame().getPlayerByNickname(sender);
//        player.getMyBoard().printPlayerBoard2(controller);

        // Ask the user to select a tile (row and column)
        int row = askRow();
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
        Scanner in = new Scanner(System.in);

        do {
            out.print(">>> ");
            input = in.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        if (input.equals("y")) {
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), true));
        } else {
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), false));
        }
    }


    //ASK_USE_BATTERY_DRILL
    @Override
    public void askUseBatteryDrill(String sender) {
        Scanner in = new Scanner(System.in);
        out.println(sender + ", do you want to use a battery to activate the drill? (y/n)");
        String input;
        do {
            out.print(">>> ");
            input = in.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        if (input.equals("y")) {
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), true));
        } else {
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), false));
        }
    }


    //ASK_USE_BATTERY_HEATER
    @Override
    public void askUseBatteryHeater(String sender) {
        Scanner in = new Scanner(System.in);
        out.println(sender + ", do you want to use a battery to activate the heater? (y/n)");
        String input;
        do {
            out.print(">>> ");
            input = in.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        if (input.equals("y")) {
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), true));
        } else {
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), false));
        }
    }



    @Override
    public void askReEnterGame(String nickname) {
        Scanner in = new Scanner(System.in);
        out.println(nickname + ", do you want to re-enter the game? (y/n)");
        String input;
        do {
            out.print(">>> ");
            input = in.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        if (input.equals("y")) {
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), true));
        } else {
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), false));
        }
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
    public void showWinner(String winnerName, double score, List<Player> players) {
        out.println(ColorUI.YELLOW_TEXT + "╔═══════════════════════════════╗" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "║ GAME OVER WE • HAVE A WINNER! ║" + ColorUI.RESET);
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
    public void startBuildPhase(int hourglassTime, int maxFlips, List<Tile> faceDownTiles, List<Player> playerArray) {
        out.println(ColorUI.YELLOW_TEXT + "╔══════════════════════════════╗" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "║ 🚧 BUILD PHASE STARTED!      ║" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "╚══════════════════════════════╝" + ColorUI.RESET);
        out.println("⏳ You have " + hourglassTime + " seconds and up to " + maxFlips + " hourglass flips.");
        out.println("💡 Start building your ship!");
        out.println();
    }

    @Override
    public void updateFaceTileLists(String tileToRemove) {
    }
    @Override
    public void updatePlayerBoardTileGui(String nickname,String tileToAdd, int row, int column){
    }
    @Override
    public void startGuiHourglassTimer(){
        out.println("The hourglass is starting");
    }

    @Override
    public void startFlightPhase(String [] pathArray) {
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
        Scanner in = new Scanner(System.in);
        if (waitForInput) {
            out.println("Press Enter to continue...");
            in.nextLine();
        }
    }

//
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


    public static void waitForMilliseconds(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // reimposta lo stato di interruzione
            System.out.println("Thread interrotto durante l'attesa.");
        }
    }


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
        boolean valid = false;
        Scanner in = new Scanner(System.in);

        // Chiedi la riga finché l'input non è valido
        while (!valid) {
            out.print("Enter row (between 5 and 9): ");
            if (in.hasNextInt()) {
                row = in.nextInt();
                in.nextLine();  // Clear the buffer
                if (row >= 5 && row <= 9) {
                    valid = true;
                } else {
                    out.println("Invalid input. Please enter a row between 5 and 9.");
                }
            } else {
                in.nextLine(); // Clear the invalid input
                out.println("Please enter a valid integer.");
            }
        }
        return row;
    }

    public int askColumn() {
        int col = -1;
        boolean valid = false;
        Scanner in = new Scanner(System.in);

        // Chiedi la colonna finché l'input non è valido
        while (!valid) {
            out.print("Enter column (between 4 and 10): ");
            if (in.hasNextInt()) {
                col = in.nextInt();
                in.nextLine();  // Clear the buffer
                if (col >= 4 && col <= 10) {  // Ora accetta anche 10
                    valid = true;
                } else {
                    out.println("Invalid input. Please enter a column between 4 and 10.");
                }
            } else {
                in.nextLine(); // Clear the invalid input
                out.println("Please enter a valid integer.");
            }
        }
        return col;
    }


    @Override
    public void showGenericMessage(String message) {
        System.out.println(message);
    }

    @Override
    public void askStockIndex(){
        out.println("Enter index of the tile in your stock:");
        int stockIndex = readIntegerNumber();
        sendMessageTUI(new PickTileMessage(connection.getNickname(), false, -1, true, stockIndex));
    }
    @Override
    public void askFaceUpIndex(){
        out.println("Enter index of the face-up tile you want to pick:");
        int faceUpIndex = readIntegerNumber();
        sendMessageTUI(new PickTileMessage(connection.getNickname(), true, faceUpIndex, false, -1));
    }



    //metodo per simulare i tasti
    @Override
    public void simulateBuildingPhaseActions() {
        boolean buildingPhaseActive = true;


        while (buildingPhaseActive) {
            // Stampa le opzioni che il giocatore può scegliere
            out.println("Choose an action:");
            out.println("1. Pick a tile");
            out.println("2. Pick a card");
            out.println("3. Flip hourglass");
            out.println("4. Finished building");

            // Chiedi al giocatore di fare una scelta
            int choice = readIntegerNumber(); // Metodo che legga l'input da console

            switch (choice) {
                case 1:
                    out.println("From where do you want to pick a tile?");
                    out.println("1. Face-down pile");
                    out.println("2. Face-up tiles");
                    out.println("3. Your stock");

                    int subChoice = readIntegerNumber();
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
                case 3:
                    sendMessageTUI(new FlipHourglassMessage(this.connection.getNickname()));
                    break;
                case 4:
                    buildingPhaseActive = false;
                    sendMessageTUI(new FinishedBuildingMessage(this.connection.getNickname()));
                    break;
                default:
                    out.println("Invalid choice. Please select a valid action.");
                    break;
            }
        }


    }

    public void start() {
    }
}

