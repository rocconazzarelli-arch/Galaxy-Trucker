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

/**
 * Constructs the TUI (Text User Interface) for Galaxy Trucker,
 * using a BlockingQueue for input and managing communication
 * with the game server through a ClientConnection.
 *
 * The TUI class drives user interaction for console-based gameplay,
 * from setup and connection to ship building and flight phase.
 *
 * Implements the {@link View} interface.
 */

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


    /**
     * Constructs a new TUI instance.
     *
     * @param connection the client-server connection handler
     * @param currentShipGrid the player's current ship grid
     * @param inputQueue the input queue used for reading commands
     */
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
     * Assigns the nickname to this client connection and notifies the user.
     *
     * @param new_nickname the new nickname assigned by the server
     */

    @Override
    public void setNicknameConnection(String new_nickname)
    {
        System.out.println("Your nickname in the game is: " + new_nickname + " (if it is not the one you entered, that one was already taken!)");
        this.connection.setNickname(new_nickname);
    }

    /**
     * Reads an integer from the input queue.
     *
     * @return the parsed integer, or -1 if parsing fails
     */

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
                return -1; // or handle it as an error
            }
    }


    /**
     * Reads a trimmed string from the input queue.
     * @return an empty string if the thread is interrupted.
     */

    public  String readStringFromQueue() {
        try {
            return inputQueue.take().trim();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "";
        }
    }


    /**
     * Sends a message to the server through the client connection.
     *
     * @param message the message to be sent
     */

    public void sendMessageTUI(Message message) {
        try {
            this.connection.sendMessageToServer(message);
        } catch (Exception e) {
            System.out.println("Error while sending the message: " + e.getMessage());
        }
    }


    /**
     * Launches the TUI startup screen and triggers the connection setup.
     *
     * @param connectionFactory the factory used to create client connections
     */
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

    /**
     * Updates the client connection used for sending messages.
     * @param connection the new connection instance
     */

    public void setConnection(ClientConnection connection)
    {
        this.connection = connection;
    }

    /**
     * Asks the username
     * @return the string of the nickname of the player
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
     * Prompts the user to enter the game room name.
     * @return the entered game room name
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

    /**
     * Method that notifies the player that he is the first player of
     * the game
     * @param firstPlayer nickname of the player
     */

    @Override
    public void firstPlayerCommunication(String firstPlayer) {

        if (getUsername().equals(firstPlayer)) {
            out.println("You are the first player\n");
        } else {
            out.println("The first player is: " + firstPlayer + "\n");
        }
    }

    /**
     * Method that ask if the first player wants to create a new room
     * for the game
     * @return true if y, false otherwise
     */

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
     *Orchestrates the connection setup: nickname, type, address, port, and game room.
     * @param connectionFactory it instantiate the connection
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
            String input = readStringFromQueue(); // uses the queue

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
     * Asks and verify the address of the server
     *
     * @return the provided address, or localhost if blank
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
     * Prompts the user for the server port number.
     *
     * @param connection the type of connection selected (0 = socket, 1 = RMI)
     * @return the user input or default port if invalid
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
    /**
     * Displays the list of players currently in the lobby.
     *
     * @param users list of usernames currently connected
     */

    @Override
    public void playersLobbyUpdate(List<String> users) {

        out.println("Players in lobby: " + String.join(", ", users));

    }


    /**
     * Asks the player how many participants should be in the game.
     * Sends the response to the server.
     */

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

    /**
     * Asks the player if they want to enable the Learning Flight mode.
     * Sends the result as a message to the server.
     */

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

    /**
     * Asks the player to confirm or correct their nickname.
     * Sends a JoinGameMessage with the nickname to the server.
     */

    @Override
    public void askNicknameControl() {
        boolean firstError = true;
        String input = null;

        out.println("Enter your username:");
        do {
            out.print(">>> ");
            try {
                input = inputQueue.take();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                out.println("Input interrupted. Try again.");
                return;
            }
        } while (input == null || input.trim().isEmpty());

        String username = input.trim();
        TuiPrinter.clearConsole(out);
        sendMessageTUI(new JoinGameMessage(this.connection.getNickname(), username));

    }

    /**
     * Prompts the player to decide what to do with a drawn tile.
     * Offers options like placing, discarding, reserving, or rotating it.
     *
     * @param sender     the player who drew the tile
     * @param tile       the tile identifier
     * @param connectors the tile's connector configuration
     */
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
                String input = readStringFromQueue(); // ✅ Uses the queue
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


    /**
     * Asks the player where to place a tile, requesting a row and column.
     *
     * @param sender     the player placing the tile
     * @param tile       the tile identifier
     * @param connectors the tile's connector configuration
     */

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

    /**
     * Prompts the player to choose which type of passenger to add to a specific tile.
     * Options include astronaut, brown alien, or purple alien.
     *
     * @param sender the player adding the passenger
     * @param row    the row coordinate on the ship grid
     * @param col    the column coordinate on the ship grid
     */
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



    /**
     * Prompts the player to confirm drawing a card during the flight phase.
     *
     * @param sender the player drawing the card
     */

    @Override
    public void askDrawCard(String sender) {
        out.println(sender + ", press y if you want to draw a card.");

        String input;
        do {
            out.print(">>> ");
            input = readStringFromQueue().toLowerCase(); // ✅ reads from the queue
            if (input.equals("y")) {
                break;
            }
            out.println("Invalid input. Please enter 'y'.");
        } while (true);

        sendMessageTUI(new DrawCardMessage(this.connection.getNickname()));
    }

    /**
     * Displays the drawn card to the player during the flight phase.
     *
     * @param sender          the player who drew the card
     * @param cardString      the description of the card
     * @param cardImageString the image path (not used in TUI)
     * @param cardID          the unique card identifier
     */
    @Override
    public void askShowCard(String sender, String cardString, String cardImageString, int cardID){
        out.println("Card drowned: " + cardString);
    }


    /**
     * Asks the player whether they want to retire from the current mission.
     *
     * @param sender the player making the choice
     */
    @Override
    public void askRetire(String sender) {
        out.println(sender + ", do you want to retire? (y/n)");
        String input;

        do {
            out.print(">>> ");
            input = readStringFromQueue().toLowerCase();  // ✅ reads from the queue
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), input.equals("y")));
    }

    /**
     * Asks the player if they want to explore a newly revealed sector.
     *
     * @param sender the player making the choice
     */
    @Override
    public void askExplore(String sender) {
        out.println(sender + ", do you want to explore? (y/n)");
        String input;

        do {
            out.print(">>> ");
            input = readStringFromQueue().toLowerCase();  // ✅ Uses the queue
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), input.equals("y")));
    }

    /**
     * Prompts the player to choose a planet to land on from a list of available planets.
     *
     * @param sender         the player choosing a planet
     * @param availablePlanets list of planet indices
     * @param planetCargo    the cargo available on each planet
     */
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

    /**
     * Prompts the player to select a tile to remove a battery from.
     *
     * @param sender the player performing the action
     */
    @Override
    public void askBatteryTile(String sender) {
        out.println(this.connection.getNickname() + ", choose a tile to remove a battery from:");

        int row = askRow();      // already uses the queue
        int column = askColumn();

        sendMessageTUI(new TileToDeleteFromResponse(this.connection.getNickname(), row, column));
    }


    /**
     * Prompts the player to select a tile to remove a passenger from.
     *
     * @param sender the player performing the action
     */
    @Override
    public void askPassengerTile(String sender) {
        out.println(sender + ", choose a tile to remove a passenger from:");

        int row = askRow();      // already uses the queue
        int column = askColumn();

        sendMessageTUI(new TileToDeleteFromResponse(this.connection.getNickname(), row, column));
    }

    /**
     * Asks the player if they want to keep a given cargo value.
     *
     * @param sender the player deciding
     * @param cargo  the value of the cargo
     */
    @Override
    public void askKeepCargo(String sender, int cargo) {
        out.println(sender + ", do you want to keep the cargo: " + cargo + "? (y/n)");
        String input;

        do {
            out.print(">>> ");
            input = readStringFromQueue().trim().toLowerCase();  // ✅ Uses the queue
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), input.equals("y")));
    }

    /**
     * Prompts the player to place cargo on a storage tile.
     *
     * @param sender the player placing the cargo
     * @param cargo  the cargo value received
     */
    @Override
    public void askCargoPlacement(String sender, int cargo) {
        out.println(sender + ", you received cargo with value: " + cargo);
        out.println("Please choose a storage tile to place your cargo:");

        int row = askRow();     // already uses the queue
        int col = askColumn();

        sendMessageTUI(new TileToDeleteFromResponse(this.connection.getNickname(), row, col));
    }


    /**
     * Asks the player whether to use a battery to activate the shield against a meteor.
     *
     * @param sender    the player deciding
     * @param direction the direction of the incoming meteor
     */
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
            input = readStringFromQueue().trim().toLowerCase(); // ✅ uses the queue
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), input.equals("y")));
    }

    /**
     * Asks the player whether to use a battery to activate the drill.
     *
     * @param sender the player deciding
     */
    @Override
    public void askUseBatteryDrill(String sender) {
        out.println(sender + ", do you want to use a battery to activate the drill? (y/n)");
        String input;

        do {
            out.print(">>> ");
            input = readStringFromQueue().trim().toLowerCase(); // ✅ uses the queue
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), input.equals("y")));
    }


    /**
     * Asks the player whether to use a battery to activate the heater.
     *
     * @param sender the player deciding
     */
    @Override
    public void askUseBatteryHeater(String sender) {
        out.println(sender + ", do you want to use a battery to activate the heater? (y/n)");
        String input;

        do {
            out.print(">>> ");
            input = readStringFromQueue().trim().toLowerCase();  // ✅ Uses the queue
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), input.equals("y")));
    }

    /**
     * Prompts the player with the option to re-enter the game.
     *
     * @param nickname the nickname of the player rejoining
     */
    @Override
    public void askReEnterGame(String nickname) {
        out.println(nickname + ", do you want to re-enter the game? (y/n)");
        String input;

        do {
            out.print(">>> ");
            input = readStringFromQueue().trim().toLowerCase();  // ✅ uses the queue
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), input.equals("y")));
    }

    /**
     * Updates the player positions along the gameboard path.
     * This is used to show each player's current location.
     *
     * @param pathArray the array representing positions of players
     */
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

    /**
     * Displays the final winner of the game along with the score.
     *
     * @param winnerName   the name of the winning player
     * @param score        the score of the winner
     * @param finalScores  the final score map for all players
     */
    @Override
    public void showWinner(String winnerName, double score, Map<String, Double> finalScores) {
        out.println(ColorUI.YELLOW_TEXT + "╔═══════════════════════════════╗" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "║ GAME OVER • WE HAVE A WINNER! ║" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "╚═══════════════════════════════╝" + ColorUI.RESET);
        out.println("🎉 Congratulations " + winnerName + "! 🎉");
        out.println("⭐ Final Score: " + score + " points ⭐");
        out.println();
    }

    /**
     * Starts the build phase with time and flip constraints.
     *
     * @param hourglassTime  total time allowed
     * @param maxFlips       number of allowed hourglass flips
     * @param faceDownTiles  list of face-down tile image paths
     * @param playerArray    nicknames of players in game
     * @param playerColor    current player's color
     */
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

    /**
     * Updates the visual face tile list. (TUI does not handle this.)
     *
     * @param tileToRemove the tile being removed from the face-up list
     */
    @Override
    public void updateFaceTileLists(String tileToRemove) {

    }

    /**
     * Updates a tile on the player board grid. (TUI does not handle this.)
     *
     * @param nickname   the nickname of the player
     * @param tileToAdd  the tile image path
     * @param row        the row where to place the tile
     * @param column     the column where to place the tile
     */
    @Override
    public void updatePlayerBoardTileGui(String nickname,String tileToAdd, int row, int column)
    {
    }

    /**
     * Starts the hourglass timer. Used only to print a message in TUI.
     */
    @Override
    public void startGuiHourglassTimer(){
        out.println("The hourglass is starting");
    }

    /**
     * Starts the flight phase and prints the intro message.
     *
     * @param pathArray       current player path positions
     * @param players         list of players
     * @param matrix          tile matrices per player
     * @param batteries       battery count map
     * @param cargo           cargo count map
     * @param passengers      passenger count map
     * @param aliens          alien count map
     * @param points          points per player
     * @param isLearningFlight whether the flight is in learning mode
     */

    @Override
    public void startFlightPhase(String[] pathArray, List<String> players, Map<String, TileInfo[][]> matrix, Map<String, Integer> batteries, Map<String, Integer> cargo, Map<String, Integer> passengers, Map<String, Integer> aliens, Map<String, Double> points, boolean isLearningFlight) {
        out.println(ColorUI.YELLOW_TEXT + "╔══════════════════════════════╗" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "║ 🚀 FLIGHT PHASE INITIATED!   ║" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "╚══════════════════════════════╝" + ColorUI.RESET);
        out.println("🛰️ Buckle up! Your ship is about to face the galaxy’s challenges!");
        out.println();
    }


    /**
     * Prints an input error message, optionally clearing the line.
     *
     * @param firstError     whether it's the first error
     * @param errorMessage   the message to display
     * @return always returns false for flow control
     */
    public boolean promptInputError(boolean firstError, String errorMessage) {
        out.print(ColorUI.CLEAR_LINE);
        if (!firstError) {
            out.print(ColorUI.CLEAR_LINE);
        }
        out.println(errorMessage);
        return false;
    }

    /**
     * Displays an error message, optionally waits for Enter key.
     *
     * @param message        the error message
     * @param waitForInput   whether to wait for user input
     */
    public void promptError(String message, boolean waitForInput) {
        out.println(ColorUI.RED_TEXT + message + ColorUI.RESET);
        if (waitForInput) {
            out.println("Press Enter to continue...");
            readStringFromQueue();  // ✅ waits for the user to press ENTER
        }
    }


    /**
     * Returns the current player's username.
     *
     * @return the username string
     */
    public String getUsername() {
        return username;
    }

    /**
     * Prompts the player to enter a row coordinate.
     *
     * @return the selected row between 5 and 9
     */
    public int askRow() {
        int row = -1;
        while (true) {
            out.print("Enter row (between 5 and 9): ");
            row = readIntegerNumberFromQueue();
            if (row >= 5 && row <= 9) return row;
            out.println("Invalid input. Please enter a row between 5 and 9.");
        }
    }
    /**
     * Prompts the player to enter a column coordinate.
     *
     * @return the selected column between 4 and 10
     */

    public int askColumn() {
        int col = -1;
        while (true) {
            out.print("Enter column (between 4 and 10): ");
            col = readIntegerNumberFromQueue();
            if (col >= 4 && col <= 10) return col;
            out.println("Invalid input. Please enter a column between 4 and 10.");
        }
    }

    /**
     * Prints a generic confirmation message (placeholder for GUI).
     *
     * @param gui     true if triggered by GUI
     * @param message the message to show
     */

    @Override
    public void genericConfirmation(boolean gui, String message){

    }

    /**
     * Prints a generic error message (placeholder for GUI).
     *
     * @param gui     true if triggered by GUI
     * @param message the error to show
     */
    @Override
    public void genericError(boolean gui, String message){

    }

    /**
     * Asks the user for the index of a tile in their stock.
     */
    @Override
    public void askStockIndex() {
        out.println("Enter index of the tile in your stock:");
        int stockIndex = readIntegerNumberFromQueue();  // ✅ Uses the queue
        sendMessageTUI(new PickTileMessage(connection.getNickname(), false, -1, true, stockIndex));
    }

    /**
     * Asks the user for the index of a face-up tile.
     */
    @Override
    public void askFaceUpIndex() {
        out.println("Enter index of the face-up tile you want to pick:");
        int faceUpIndex = readIntegerNumberFromQueue();  // ✅ Uses the queue
        sendMessageTUI(new PickTileMessage(connection.getNickname(), true, faceUpIndex, false, -1));
    }


    /**
     * Simulates player actions during the building phase.
     *
     * @param isLearningFlight whether the flight is in learning mode
     */
    @Override
    public void simulateBuildingPhaseActions(boolean isLearningFlight) {


            out.println("Choose an action:");
            out.println("1. Pick a tile");
            out.println("2. Pick a card");
            out.println("3. Finished building");
            if(!isLearningFlight){
                out.println("4. Flip hourglass");
            }



            int choice = readIntegerNumberFromQueue();

            switch (choice) {
                case 1:
                    out.println("From where do you want to pick a tile?");
                    out.println("1. Face-down pile");
                    out.println("2. Face-up tiles");
                    out.println("3. Your stock");

                    int subChoice = readIntegerNumberFromQueue();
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


    /**
     * Adds a tile to the face-up pool (not used in TUI).
     *
     * @param tilePath path to the tile image
     */
    @Override
    public void addFaceUpTile(String tilePath) {
    }
/**
 *
 */


}

