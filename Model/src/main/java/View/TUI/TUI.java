//package View.TUI;
//
//import Model.*;
//import View.*;
//
//import java.io.InputStreamReader;
//import java.util.List;
//import java.util.Scanner;
//
//public class TUI implements View {
//
//    //Output stream
//    private final GalaxyTruckersPrintStream out;
//
//    private Scanner in = new Scanner(new InputStreamReader(System.in));
//
//
//    public TUI() {
//        this.in = new Scanner(System.in);
//        this.out = new GalaxyTruckersPrintStream();
//
//    }
//
//    /**
//     * Initializes a new game.
//     * This method performs the necessary setup and preparations for starting a new game.
//     */
//    public void initGame(){}
//
//
//
//    /**
//     * Ends the game and displays the outcome.
//     * This method prints the provided outcome message to the standard output.
//     *
//     * @param esito The outcome message to be displayed.
//     */
//
//    public void endGame(String esito) {
//        System.out.println(ColorUI.YELLOW_TEXT+esito+ColorUI.RESET);
//    }
//
//
//    // Start the TUI and handle connection info
//    public void startView() {
//        String galaxyTruckerLogo =
//                "         ________    ________      ________        __           __  ________  ________\n" +
//                        "        /  _____/   /  _____/    /  _____/\\      /\\  |\\    | /\\ |  ______/ |  ______/\\\n" +
//                        "       | |        /  |___   __ /  |______/  \\    /  \\   |  | /  |___      ___ | |__   /  \\ \\\n" +
//                        "       | |_____  /   ____/ /   / ___ |         |/   ___  \\   /  ___    |__      __/ /   ___\\\n" +
//                        "        \\_____/ /__/       /__/     \\__\\       /__/     \\__/ /__/       |_/     \\___/ /__/\n" +
//                        "\n" +
//                        "          Welcome to Galaxy Trucker – The Space Trucking Board Game Adventure!\n" +
//                        "           Strap in, assemble your ship, dodge space hazards, and deliver cargo!\n";
//
//        out.println(ColorUI.YELLOW_TEXT + galaxyTruckerLogo + ColorUI.RESET);
//        doConnection();
//
//    }
//
//    /**
//     * Asks the username
//     *
//     *
//     */
//    @Override
//    public String askNickname() {
//        boolean firstError = true;
//        String username = null;
//
//        out.println("Enter your username:");
//
//        do {
//            out.print(">>> ");
//
//            if (in.hasNextLine()) {
//                final String currentUsername = in.nextLine();
//
//                if (!Game.isValidNickname(currentUsername) || Game.isNicknameTaken(currentUsername) ) {
//                    firstError = promptInputError(firstError, "Invalid username!");
//                } else {
//                    username = currentUsername;
//                }
//            } else {
//                in.nextLine();
//                firstError = promptInputError(firstError, "Invalid username!");
//            }
//        } while (username == null);
//
//        TuiPrinter.clearConsole((GalaxyTruckersPrintStream) out);
//        return username;
//    }
//
//
//    /**
//     * Asks the connection type
//     */
//    private void doConnection() {
//        boolean validConnection = false;
//        boolean firstError = true;
//        int connection = -1;
//
//        String username = askNickname();
//
//        out.printf("Hi %s!%n", username);
//        out.println("\nEnter the connection type (0 = Sockets or 1 = RMI):");
//
//        do {
//            out.print(">>> ");
//
//            if (in.hasNextInt()) {
//                connection = in.nextInt();
//                in.nextLine();
//
//                if (connection >= 0 && connection <= 1) {
//                    validConnection = true;
//                } else {
//                    firstError = promptInputError(firstError, "Invalid selection!");
//                }
//            } else {
//                in.nextLine();
//                firstError = promptInputError(firstError, "Invalid integer!");
//            }
//        } while (!validConnection);
//
//        TuiPrinter.clearConsole(out);
//
//        if (connection == 0) {
//            out.println("You chose Socket connection\n");
//        } else {
//            out.println("You chose RMI connection\n");
//        }
//
//        String address = askAddress();
//        out.println("\nServer Address: " + address);
//
//        int port = askPort(connection);
//        out.println("\nServer Port: " + port);
//
//        try {
//            createConnection(connection, username, address, port, this);
//        } catch (Exception e) {
//            promptError(e.getMessage(), true);
//        }
//    }
//
//    /**
//     * Asks and verify the address
//     *
//     * @return a verified address
//     */
//    private String askAddress() {
//        String address;
//        boolean firstError = true;
//
//        out.println("Enter the server address (default is \"localhost\"):");
//
//        do {
//            out.print(">>> ");
//
//            if (in.hasNextLine()) {
//                address = in.nextLine();
//
//                if (address.equals("")) {
//                    return "localhost";
//                } else if (ServerAddressValidator.isAddressValid(address)) {
//                    return address;
//                } else {
//                    firstError = promptInputError(firstError, "Invalid address!");
//                }
//            } else {
//                in.nextLine();
//                firstError = promptInputError(firstError, "Invalid address!");
//            }
//        } while (true);
//    }
//
//    /**
//     * Asks and verify the port
//     *
//     * @param connection type to set the default port
//     * @return a verified port
//     */
//    private int askPort(int connection) {
//        boolean firstError = true;
//
//        int defaultPort = (connection == 0 ? 2727 : 7272);
//        out.println("\nEnter the server port (default " + defaultPort + "):");
//        in.reset();
//
//        do {
//            out.print(">>> ");
//
//            if (in.hasNextLine()) {
//                String line = in.nextLine();
//
//                if (line.equals("")) {
//                    return defaultPort;
//                } else {
//                    if (ServerAddressValidator.isPortValid(line)) {
//                        return Integer.parseInt(line);
//                    } else {
//                        firstError = promptInputError(firstError, "Invalid Port!");
//                    }
//                }
//            } else {
//                in.nextLine();
//                firstError = promptInputError(firstError, "Invalid Port!");
//            }
//        } while (true);
//    }
//
//    /**
//     ********************************************************
//     */
//
//    public void firstPlayerCommunication(String username) {
//        if (username.equals(askNickname())) {
//            out.println("You are the first player\n");
//        } else {
//            out.println("The first player is: " + Game.getFirstPlayer() + "\n");
//        }
//    }
//
//
//    @Override
//    public void askPlayersNumber () {
//        int numOfPlayers;           // Default players number
//        do {
//            System.out.print("How many players do you want to play with (between 2 and 4)? ");
//            numOfPlayers = readIntegerNumber();
//        } while (numOfPlayers > Game.MAX_PLAYERS);
//        //clientManager.onUpdatePlayersNumber(numOfPlayers);
//    }
//
//    @Override
//    public void switchToWaitingRoom() {
//        System.out.println("Waiting for other players...");
//    }
//
//    @Override
//    public void switchToGameRoom() {
//        System.out.println("Game started!");
//    }
//
//    @Override
//    public void showLoginResponse (boolean validNickname, boolean connectionEstablished) {
//        if (!connectionEstablished) {
//            System.out.println("For some stuff, it's impossible to establish a connection with the server.");
//            System.exit(-1);
//        } else if (!validNickname) {
//            askNickname();
//        } else {
//            System.out.println("Connection successful.");
//        }
//    }
//
//    @Override
//    public void showGenericMessage (String message) {
//        System.out.println(message);
//    }
//
//    @Override
//    public void showPlayersList(List<String> players) {
//        System.out.println("Player's list: ");
//        for (String nickname : players) {
//            System.out.println(nickname);
//        }
//    }
//
//
//
//
//    /**
//     * Prompts an input error
//     *
//     * @param firstError   {@code true} if it's the first error made
//     * @param errorMessage the error message
//     * @return {@code false} meaning that this isn't the first error
//     */
//    private boolean promptInputError(boolean firstError, String errorMessage){
//        out.print(ColorUI.CLEAR_LINE);
//        if (!firstError) {
//            out.print(ColorUI.CLEAR_LINE);
//        }
//
//        out.println(errorMessage);
//        return false;
//    }
//
//    private int readIntegerNumber () {
//        int number;
//        try {
//            number = Integer.parseInt(in.nextLine());
//        } catch (NumberFormatException ignored) {
//            number = 0;
//        }
//        return number;
//    }
//
//
//
//    /**
//     * Send a lobby join request to the server
//
//    private void sendLobbyJoinRequest(PlayerColor playerColor) {
//        if (!sendRequest(MessageBuilder.buildGetInLobbyMessage(getClientToken(), getUsername(), playerColor, false))) {
//            promptError(SEND_ERROR, true);
//        }
//    }
//
//    public void connectionResponse(ConnectionResponse response) {
//        TuiPrinter.clearConsole(out);
//
//        if (response.getStatus().equals(MessageStatus.ERROR)) {
//            promptError(response.getMessage(), false);
//            out.println();
//            doConnection();
//        } else {
//            out.println("Connected to server with username " + getUsername());
//        }
//    }
//
//    public void loadResponse() {
//        TuiPrinter.clearConsole(out);
//
//        out.println("You joined a loaded game.\nWaiting for other players!");
//    }
//
//    /**
//     * Send a lobby join request to the server
//
//    public void lobbyJoinResponse(Response response) {
//        TuiPrinter.clearConsole(out);
//
//        if (response.getStatus() == MessageStatus.ERROR) {
//            out.println(response.getMessage());
//            out.println();
//            sendUnusedColorsRequest();
//        } else {
//            out.println("You joined the lobby!\n\nWait for the game to start...\n");
//            askVoteMap();
//        }
//    }
//
//
//
//    public void playersLobbyUpdate(List<String> users) {
//        StringBuilder players = new StringBuilder();
//
//        for (String user : users) {
//            players.append(user);
//            players.append(", ");
//        }
//
//        out.println("Players in lobby: " + players.substring(0, players.length() - 2));
//    }
//
//
//    }
//
//
//
//
