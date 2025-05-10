package View.TUI;

import java.rmi.RemoteException;
import java.rmi.NotBoundException;
import java.net.MalformedURLException;

import Message.*;
import Model.*;
import Network.ClientConnection;

import Network.rmi.*;
import Network.*;
import Network.socket.SocketClient;


import View.*;
import Utility.*;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import Controller.*;

import static View.TUI.TuiPrinter.printShipWithSymbols;


public class TUI implements View {

    //Output stream
    private final GalaxyTruckersPrintStream out;
    private Scanner in = new Scanner(System.in);
    private final Controller controller;
    private Tile[][] currentShipGrid;
    private boolean[][] validPositions;
    private String username;
    private String clientToken;
    private ClientConnection connection;

    public TUI(Controller controller, ClientConnection connection) {
        this.in = new Scanner(System.in);
        this.out = new GalaxyTruckersPrintStream();
        this.controller = controller;
        this.connection = connection;
    }

    // ============================================
    // === CONNECTION & LOBBY FLOW ================
    // ============================================


    /**
     * Initializes a new game.
     * This method performs the necessary setup and preparations for starting a new game.
     */


    public void initGame(){}


    private void sendMessageTUI(Message message) {
        try {
            this.connection.sendMessageToServer(message);
        } catch (Exception e) {
            System.out.println("Errore nell'invio del messaggio: " + e.getMessage());
        }
    }


    // Start the TUI and handle connection info
    public void startView() {
        String galaxyTruckerLogo =
                "  ____       _                   _______             _             \n" +
                        " / ___| __ _| | _____ _ __ ___  |__   __|           | |            \n" +
                        "| |  _ / _` | |/ / _ \\ '__/ __|    | | __ _ _ __ __| | ___  _ __  \n" +
                        "| |_| | (_| |   <  __/ |  \\__ \\    | |/ _` | '__/ _` |/ _ \\| '_ \\ \n" +
                        " \\____|\\__,_|_|\\_\\___|_|  |___/    | | (_| | | | (_| | (_) | | | |\n" +
                        "                               |_|\\__,_|_|  \\__,_|\\___/|_| |_|\n";

        out.println(ColorUI.YELLOW_TEXT + galaxyTruckerLogo + ColorUI.RESET);
        out.println("Welcome to Galaxy Trucker – The Space Trucking Adventure!");
        doConnection();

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
            input = in.nextLine();
            if (!Game.isValidNickname(input) || Game.isNicknameTaken(input)) {
                firstError = promptInputError(firstError, "Invalid username!");
                input = null;
            }
        } while (input == null);
        TuiPrinter.clearConsole(out);
        this.username = input; // store username!
        return username;
    }

    public void firstPlayerCommunication(String firstPlayer) {
        if (getUsername().equals(firstPlayer)) {
            out.println("You are the first player\n");
        } else {
            out.println("The first player is: " + firstPlayer + "\n");
        }
    }

    /*
    Create connection!!
     */


    /**
     * Asks the connection type
     */
    public void doConnection() {
        boolean validConnection = false;
        boolean firstError = true;
        int connection = -1;

        String username = askNickname();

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

        if (connection == 0) {
            out.println("You chose Socket connection\n");
        } else {
            out.println("You chose RMI connection\n");
        }

        String address = askAddress();
        out.println("\nServer Address: " + address);

        int port = askPort(connection);
        out.println("\nServer Port: " + port);


        try {
            this.connection = ConnectionFactory.createConnection(connection, username, address, port, this);
            startMessageListener();
        } catch (Exception e) {
            promptError(e.getMessage(), true);
        }

    }

    /**
     * Asks and verify the address
     *
     * @return a verified address
     */
    public String askAddress() {
        String address;
        boolean firstError = true;

        out.println("Enter the server address (default is \"localhost\"):");

        do {
            out.print(">>> ");

            if (in.hasNextLine()) {
                address = in.nextLine();

                if (address.isEmpty()) {
                    return "localhost";
                } else if (ServerAddressValidator.isAddressValid(address)) {
                    return address;
                } else {
                    firstError = promptInputError(firstError, "Invalid address!");
                }
            } else {
                in.nextLine();
                firstError = promptInputError(firstError, "Invalid address!");
            }
        } while (true);
    }

    /**
     * Asks and verify the port
     *
     * @param connection type to set the default port
     * @return a verified port
     */
    public int askPort(int connection) {
        boolean firstError = true;

        int defaultPort = (connection == 0 ? 2727 : 7272);
        out.println("\nEnter the server port (default " + defaultPort + "):");
        in.reset();

        do {
            out.print(">>> ");

            if (in.hasNextLine()) {
                String line = in.nextLine();

                if (line.isEmpty()) {
                    return defaultPort;
                } else {
                    if (ServerAddressValidator.isPortValid(line)) {
                        return Integer.parseInt(line);
                    } else {
                        firstError = promptInputError(firstError, "Invalid Port!");
                    }
                }
            } else {
                in.nextLine();
                firstError = promptInputError(firstError, "Invalid Port!");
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

    public void playersLobbyUpdate(List<String> users) {

        out.println("Players in lobby: " + String.join(", ", users));

    }

    // ============================================
    // === GAME SETUP / BUILDING PHASE ============
    // ============================================


    @Override
    public void askPlayersNumber () {

        int numOfPlayers;           // Default players number
        do {
            System.out.print("How many players do you want to play with (between 2 and 4)? ");
            numOfPlayers = readIntegerNumber();
        }while (numOfPlayers < Game.MIN_PLAYERS || numOfPlayers > Game.MAX_PLAYERS);

         //clientManager.onUpdatePlayersNumber(numOfPlayers);

    }

    @Override
    public void switchToWaitingRoom() {
        TuiPrinter.printWaitingRoom(out);
    }


    @Override
    public void switchToGameRoom() {
        System.out.println("Game started!");
    }


    @Override
    public void showLoginResponse (boolean validNickname, boolean connectionEstablished) {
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

    @Override
    public void askTileDecision(String sender, Tile tile) {

        // Print out the tile information
        out.println(sender + ", you drew the tile: " + tile.getSymbol());  // Assuming Tile has a getSymbol() method or customize as needed.

        out.println("What do you want to do?");
        out.println("1. PLACE");
        out.println("2. DISCARD");
        out.println("3. RESERVE");

        // Ensure the input is an integer and within the expected range (1-3)
        int choice = -1;
        do {
            out.print(">>> ");
            if (in.hasNextInt()) {
                choice = in.nextInt();
                in.nextLine(); // Consume the newline character
            } else {
                in.nextLine(); // Consume the invalid input
                out.println("❌ Invalid input. Please enter 1, 2, or 3.");
            }
        } while (choice < 1 || choice > 3); // Repeats until a valid choice is made

        // Handle the decision based on user input
        TileDecision decision = switch (choice) {
            case 1 -> TileDecision.PLACE;
            case 2 -> TileDecision.DISCARD;
            case 3 -> TileDecision.RESERVE;
            default -> throw new IllegalStateException("Unexpected value: " + choice); // Should never happen
        };


        sendMessageTUI(new AskTileDecisionMessage(connection.getNickname(), tile));
    }


    @Override
    public void askTilePlacement(String sender, Tile tile) {
        out.println(sender + ", you are placing tile: " + tile.getSymbol());

        int row = -1, col = -1;
        boolean valid = false;

        while (!valid) {
            out.print("Enter row: ");
            if (in.hasNextInt()) {
                row = in.nextInt();
                in.nextLine();
            } else {
                in.nextLine();
                out.println("Please enter a valid integer.");
                continue;
            }

            out.print("Enter column: ");
            if (in.hasNextInt()) {
                col = in.nextInt();
                in.nextLine();
            } else {
                in.nextLine();
                out.println("Please enter a valid integer.");
                continue;
            }

            if (row >= 0 && row < currentShipGrid.length &&
                    col >= 0 && col < currentShipGrid[0].length &&
                    validPositions[row][col]) {
                valid = true;
            } else {
                out.println("❌ Invalid position! Try again.");
            }
        }

        sendMessageTUI(new AskTilePlacementMessage(connection.getNickname(), tile));
    }

    public void updateShip(UpdateShipMessage msg) {
        this.currentShipGrid = msg.getShipGrid();
        showModelUpdate();
    }

    @Override
    public void showModelUpdate() {
        printShipWithSymbols(out, currentShipGrid, validPositions);
    }

    // ============================================
    // === FLIGHT PHASE INTERACTIONS ==============
    // ============================================


    @Override
    public void askWhichPlanet(String sender, List<String> availablePlanets) {
        out.println(sender + ", choose a planet:");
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



    public void askBatteryTile(String sender) {
        out.println(sender + ", choose a tile to place or remove a battery:");

        // Show the current ship grid (battery tiles)
        printShipWithSymbols(out, currentShipGrid, validPositions);

        // Ask the user to select a row and column where to place/take a battery
        int row = askRow();  // Method to ask for row
        int column = askColumn();  // Method to ask for column

        Tile selectedTile = currentShipGrid[row][column];

        // Check if the selected tile is a PowerCenter
        int choice = 0;
        if (selectedTile instanceof PowerCenter powerCenterTile) {

            // Ask whether the player wants to place or remove a battery
            out.println("Do you want to place or remove a battery?");
            out.println("1. Place a battery");
            out.println("2. Remove a battery");

            choice = askChoice();

            switch (choice) {
                case 1:
                    if (powerCenterTile.checkBattery() > 0) {
                        // Place a battery on the PowerCenter
                        powerCenterTile.removeBattery();  // Assuming one battery is used each time
                        out.println("Battery placed successfully!");
                    } else {
                        out.println("Failed to place battery: No batteries available on this PowerCenter.");
                    }
                    break;
                case 2:
                    if (powerCenterTile.checkBattery() < powerCenterTile.capacityBattery) {
                        // Add a battery back to the PowerCenter (if space available)
                        powerCenterTile.addBattery();  // Assuming a method to add battery
                        out.println("Battery removed successfully!");
                    } else {
                        out.println("Failed to remove battery: No battery to remove.");
                    }
                    break;
                default:
                    out.println("Invalid choice. Please choose 1 or 2.");
            }
        } else {
            out.println("Selected tile is not a valid PowerCenter tile.");
        }

        sendMessageTUI(new BatteryTileResponse(this.connection.getNickname(), choice));
    }




    public void askPassengerTile(String sender) {
        out.println(sender + ", choose a tile to place or take a passenger from:");

        // Show the current ship grid (passenger tiles)
        printShipWithSymbols(out, currentShipGrid, validPositions);

        // Ask the user to select a row and column where to place/take a passenger
        int row = askRow();  // Method to ask for row
        int column = askColumn();  // Method to ask for column

        Tile selectedTile = currentShipGrid[row][column];

        // Check if the selected tile is a HousingUnit
        int choice = 0;
        if (selectedTile instanceof HousingUnit housingTile) {

            // Ask whether the player wants to place or remove a passenger
            out.println("Do you want to place or remove a passenger?");
            out.println("1. Place a passenger");
            out.println("2. Remove a passenger");

            choice = askChoice();

            switch (choice) {
                case 1:
                    // Ask for passenger type (Astronaut or Alien)
                    out.println("Choose passenger type: ");
                    out.println("1. Astronaut");
                    out.println("2. Alien");

                    int passengerChoice = askChoice();  // Method to ask for passenger type

                    if (passengerChoice == 1) {
                        // Add an astronaut
                        housingTile.addAstronauts();
                        out.println("Astronaut added successfully!");
                    } else if (passengerChoice == 2) {
                        // Add an alien
                        housingTile.addAlien();
                        out.println("Alien added successfully!");
                    } else {
                        out.println("Invalid choice. No passenger added.");
                    }
                    break;
                case 2:
                    if (housingTile.countPassengers() > 0) {
                        // Remove the passenger (either an astronaut or alien)
                        housingTile.removeAstronauts();  // Assume this handles removing a passenger
                        out.println("Passenger removed successfully!");
                    } else {
                        out.println("No passengers to remove.");
                    }
                    break;
                default:
                    out.println("Invalid choice. Please choose 1 or 2.");
            }
        } else {
            out.println("Selected tile is not a valid HousingUnit tile.");
        }

        sendMessageTUI(new PassengerTileResponse(this.connection.getNickname(), choice));
    }



    @Override
    public void askCargoPlacement(String sender, int cargo) {
        out.println(sender + ", you received cargo with value: " + cargo.getValue());

        // Step 1: Ask for the storage tile placement (where to place the cargo).
        out.println("Please choose a storage tile to place your cargo:");

        // Show the current ship grid (storage tiles) to the player
        printShipWithSymbols(out, currentShipGrid, validPositions); // Assuming you have this function

        // Ask the user to select a tile (row and column)
        int row = askRow();
        int col = askColumn();
        // Get the selected tile from the ship grid
        Tile selectedTile = currentShipGrid[row][col];

        // Step 2: Check if the selected tile is a valid StorageTile.
        if (selectedTile.getSymbol().equals("T")) {  // "T" is the symbol for StorageTile
            Storage storageTile = (Storage) selectedTile;

            // Step 3: Check if the StorageTile has capacity to hold more cargo.
            if (storageTile.checkCapacity() <= 0) {
                out.println("Error: The selected storage tile is full.");
                return;  // Tile is full, return without placing the cargo
            }

            // Step 4: Check if the storage can accept the cargo type (especially red cargo).
            if (cargo == 4 && !storageTile.checkRed()) {
                out.println("Error: This storage cannot accept red cargo.");
                return;  // Red cargo cannot be placed here
            }

            // Step 5: Add the cargo to the storage.
            boolean success = Storage.addCargo(cargo);
            if (success) {
                out.println("Cargo placed successfully on the storage tile.");
            } else {
                out.println("Error: Unable to place cargo.");
            }
        } else {
            out.println("Error: The selected tile is not a valid StorageTile.");
        }

        sendMessageTUI(new CargoPlacementResponse(this.connection.getNickname(), row, col));
    }

    @Override
    public void askDrawCard(String sender) {

        out.println(sender + ", do you want to draw a card? (y/n)");
        String input;
        do {
            out.print(">>> ");
            input = in.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        if(input.equals("y"))
        {
            sendMessageTUI(new DrawCardMessage(this.connection.getNickname()));
        }
    }


    @Override
    public void askExplore(String sender) {
        out.println(sender + ", do you want to explore? (y/n)");
        String input;
        do {
            out.print(">>> ");
            input = in.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);


        sendMessageTUI(new ExplorResponse(connection.getNickname(), input));
    }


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
            input = in.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("n")) {
                break;
            }
            out.println("Invalid input. Please enter 'y' or 'n'.");
        } while (true);

        if (input.equals("y"))
        {
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), true));
        }
        else
        {
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), false));
        }
    }


    @Override
    public void askUseBatteryDrill(String sender) {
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

        if (input.equals("y"))
        {
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), true));
        }
        else
        {
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), false));
        }
    }


    @Override
    public void askUseBatteryHeater(String sender) {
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

        if (input.equals("y"))
        {
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), true));
        }
        else
        {
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), false));
        }
    }


    @Override
    public void askPassengerType(String sender) {
        out.println(sender + ", choose the type of passenger to add:");
        out.println("1. Astronaut");
        out.println("2. Brown Alien");
        out.println("3. Purple Alien");

        int choice = -1;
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

        sendMessageTUI(new PassengerTypeResponse(this.connection.getNickname(), choice));
    }


    @Override
    public void askColor(String sender, List<String> availableColors) {
        out.println(sender + ", choose your color:");
        for (int i = 0; i < availableColors.size(); i++) {
            out.println((i + 1) + ". " + availableColors.get(i));
        }

        int choice = -1;
        do {
            out.print(">>> ");
            if (in.hasNextInt()) {
                choice = in.nextInt();
                in.nextLine();
                if (choice >= 1 && choice <= availableColors.size()) {
                    break;
                }
            } else {
                in.nextLine();
            }
            out.println("❌ Invalid input. Please enter a number between 1 and " + availableColors.size() + ".");
        } while (true);

        out.println("✅ You chose: " + availableColors.get(choice - 1));

        sendMessageTUI(new ColorResponseMessage(this.connection.getNickname(), availableColors.get(choice-1)));
    }


    @Override
    public void askReEnterGame(String nickname) {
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

        if (input.equals("y"))
        {
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), true));
        }
        else
        {
            sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), false));
        }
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
    public void showWinner(String winnerName, int score) {
        out.println(ColorUI.YELLOW_TEXT + "╔═══════════════════════════════╗" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "║ 🏆 GAME OVER — WE HAVE A WINNER! ║" + ColorUI.RESET);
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
    public void startBuildPhase(int hourglassTime, int maxFlips) {
        out.println(ColorUI.YELLOW_TEXT + "╔══════════════════════════════╗" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "║ 🚧 BUILD PHASE STARTED!       ║" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "╚══════════════════════════════╝" + ColorUI.RESET);
        out.println("⏳ You have " + hourglassTime + " seconds and up to " + maxFlips + " hourglass flips.");
        out.println("💡 Start building your ship!");
        out.println();
    }

    @Override
    public void startFlightPhase() {
        out.println(ColorUI.YELLOW_TEXT + "╔══════════════════════════════╗" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "║ 🚀 FLIGHT PHASE INITIATED!    ║" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "╚══════════════════════════════╝" + ColorUI.RESET);
        out.println("🛰️ Buckle up! Your ship is about to face the galaxy’s challenges!");
        out.println();
    }


    /**
    @Override
    public void askColumnAndPositions() {
    }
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
        if (!firstError) { out.print(ColorUI.CLEAR_LINE); }
        out.println(errorMessage);
        return false;
    }

    public void promptError(String message, boolean waitForInput) {
        out.println(ColorUI.RED_TEXT + message + ColorUI.RESET);
        if (waitForInput) {
            out.println("Press Enter to continue...");
            in.nextLine();
        }
    }


    public int readIntegerNumber() {
        int number;
        try { number = Integer.parseInt(in.nextLine()); }
        catch (NumberFormatException ignored) { number = 0; }
        return number;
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
    private boolean sendRequest(Message message) {
        try {
            // Send the message to the controller for processing
            controller.handleMessage(message);
            return true;  // Message handled successfully
        } catch (IOException e) {
            // Handle I/O specific errors
            System.err.println("I/O error while sending the request: " + e.getMessage());
        } catch (RemoteException e) {
            // Handle RMI specific errors
            System.err.println("Remote connection error: " + e.getMessage());
        } catch (Exception e) {
            // Handle other types of exceptions
            System.err.println("An error occurred while sending the request: " + e.getMessage());
        }
        return false;  // Return false if any error occurred
    }
    **/

    public int askRow() {
        out.print("Enter the row number (0 to " + (currentShipGrid.length - 1) + "): ");
        int row = -1;
        while (row < 0 || row >= currentShipGrid.length) {
            try {
                row = Integer.parseInt(in.nextLine());
                if (row < 0 || row >= currentShipGrid.length) {
                    out.println("Invalid row. Please enter a value between 0 and " + (currentShipGrid.length - 1) + ".");
                }
            } catch (NumberFormatException e) {
                out.println("Invalid input. Please enter a valid integer for the row.");
            }
        }
        return row;
    }

    public int askColumn() {
        out.print("Enter the column number (0 to " + (currentShipGrid[0].length - 1) + "): ");
        int col = -1;
        while (col < 0 || col >= currentShipGrid[0].length) {
            try {
                col = Integer.parseInt(in.nextLine());
                if (col < 0 || col >= currentShipGrid[0].length) {
                    out.println("Invalid column. Please enter a value between 0 and " + (currentShipGrid[0].length - 1) + ".");
                }
            } catch (NumberFormatException e) {
                out.println("Invalid input. Please enter a valid integer for the column.");
            }
        }
        return col;
    }

    public int askChoice() {
        int choice = -1;
        do {
            out.print(">>> ");  // Prompt for input

            if (in.hasNextInt()) {
                choice = in.nextInt();
                in.nextLine();  // Consume the newline character
                if (choice < 1 || choice > 2) {
                    out.println("Invalid choice. Please choose 1 or 2.");
                }
            } else {
                in.nextLine();  // Consume the invalid input
                out.println("Invalid input. Please enter 1 or 2.");
            }
        } while (choice < 1 || choice > 2);  // Repeat until a valid choice is entered

        return choice;
    }



    @Override
    public void showGenericMessage (String message) {
        System.out.println(message);
    }


    }





