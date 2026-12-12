package Model;
import Controller.*;
import Message.*;
import Model.Pair;

import java.io.Serializable;
import java.util.List;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Represents a player's personal game board.
 * <p>
 * This class manages the spaceship layout as a 2D grid of tiles, as well as player-specific
 * game elements such as passengers, batteries, reserved tiles, ship construction rules, and
 * attack/defense logic during gameplay.
 */
public class PlayerBoard implements Serializable {

    // Total number of rows in the board grid
    private int numRows;
    // Minimum number of rows required to build a valid ship
    private int minRows;

    // Minimum number of columns required to build a valid ship
    private int numColumns;
    // Total number of columns in the board grid
    private int minColumns;

    // Set of forbidden positions (e.g., used to limit where tiles can be placed)
    private Set<String> posVietate;

    // 2D array that holds the placed tiles, representing the spaceship
    private Tile[][] matrixBoard;

    // Reference to the player who owns this board
    private Player player;

    // Total power contributed by the crew on this board (astronauts and aliens)
    private int passengersPower;

    // Current number of available batteries on the ship
    private int numberBatteries;

    // Array holding up to 2 tiles the player reserved at the beginning
    private Tile[] stockInitialArray;

    //Controller
    private Controller controller;


    /**
     * Creates a new PlayerBoard for the given player.
     * Initializes the board dimensions, tile grid, reserved tiles,
     * and sets up the initial game state for passengers and batteries.
     *
     * @param player the player who owns this board
     * @param controller the main game controller
     */
    public PlayerBoard(Player player, Controller controller) {
        this.numRows = 10;
        this.minRows= 5;
        this.numColumns = 11;
        this.minColumns = 4;
        this.matrixBoard = new Tile[numRows][numColumns];
        this.player = player;
        this.passengersPower = 0;
        this.numberBatteries = 0;
        this.stockInitialArray = new Tile[2];
        this.controller = controller;
        setPosVietate(false);
    }

    /**
     * Updates the controller reference for this board.
     * This may be needed during reconnection or re-initialization.
     *
     * @param controller the new game controller
     */
    public void setController(Controller controller) {
        this.controller = controller;
    }

    /**
     * returns the controller
     * @return controller
     */
    public Controller getController(){
        return this.controller;
    }

    /**
     * @return the total number of rows in the board grid
     */
    public int getNumRows() {
        return numRows;
    }

    /**
     * @return the total number of columns in the board grid
     */
    public int getNumColumns() {
        return numColumns;
    }

    /**
     * Returns the tile placed at the given position in the board.
     *
     * @param row the row index
     * @param column the column index
     * @return the Tile object at that position, or null if empty
     */
    public Tile getMatrixTile(int row, int column) {
        return matrixBoard[row][column];
    }

    /**
     * Sets up the forbidden positions on the board based on the game mode.
     * Some positions are blocked for ship construction to guide players during the learning mode.
     *
     * @param isLearningFlight true if the game is in learning mode, false otherwise
     */
    public void setPosVietate(boolean isLearningFlight){
        if(isLearningFlight){
            posVietate = new HashSet<>(List.of(
                    "5,4", "5,5", "5,6","5,8", "5,9", "5,10", "6,4", "6,5", "6,9",
                    "6,10", "7,4", "7,10", "8,4", "8,10", "9,4", "9,7", "9,10"
            ));
        }else {
            posVietate = new HashSet<>(List.of(
                    "5,4", "5,5", "5,7", "5,9", "5,10", "6,4", "6,10", "9,7"
            ));
        }
    }

    /**
     * Prints a visual representation of the player's board to the system console.
     * - Shows "_" for empty cells
     * - First letter of each tile class for placed tiles
     * - Blank space for forbidden positions
     *
     * Used mainly for debugging or console-based display.
     */
    public void printGameBoard() {
        for (int i = minRows; i < numRows; i++) {
            for (int j = minColumns; j < numColumns; j++) {
                String pos = i + "," + j;

                if (posVietate.contains(pos)) {
                    System.out.print("   ");
                } else if (matrixBoard[i][j] == null) {
                    System.out.print(" _ ");
                } else {
                    System.out.print(" " + matrixBoard[i][j].getClass().getSimpleName().charAt(0) + " ");
                }
            }
            System.out.println();
        }
    }

    /**
     * Builds a string representation of the player’s board and sends it to the given player via the controller.
     * The board is formatted similarly to printGameBoard(), but returned as a message rather than printed.
     *
     * @param recipientNickname the nickname of the player who should receive the board view
     */
    public void printPlayerBoard2( String recipientNickname) {
        StringBuilder shipRepresentation = new StringBuilder();

        for (int i = minRows; i < numRows; i++) {
            for (int j = minColumns; j < numColumns; j++) {
                String pos = i + "," + j;

                if (posVietate.contains(pos)) {
                    shipRepresentation.append("   ");
                } else if (matrixBoard[i][j] == null) {
                    shipRepresentation.append(" _ ");
                } else {
                    shipRepresentation.append(" " + matrixBoard[i][j].getClass().getSimpleName().charAt(0) + " ");
                }
            }
            shipRepresentation.append("\n");
        }

        this.controller.update(new PrintShipMessage(recipientNickname, shipRepresentation.toString()));
    }

    /**
     * Assigns the player that owns this board.
     *
     * @param player the Player object to associate with this board
     */
    public void setPlayer (Player player) {
        this.player = player;
    }


    /**
     * Places a tile on the board at the specified coordinates, if the cell is valid and empty.
     * Also sends a message to the player through the controller if successful or if there's an error.
     *
     * @param tile  the tile to be placed
     * @param row   the row on the board
     * @param col   the column on the board
     */
    public void addTile(Tile tile, int row, int col) {
        tile.setRow(row);
        tile.setCol(col);
        String pos = row + "," + col;
        System.out.println("Method add tile used for tile: " + tile+" in ("+pos+")");
        if (row >= minRows && row < numRows && col >= minColumns && col < numColumns) {
            if (matrixBoard[row][col] == null) {
                if (!posVietate.contains(pos)) {
                    matrixBoard[row][col] = tile;
                    //System.out.println("Tile " + tile + " was set in position: " + row + " and " + col);
                    if(player != null) {
                        controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Tile placed at position: " + pos));
                    }
                }
                else {
                    System.out.println("There's no cell to insert a tile here");
                    controller.update(new GenericConfirmationMessage(player.getNickname(), false,"There's no cell to insert a tile here"));
                }
            } else {
                System.out.println("There's already a tile here");
                controller.update(new GenericConfirmationMessage(player.getNickname(), false,"There's already a tile here"));
            }
        }
    }

    /**
     * Same as {@code addTile}, but does not send any messages through the controller.
     * Only logs the placement or issues to the console. Used internally when messages aren't needed.
     *
     * @param tile  the tile to be placed
     * @param row   the row on the board
     * @param col   the column on the board
     */
    public void addTileSenzaMessaggi(Tile tile, int row, int col) {
        tile.setRow(row);
        tile.setCol(col);
        String pos = row + "," + col;
        System.out.println("Method add tile used for tile: " + tile+" in ("+pos+")");
        if (row >= minRows && row < numRows && col >= minColumns && col < numColumns) {
            if (matrixBoard[row][col] == null) {
                if (!posVietate.contains(pos)) {
                    matrixBoard[row][col] = tile;
                    //System.out.println("Tile " + tile + " was set in position: " + row + " and " + col);
                    if(player != null) {
                        System.out.println("Tile " + tile + " was set in position: " + pos);
                    }
                }
                else {
                    System.out.println("There's no cell to insert a tile here");
                }
            } else {
                System.out.println("There's already a tile here");
            }
        }
    }


    /**
     * Counts the total number of open connectors (non-matching connectors) on the player board.
     * A connector is considered open if it doesn't connect to another tile in the adjacent cell.
     *
     * @return the number of open connectors currently on the board
     */
    public int countOpenConnectors() {
        int openConnectors = 0;
        for (int i = 0; i < numRows; i++) {
            for (int j = 0; j < numColumns; j++) {
                if (matrixBoard[i][j] != null) {
                    Tile currentTile = matrixBoard[i][j];

                    int[] connectors = currentTile.getConnectors();

                    //Sx check
                    if (j == 0 || matrixBoard[i][j - 1] == null) {
                        if (connectors[0] != 0) {
                            openConnectors++;
                        }
                    }
                    // Dx check
                    if (j == numColumns - 1 || matrixBoard[i][j + 1] == null) {
                        if (connectors[2] != 0) {
                            openConnectors++;
                        }
                    }
                    // Up check
                    if (i == 0 || matrixBoard[i - 1][j] == null) {
                        if (connectors[1] != 0) {
                            openConnectors++;
                        }
                    }
                    //Down check
                    if (i == numRows - 1 || matrixBoard[i + 1][j] == null) {
                        if (connectors[3] != 0) {
                            openConnectors++;
                        }
                    }
                }
            }
        }
        return openConnectors;
    }

    /**
     * Checks if all tiles on the board are valid and correctly connected.
     *
     * It verifies:
     * - if connectors between adjacent tiles match
     * - if drills are not blocked by another tile in front of them
     * - if heaters are pointing downward into empty space
     * - if every tile is connected to the central housing unit
     *
     * If a tile is incorrect, it gets removed (unless it's the central unit), and the check restarts.
     *
     * @return true if the board is valid, false otherwise
     */
    public boolean checkBoardConnections() {
        boolean changed;
        do {
            changed = false;

            for (int i = 0; i < numRows; i++) {
                for (int j = 0; j < numColumns; j++) {
                    if (matrixBoard[i][j] == null) continue;

                    Tile currentTile = matrixBoard[i][j];

                    if (j > 0 && matrixBoard[i][j - 1] != null &&
                            !matchesConnectorHor(matrixBoard[i][j - 1], currentTile)) {
                        handleInvalidConnection(i, j - 1, i, j, "on the left");
                        changed = true;
                        break;
                    }

                    if (j < numColumns - 1 && matrixBoard[i][j + 1] != null &&
                            !matchesConnectorHor(currentTile, matrixBoard[i][j + 1])) {
                        handleInvalidConnection(i, j, i, j + 1, "on the right");
                        changed = true;
                        break;
                    }

                    if (i > 0 && matrixBoard[i - 1][j] != null &&
                            !matchesConnectorVer(currentTile, matrixBoard[i - 1][j])) {
                        handleInvalidConnection(i, j, i - 1, j, "above");
                        changed = true;
                        break;
                    }

                    if (i < numRows - 1 && matrixBoard[i + 1][j] != null &&
                            !matchesConnectorVer(matrixBoard[i + 1][j], currentTile)) {
                        handleInvalidConnection(i + 1, j, i, j, "below");
                        changed = true;
                        break;
                    }

                    if (currentTile instanceof Drill) {
                        int[] dir = ((Drill) currentTile).getDirections();
                        if ((dir[0] == 1 && j > 0 && matrixBoard[i][j - 1] != null) ||
                                (dir[1] == 1 && i > 0 && matrixBoard[i - 1][j] != null) ||
                                (dir[2] == 1 && j < numColumns - 1 && matrixBoard[i][j + 1] != null) ||
                                (dir[3] == 1 && i < numRows - 1 && matrixBoard[i + 1][j] != null)) {
                            controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Tile in front of a drill in (" + i + ", " + j + ")"));
                            deleteTile(i, j);
                            changed = true;
                            break;
                        }
                    }

                    if (currentTile instanceof Heater) {
                        int[] dir = ((Heater) currentTile).getDirections();
                        if (dir[3] != 1 || (i < numRows - 1 && matrixBoard[i + 1][j] != null)) {
                            controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Tile in front of a heater in (" + i + ", " + j + ")"));
                            deleteTile(i, j);
                            changed = true;
                            break;
                        }
                    }
                }
                if (changed) break;
            }

            if (!changed) {
                boolean[][] connected = new boolean[numRows][numColumns];
                markConnectedTiles(7, 7, connected);
                for (int i = 0; i < numRows; i++) {
                    for (int j = 0; j < numColumns; j++) {
                        if (matrixBoard[i][j] != null && !connected[i][j] && !(i == 7 && j == 7)) {
                            deleteTile(i, j);
                            changed = true;
                            break;
                        }
                    }
                    if (changed) break;
                }
            }

        } while (changed);

        return true;
    }

    private void handleInvalidConnection(int i1, int j1, int i2, int j2, String direction) {
        int dist1 = Math.abs(i1 - 7) + Math.abs(j1 - 7);
        int dist2 = Math.abs(i2 - 7) + Math.abs(j2 - 7);
        System.out.println("Connection error " + direction + " between (" + i1 + "," + j1 + ") and (" + i2 + "," + j2 + ")");
        controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Connection error " + direction + " between (" + i1 + "," + j1 + ") and (" + i2 + "," + j2 + ")"));
        if (dist1 >= dist2 && !(i1 == 7 && j1 == 7)) {
            deleteTile(i1, j1);
        } else if (!(i2 == 7 && j2 == 7)) {
            deleteTile(i2, j2);
        }
    }


    /**
     * Verifies whether the horizontal connectors between two adjacent tiles match.
     * The method checks the right side of the left tile and the left side of the right tile.
     *
     * @param tileleft the tile on the left
     * @param tileright the tile on the right
     * @return true if the horizontal connectors are compatible
     */
    public boolean matchesConnectorHor(Tile tileleft, Tile tileright) {
        if (tileleft.getConnectors()[2] == tileright.getConnectors()[0] || (tileleft.getConnectors()[2] == 3 && tileright.getConnectors()[0] != 0) ||(tileleft.getConnectors()[2] != 0 && tileright.getConnectors()[0] == 3)) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * Verifies whether the vertical connectors between two adjacent tiles match.
     * The method checks the top side of the bottom tile and the bottom side of the top tile.
     *
     * @param tiledown the tile below
     * @param tileup the tile above
     * @return true if the vertical connectors are compatible
     */
    public boolean matchesConnectorVer(Tile tiledown, Tile tileup) {
        if (tiledown.getConnectors()[1] == tileup.getConnectors()[3] || (tiledown.getConnectors()[1] == 3 && tileup.getConnectors()[3] != 0) || (tiledown.getConnectors()[1] != 0 && tileup.getConnectors()[3] == 3)) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * Recursively marks all tiles that are correctly connected to the central housing unit.
     * Starting from a given tile, this method checks each adjacent tile:
     * - If the connection is valid, it continues the marking.
     * - If the connection is invalid, it deletes the tile immediately.
     *
     * This method is used to identify which tiles are part of a valid network connected to the ship core.
     *
     * @param i the row index of the current tile
     * @param j the column index of the current tile
     * @param connected a matrix tracking which tiles are connected
     * @return the updated connected matrix after the traversal
     */
    private boolean[][] markConnectedTiles(int i, int j, boolean[][] connected) {

        if (i < 0 || i >= numRows || j < 0 || j >= numColumns) return connected;
        if (connected[i][j] || matrixBoard[i][j] == null) return connected;

        connected[i][j] = true;
        Tile current = matrixBoard[i][j];

        if (j > 0 && matrixBoard[i][j - 1] != null) {
            Tile left = matrixBoard[i][j - 1];
            if (matchesConnectorHor(left, current)) {
                markConnectedTiles(i, j - 1, connected);
            } else {
                deleteTile(i, j - 1);
            }
        }

        if (j < numColumns - 1 && matrixBoard[i][j + 1] != null) {
            Tile right = matrixBoard[i][j + 1];
            if (matchesConnectorHor(current, right)) {
                markConnectedTiles(i, j + 1, connected);
            } else {
                deleteTile(i, j + 1);
            }
        }

        if (i > 0 && matrixBoard[i - 1][j] != null) {
            Tile up = matrixBoard[i - 1][j];
            if (matchesConnectorVer(current, up)) {
                markConnectedTiles(i - 1, j, connected);
            } else {
                deleteTile(i - 1, j);
            }
        }

        if (i < numRows - 1 && matrixBoard[i + 1][j] != null) {
            Tile down = matrixBoard[i + 1][j];
            if (matchesConnectorVer(down, current)) {
                markConnectedTiles(i + 1, j, connected);
            } else {
                deleteTile(i + 1, j);
            }
        }

        return connected;
    }


    /**
     * Deletes a tile at the given coordinates, and updates the internal state of the board.
     * This method is called when a tile is either disconnected, invalid, or removed by game events.
     *
     * It also handles side effects like:
     * - removing passengers if it's a HousingUnit or AlienAddOn
     * - reducing battery count if it's a PowerCenter
     * - decreasing player score (except during the learning flight)
     *
     * Finally, it prints the updated board and re-checks all connections.
     *
     * @param row the row index of the tile to delete
     * @param col the column index of the tile to delete
     */
    public void deleteTile(int row, int col) {
        if (matrixBoard[row][col] == null) return;


        //null if the tile is not an AlienAddOn
        AlienColor lostAddOn = matrixBoard[row][col] instanceof AlienAddOn addOn ? addOn.getColor() : null;
        if (matrixBoard[row][col] instanceof HousingUnit) {
            passengersPower = passengersPower - ((HousingUnit) matrixBoard[row][col]).countPassengers();
        }
        if (matrixBoard[row][col] instanceof PowerCenter) {
            numberBatteries = numberBatteries - ((PowerCenter) matrixBoard[row][col]).checkBattery();
        }

        matrixBoard[row][col] = null;
        if (lostAddOn != null) removeAliensWithoutAddOn(row, col, lostAddOn);
        System.out.println("Tile eliminated in (" + row + ", " + col + ")");
        controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Tile eliminated in (" + row + ", " + col + ")"));

        if(!(controller.isLearningFlight() && controller.getGame().getGameState()==GameState.BUILDING)){
            this.player.addScore(-1);
        }
        player.getMyBoard().printPlayerBoard2(player.getNickname());
        checkBoardConnections();
    }

    /**
     * After an AlienAddOn is deleted, removes the aliens of its color from the cabins next to it
     * and decreases the number of passengers.
     * An alien survives if its cabin still touches another AlienAddOn of the same color.
     *
     * @param row the row index of the deleted AlienAddOn
     * @param col the column index of the deleted AlienAddOn
     * @param color the color of the deleted AlienAddOn
     */
    private void removeAliensWithoutAddOn(int row, int col, AlienColor color) {
        int[][] neighbors = {{row, col - 1}, {row, col + 1}, {row - 1, col}, {row + 1, col}};
        for (int[] cell : neighbors) {
            if (cell[0] < 0 || cell[0] >= numRows || cell[1] < 0 || cell[1] >= numColumns) continue;
            if (matrixBoard[cell[0]][cell[1]] instanceof HousingUnit unit && unit.getAlienColor() == color && !unit.checkAlienAddOn().contains(color)) {
                unit.removeAliens();
                passengersPower = passengersPower - 2;
            }
        }
    }


    /**
     * Asynchronously calculates the firepower of this player board.
     * It adds:
     * - +1 or +2 for each Drill (depending on battery usage, handled asynchronously)
     * - +2 for each purple alien in a HousingUnit
     *
     * The result is returned as a future once all drill-related decisions are completed.
     *
     * @param controller the controller managing player interactions
     * @return a CompletableFuture containing the total firepower
     */
    public CompletableFuture<Double> checkFirePowerAsync(Controller controller) {
        CompletableFuture<Double> resultFuture = new CompletableFuture<>();
        double[] power = {0};
        List<Drill> drillsToProcess = new ArrayList<>();

        for (int i = 0; i < this.numRows; i++) {
            for (int j = 0; j < this.numColumns; j++) {
                Tile tile = matrixBoard[i][j];

                if (tile instanceof Drill) {
                    drillsToProcess.add((Drill) tile);
                } else if (tile instanceof HousingUnit && ((HousingUnit) tile).getAlien() != null && ((HousingUnit) tile).getAlienColor() == AlienColor.PURPLE) {
                    power[0] += 2;
                }
            }
        }

        if (drillsToProcess.isEmpty()) {
            resultFuture.complete(power[0]);
        } else {
            processDrillPowerRecursiveAsync(drillsToProcess, controller, 0, power, resultFuture);
        }

        return resultFuture;
    }

    /**
     * Recursively processes the list of Drill tiles to calculate their total power.
     * For each drill, the controller asks whether the player wants to use a battery if needed.
     * Once all drills are processed, the total firepower is returned via the resultFuture.
     *
     * @param drills the list of drills on the board
     * @param controller the controller handling async interactions
     * @param index the current drill being processed
     * @param power an array wrapping the cumulative power (used for mutation inside async chain)
     * @param resultFuture the CompletableFuture that will eventually hold the total power
     */
    private void processDrillPowerRecursiveAsync(List<Drill> drills, Controller controller, int index, double[] power, CompletableFuture<Double> resultFuture) {
        if (index >= drills.size()) {
            resultFuture.complete(power[0]);
            return;
        }

        Drill currentDrill = drills.get(index);
        currentDrill.getPowerAsync(controller).thenAccept(drillPower -> {
            power[0] += drillPower;
            processDrillPowerRecursiveAsync(drills, controller, index + 1, power, resultFuture);
        });
    }

    /**
     * Asynchronously calculates the total movement power available from Heaters and brown aliens.
     * Each Heater might use a battery (if required), so this method waits for all decisions asynchronously.
     * Brown aliens add 2 to the total power. All other tiles contribute 0.
     *
     * The method combines all partial results and returns the total as a CompletableFuture.
     *
     * @param controller the controller managing player input
     * @return a CompletableFuture with the total heater power for this player board
     */
    public CompletableFuture<Double> checkHeaterPowerAsync(Controller controller) {
        List<CompletableFuture<Double>> futures = new ArrayList<>();

        for (int i = 0; i < numRows; i++) {
            for (int j = 0; j < numColumns; j++) {
                Tile tile = matrixBoard[i][j];

                if (tile instanceof Heater) {
                    futures.add(((Heater) tile).getValueAsync(controller));
                } else if (tile instanceof HousingUnit &&
                        ((HousingUnit) tile).getAlien() != null &&
                        ((HousingUnit) tile).getAlienColor() == AlienColor.BROWN) {
                    futures.add(CompletableFuture.completedFuture(2.0));
                } else {
                    futures.add(CompletableFuture.completedFuture(0.0));
                }
            }
        }

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream().mapToDouble(f -> f.join()).sum());
    }

    /**
     * Counts the number of aliens currently present in this player’s ship.
     * Only tiles of type HousingUnit are considered, and only if they contain an alien.
     *
     * @return the number of aliens onboard
     */
    public int getAlienNumber(){
        int alienNumber = 0;
        for (Tile[] row : getMatrixBoard()) {
            for (Tile tile : row) {
                if (tile instanceof HousingUnit unit && unit.hasAlien()) {
                    alienNumber++;
                }
            }
        }
        return alienNumber;
    }

    /**
     * Calculates the total passenger power on the board.
     * This includes astronauts (worth 1 each) and aliens (worth 2).
     *
     * @return the total passenger power currently on the board
     */
    public int checkPassengersPower(){
        int power = 0;
        for (int i = 0; i < this.numRows; i++) {
            for (int j = 0; j < this.numColumns; j ++) {
                if(this.matrixBoard[i][j] instanceof HousingUnit) {
                    power = power + ((HousingUnit) matrixBoard[i][j]).countPassengers();
                } else if (this.matrixBoard[i][j] instanceof CentralHousingUnit) {
                    power = power + ((CentralHousingUnit) matrixBoard[i][j]).countPassengers();
                }
            }
        }
        return power;
    }

    /**
     * Updates the internal passengersPower attribute to match the current state of the board.
     * This is useful after changes like removal or addition of astronauts/aliens.
     */
    public void resetPassengers() {
        this.passengersPower = checkPassengersPower();
    }

    /**
     * Initializes the passengerPower attribute at the beginning of the game.
     * Assumes the central housing unit starts with 2 astronauts, then asks the player
     * what type of passengers to add in each HousingUnit.
     */
    public void setPassengerPower(){
        int number = 2;
        for (int i = 0; i < numRows; i++) {
            for (int j = 0; j < numColumns; j++) {
                Tile tile = matrixBoard[i][j];
                if (tile instanceof HousingUnit) {
                    controller.update(new AskPassengerTypeMessage(this.getPlayer().getNickname(), i, j));
                    number = number +2;
                }
            }
        }
        this.passengersPower = number;
    }

    /**
     * Modifies the number of passengers on the board after a loss (e.g., due to an event).
     * Automatically updates the passengerPower attribute after removal.
     *
     * @param passengerLoss how many passenger points to remove
     * @param controller the controller managing player messages
     */
    public void modifyPassengerPower(int passengerLoss, Controller controller){
        deletePassenger(passengerLoss, controller);
        resetPassengers();
        System.out.println("Passengers power of "+ getPlayer().getNickname() +": " + passengersPower);
        controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Passengers power of "+ getPlayer().getNickname() +": " + passengersPower));
    }

    /**
     * Recursively removes the specified number of passengers (astronauts or aliens).
     * If the player is offline, it selects random housing tiles. If online, asks the player where to remove.
     * Stops when the required number has been removed.
     *
     * @param remaining how many passenger points still need to be removed
     * @param controller the controller managing async interaction
     */
    public void deletePassenger(int remaining,Controller controller){
        if (remaining <= 0) return;

        if(controller.getOfflinePlayers().contains(player)){
            List<Tile> possibleTiles = new ArrayList<>();
            Tile choosenTile= null;
            for (int i = 0; i < numRows; i++) {
                for (int j = 0; j < numColumns; j++) {
                    if (matrixBoard[i][j] instanceof HousingUnit || matrixBoard[i][j] instanceof CentralHousingUnit) {
                        possibleTiles.add(matrixBoard[i][j]);
                    }
                }
            }
            Random random = new Random();
            int randomIndex = random.nextInt(possibleTiles.size());
            choosenTile = possibleTiles.get(randomIndex);
            int row = choosenTile.getRow();
            int col = choosenTile.getCol();
            int removed = tryRemovePassengerAt(row, col);
            if (removed > 0) {
                System.out.println("Passenger removed from " + row + "," + col);
                controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Passenger removed from " + row + "," + col));
                deletePassenger(remaining - removed, controller);
            } else {
                System.out.println("Invalid or empty tile. Asking again...");
                controller.update(new GenericConfirmationMessage(player.getNickname(),true, "Invalid or empty tile. Asking again..."));
                deletePassenger(remaining, controller);
            }
            return; // nobody is there to answer
        }
        controller.askTilePlacementAsync(player.getNickname(), "PASSENGER", new AskPassengerTileMessage(player.getNickname(), controller))
                .thenAccept(tileResponse -> {
                    int row = tileResponse.getRow();
                    int col = tileResponse.getCol();

                    int removed = tryRemovePassengerAt(row, col);
                    if (removed > 0) {
                        System.out.println("Passenger removed from " + row + "," + col);
                        controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Passenger removed from " + row + "," + col));
                        deletePassenger(remaining - removed, controller);
                    } else {
                        System.out.println("Invalid or empty tile. Asking again...");
                        controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Invalid or empty tile. Asking again..."));
                        deletePassenger(remaining, controller);
                    }
                });
    }

    /**
     * Tries to remove a passenger (astronaut or alien) from the given tile.
     * Astronauts remove 1 point, aliens remove 2.
     *
     * @param row the row of the tile
     * @param col the column of the tile
     * @return 1 if an astronaut was removed, 2 if an alien, 0 if none
     */
    public int tryRemovePassengerAt(int row, int col) {
        Tile tile = matrixBoard[row][col];
        if (tile == null) return 0;

        if (tile instanceof HousingUnit) {
            HousingUnit unit = (HousingUnit) tile;
            if (!unit.hasAlien() && unit.removeAstronauts()) return 1;
            if (unit.hasAlien() && unit.removeAliens()) return 2;
        } else if (tile instanceof CentralHousingUnit) {
            if (((CentralHousingUnit) tile).removeAstronauts()) return 1;
        }
        return 0;
    }

    /**
     * Returns the current value of the passengerPower attribute.
     * This represents the total movement and battle power granted by passengers onboard.
     *
     * @return the current passengersPower value
     */
    public int getPassengersPower() {
        return passengersPower;
    }

    /**
     * Finds and returns a list of cabin tiles (HousingUnit or CentralHousingUnit)
     * that are directly connected to at least one other cabin.
     * Used to apply effects (like epidemics) that affect connected living areas.
     *
     * @return list of cabin tiles that are part of connected groups
     */
    public List<Tile> checkCabinConnection() {
        List<Tile> connectedCabins = new ArrayList<>();
        boolean[][] visited = new boolean[numRows][numColumns];

        for (int i = 0; i < numRows; i++) {
            for (int j = 0; j < numColumns; j++) {
                if (!visited[i][j] && (matrixBoard[i][j] instanceof HousingUnit || matrixBoard[i][j] instanceof CentralHousingUnit)) {
                    List<Tile> group = new ArrayList<>();
                    exploreConnectedCabins(i, j, visited, group);
                    if (group.size() > 1) {
                        connectedCabins.addAll(group);
                    }
                }
            }
        }

        return connectedCabins;
    }

    /**
     * Recursively explores all connected cabin tiles (HousingUnit or CentralHousingUnit)
     * starting from the given position, and adds them to a group.
     * It marks visited tiles to avoid infinite recursion.
     *
     * @param i the starting row
     * @param j the starting column
     * @param visited a 2D boolean array tracking which tiles have already been explored
     * @param group a list where all connected cabin tiles are collected
     */
    private void exploreConnectedCabins(int i, int j, boolean[][] visited, List<Tile> group) {
        if (i < 0 || i >= numRows || j < 0 || j >= numColumns) {
            return;
        }
        if (visited[i][j]) {
            return;
        }
        Tile tile = matrixBoard[i][j];
        if (!(tile instanceof HousingUnit || tile instanceof CentralHousingUnit)) {
            return;
        }

        visited[i][j] = true;
        group.add(tile);

        exploreConnectedCabins(i - 1, j, visited, group); // up
        exploreConnectedCabins(i + 1, j, visited, group); // down
        exploreConnectedCabins(i, j - 1, visited, group); // left
        exploreConnectedCabins(i, j + 1, visited, group); // right
    }

    /**
     * Starts the process of adding cargo to the player’s available storage tiles.
     * For each cargo:
     * - If the player is offline: randomly places it or discards it
     * - If online: asks whether to keep it and where to place it
     * If the storage is full, it checks if the cargo can replace a lower-value one.
     *
     * @param load list of cargo values to be processed (typically from planets)
     */
    public void addStorage(List<Integer> load){
        String playerName = getPlayer().getNickname();

        // when the list is empty
        if (load.isEmpty()) {
            System.out.println("All cargo have been processed.");
            return;
        }
        int cargo = load.get(0);  // first cargo to process
        //checking online or offline
        if(controller.getOfflinePlayers().contains(player)){
            System.out.println("Player discarded cargo " + cargo);
            load.remove(0);
            addStorage(load);
            return;
        }else{
            controller.askKeepCargoAsync(playerName, new AskKeepCargoMessage(playerName, cargo))
                    .thenAccept(wantsToKeep -> {
                        if (!wantsToKeep) {
                            System.out.println("Player discarded cargo " + cargo);
                            load.remove(0);
                            addStorage(load);
                            return;
                        }
                        if(controller.getOfflinePlayers().contains(player)){
                            List<Tile> possibleTiles = new ArrayList<>();
                            Tile choosenTile= null;
                            for (int i = 0; i < numRows; i++) {
                                for (int j = 0; j < numColumns; j++) {
                                    if (matrixBoard[i][j] instanceof Storage) {
                                        possibleTiles.add(matrixBoard[i][j]);
                                    }
                                }
                            }
                            Random random = new Random();
                            int randomIndex = random.nextInt(possibleTiles.size());
                            choosenTile = possibleTiles.get(randomIndex);
                            int row = choosenTile.getRow();
                            int col = choosenTile.getCol();
                            Storage storage = (Storage) choosenTile;

                            if (storage.checkCapacity() > 0) {
                                if (storage.addCargo(cargo)) {
                                    System.out.println("Cargo placed in " + row + "," + col);
                                    controller.update(new GenericConfirmationMessage(playerName, false,"Cargo placed in " + row + "," + col));
                                    load.remove(0);
                                    addStorage(load); //starting again with the next cargo
                                    return;
                                }
                            }
                            System.out.println("This storage is full, testing if it's possible to switch with a less valuable cargo...");
                            controller.update(new GenericConfirmationMessage(player.getNickname(),true, "This storage is full, testing if it's possible to switch with a less valuable cargo..."));
                            List<Integer> values = new ArrayList<>(storage.getCargoValues());
                            values.sort(Integer::compareTo);

                            if (!values.isEmpty() && values.get(0) < cargo) {
                                storage.removeCargo(values.get(0));
                                if (storage.addCargo(cargo)) {
                                    System.out.println("Replaced cargo in " + row + "," + col);
                                    controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Replaced cargo in " + row + "," + col));
                                    load.remove(0);
                                    addStorage(load);
                                    return;
                                }
                            }
                            System.out.println("Couldn't place cargo. Asking again...");
                            controller.update(new GenericConfirmationMessage(player.getNickname(),true, "Couldn't place cargo. Asking again..."));
                            addStorage(load);
                        }else{
                            controller.askTilePlacementAsync(playerName, "CARGO", new AskCargoPlacementMessage(playerName, cargo, controller))
                                    .thenAccept(tileResponse -> {
                                        int row = tileResponse.getRow();
                                        int col = tileResponse.getCol();
                                        Tile tile = matrixBoard[row][col];

                                        if (!(tile instanceof Storage)) {
                                            System.out.println("Invalid tile selected. Asking again...");
                                            controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Invalid tile selected. Asking again..."));
                                            addStorage(load);
                                            return;
                                        }

                                        Storage storage = (Storage) tile;

                                        if (storage.checkCapacity() > 0) {
                                            if (storage.addCargo(cargo)) {
                                                System.out.println("Cargo placed in " + row + "," + col);
                                                controller.update(new GenericConfirmationMessage(playerName, false,"Cargo placed in " + row + "," + col));
                                                load.remove(0);
                                                addStorage(load); //starting again with the next cargo
                                                return;
                                            }
                                        }
                                        System.out.println("This storage is full, testing if it's possible to switch with a less valuable cargo...");
                                        controller.update(new GenericConfirmationMessage(player.getNickname(),true, "This storage is full, testing if it's possible to switch with a less valuable cargo..."));
                                        List<Integer> values = new ArrayList<>(storage.getCargoValues());
                                        values.sort(Integer::compareTo);

                                        if (!values.isEmpty() && values.get(0) < cargo) {
                                            storage.removeCargo(values.get(0));
                                            if (storage.addCargo(cargo)) {
                                                System.out.println("Replaced cargo in " + row + "," + col);
                                                controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Replaced cargo in " + row + "," + col));
                                                load.remove(0);
                                                addStorage(load);
                                                return;
                                            }
                                        }
                                        System.out.println("Couldn't place cargo. Asking again...");
                                        controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Couldn't place cargo. Asking again..."));
                                        addStorage(load);
                                    });
                        }
                    });
        }
    }

    /**
     * Tries to remove up to 'n' of the most valuable cargo units from the board.
     * The removal starts from value 4 down to 1, across all storage tiles.
     * If fewer than 'n' cargo are available, returns how many are still missing.
     *
     * @param n number of cargo units to remove
     * @return number of cargo that couldn't be removed (to be replaced by batteries)
     */
    public int removeStorage(int n){
        for (int j = 4; j > 0; j--) {
            for (int row = 0; row < numRows; row++) {
                for (int col = 0; col < numColumns; col++) {
                    Tile tile = matrixBoard[row][col];
                    if (tile instanceof Storage) {
                        for (int i = 0; i < n; i++) {
                            if (((Storage) tile).removeCargo(j)) {
                                n--;
                                if (n == 0) return 0;
                            }
                        }
                    }
                }
            }
        }
        return n;
    }

    /**
     * Checks if the player has at least one shield that protects from a specific direction.
     *
     * @param direction the direction to check (1 = left, 2 = up, 3 = right, 4 = down)
     * @return true if a shield defends from that direction, false otherwise
     */
    private boolean hasShield(int direction) {
        for (int i = 0; i < numRows; i++) {
            for (int j = 0; j < numColumns; j++) {
                Tile tile = matrixBoard[i][j];
                if (tile instanceof Shield) {
                    int[] defence = ((Shield) tile).getDefence();
                    if (defence[direction-1]==1) {
                        return true; //shield found
                    }
                }
            }
        }
        return false;
    }

    /**
     * Checks if a tile is a drill that fires towards a specific direction.
     *
     * @param tile the tile to check, may be null or of any other type
     * @param direction the direction to check (1 = left, 2 = up, 3 = right, 4 = down)
     * @return true if the tile is a drill facing that direction, false otherwise
     */
    private static boolean hasDrillFacing(Tile tile, int direction) {
        return tile instanceof Drill drill && drill.getDirections()[direction - 1] == 1;
    }

    /**
     * Counts the total number of cargo units stored in all storage tiles on the board.
     *
     * @return the number of cargo currently stored
     */
    public int countTotalCargo() {
        int totalCargo = 0;

        for (int i = 0; i < numRows; i++) {
            for (int j = 0; j < numColumns; j++) {
                Tile tile = matrixBoard[i][j];
                if (tile instanceof Storage) {
                    totalCargo += ((Storage) tile).getCargoValues().size();
                }
            }
        }

        return totalCargo;
    }

    /**
     * Handles the effect of a meteor impact on the player’s ship.
     * Based on the meteor's size, direction, and dice roll, it identifies
     * the first tile hit and applies the correct effect:
     *
     * - If the tile is protected by a shield in the given direction and the meteor is small:
     *   - If the player has batteries, they are asked whether to use one to activate the shield.
     *   - If the player refuses or has no batteries, the tile is destroyed.
     * - If no shield is present or the meteor is large, the tile is always destroyed.
     * - After destruction, the ship is re-validated with `checkBoardConnections()`.
     *
     * This logic supports both online and offline players and communicates results via controller messages.
     *
     * @param pair a pair representing the meteor's size and direction (1 = left, 2 = up, 3 = right, 4 = down)
     * @param dice the result of a dice roll, which determines the meteor's trajectory
     * @param controller the controller handling game logic and messaging
     */
    public void shoot(Pair pair, int dice, Controller controller) {
        int size = pair.first;
        int direction = pair.second;
        System.out.println("Dice: " + dice + ", Pair: size " + size + ", direction " + direction);
        controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Dice: " + dice + ", Pair: size " + size + ", direction " + direction));

        int row, col;
        // Starting shooting logic
        if (direction == 1) {
            System.out.println("Hitting ship from left");
            if (dice >= minRows && dice < numRows) {
                row = dice;
                System.out.println("at row " + row);
                for (col = minColumns; col < numColumns; col++) {
                    if (matrixBoard[row][col] != null) {
                        final int finalRow = row;
                        final int finalCol = col;
                        if (size == 1 && hasShield(direction)) {
                            System.out.println("You have a shield in that direction");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), false,"You have a shield in that direction"));
                            if (numberBatteries > 0) {
                                if(controller.getOfflinePlayers().contains(player)){
                                    System.out.println("Player didn't use battery, tile will be hit at " + finalRow + "," + finalCol);
                                    controller.update(new GenericConfirmationMessage(player.getNickname(), false,"You didn't use a battery, tile will be hit at " + finalRow + "," + finalCol));
                                    deleteTile(finalRow, finalCol);
                                    checkBoardConnections();
                                    return;
                                }else{
                                    controller.askUseShieldAsync(player.getNickname(), direction)
                                            .thenAccept(response -> {
                                                if (response) {
                                                    removeBatteries();
                                                    System.out.println("Shield used to block the meteor at " + finalRow + "," + finalCol);
                                                    controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Shield used to block the meteor at " + finalRow + "," + finalCol));
                                                    return;
                                                } else {
                                                    System.out.println("Player didn't use battery, tile will be hit at " + finalRow + "," + finalCol);
                                                    controller.update(new GenericConfirmationMessage(player.getNickname(),false, "You didn't use a battery, tile will be hit at " + finalRow + "," + finalCol));
                                                    deleteTile(finalRow, finalCol);
                                                    checkBoardConnections();
                                                    return;
                                                }
                                            });
                                }
                            } else {
                                System.out.println("No batteries available, tile will be hit at " + finalRow + "," + finalCol);
                                controller.update(new GenericConfirmationMessage(player.getNickname(), false,"No batteries available, tile will be hit at " + finalRow + "," + finalCol));
                                deleteTile(finalRow, finalCol);
                                checkBoardConnections();
                                return;
                            }
                        } else {
                            deleteTile(finalRow, finalCol);
                            checkBoardConnections();
                            return;
                        }
                        return;
                    }
                }
            }
        } else if (direction == 2) {
            if (dice > 3 && dice < 11) {
                col = dice;
                for (row = minRows; row < numRows; row++) {
                    if (matrixBoard[row][col] != null) {
                        final int finalRow = row;
                        final int finalCol = col;
                        if (size == 1 && hasShield(direction)) {
                            System.out.println("You have a shield in that direction");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), false,"You have a shield in that direction"));
                            if (numberBatteries > 0) {
                                if(controller.getOfflinePlayers().contains(player)){
                                    System.out.println("Player didn't use battery, tile will be hit at " + finalRow + "," + finalCol);
                                    controller.update(new GenericConfirmationMessage(player.getNickname(), false,"You didn't use a battery, tile will be hit at " + finalRow + "," + finalCol));
                                    deleteTile(finalRow, finalCol);
                                    checkBoardConnections();
                                    return;
                                }else{
                                    controller.askUseShieldAsync(player.getNickname(), direction)
                                            .thenAccept(response -> {
                                                if (response) {
                                                    removeBatteries();
                                                    System.out.println("Shield used to block the meteor at " + finalRow + "," + finalCol);
                                                    controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Shield used to block the meteor at " + finalRow + "," + finalCol));
                                                    return;
                                                } else {
                                                    System.out.println("Player didn't use battery, tile will be hit at " + finalRow + "," + finalCol);
                                                    controller.update(new GenericConfirmationMessage(player.getNickname(), false, "You didn't use a battery, tile will be hit at " + finalRow + "," + finalCol));
                                                    deleteTile(finalRow, finalCol);
                                                    checkBoardConnections();
                                                    return;
                                                }
                                            });
                                }
                            } else {
                                System.out.println("No batteries available, tile will be hit at " + finalRow + "," + finalCol);
                                controller.update(new GenericConfirmationMessage(player.getNickname(), false,"No batteries available, tile will be hit at " + finalRow + "," + finalCol));
                                deleteTile(finalRow, finalCol);
                                checkBoardConnections();
                                return;
                            }
                        } else {
                            deleteTile(finalRow, finalCol);
                            checkBoardConnections();
                            return;
                        }
                        return;
                    }
                }
            }
        } else if (direction == 3) {
            if (dice > 4 && dice < 10) {
                row = dice;
                for (col = numColumns - 1; col >= minColumns; col--) {
                    if (matrixBoard[row][col] != null) {
                        final int finalRow = row;
                        final int finalCol = col;
                        if (size == 1 && hasShield(direction)) {
                            System.out.println("You have a shield in that direction");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), false,"You have a shield in that direction"));
                            if (numberBatteries > 0) {
                                if(controller.getOfflinePlayers().contains(player)){
                                    System.out.println("Player didn't use battery, tile will be hit at " + finalRow + "," + finalCol);
                                    controller.update(new GenericConfirmationMessage(player.getNickname(), false,"You didn't use a battery, tile will be hit at " + finalRow + "," + finalCol));
                                    deleteTile(finalRow, finalCol);
                                    checkBoardConnections();
                                    return;
                                }else{
                                    controller.askUseShieldAsync(player.getNickname(), direction)
                                            .thenAccept(response -> {
                                                if (response) {
                                                    removeBatteries();
                                                    System.out.println("Shield used to block the meteor at " + finalRow + "," + finalCol);
                                                    controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Shield used to block the meteor at " + finalRow + "," + finalCol));
                                                    return;
                                                } else {
                                                    System.out.println("Player didn't use battery, tile will be hit at " + finalRow + "," + finalCol);
                                                    controller.update(new GenericConfirmationMessage(player.getNickname(),false, "You didn't use a battery, tile will be hit at " + finalRow + "," + finalCol));
                                                    deleteTile(finalRow, finalCol);
                                                    checkBoardConnections();
                                                    return;
                                                }
                                            });
                                }
                            } else {
                                System.out.println("No batteries available, tile will be hit at " + finalRow + "," + finalCol);
                                controller.update(new GenericConfirmationMessage(player.getNickname(), false,"No batteries available, tile will be hit at " + finalRow + "," + finalCol));
                                deleteTile(finalRow, finalCol);
                                checkBoardConnections();
                                return;
                            }
                        } else {
                            deleteTile(finalRow, finalCol);
                            checkBoardConnections();
                            return;
                        }
                        return;
                    }
                }
            }
        } else if (direction == 4) {
            System.out.println("Hitting ship from down");
            if (dice > 3 && dice < 11) {
                col = dice;
                for (row = numRows - 1; row >= minRows; row--) {
                    if (matrixBoard[row][col] != null) {
                        final int finalRow = row;
                        final int finalCol = col;
                        if (size == 1 && hasShield(direction)) {
                            System.out.println("You have a shield in that direction");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), false,"You have a shield in that direction"));
                            if (numberBatteries > 0) {
                                if(controller.getOfflinePlayers().contains(player)){
                                    System.out.println("Player didn't use battery, tile will be hit at " + finalRow + "," + finalCol);
                                    controller.update(new GenericConfirmationMessage(player.getNickname(), false,"You didn't use a battery, tile will be hit at " + finalRow + "," + finalCol));
                                    deleteTile(finalRow, finalCol);
                                    checkBoardConnections();
                                    return;
                                }else{
                                    controller.askUseShieldAsync(player.getNickname(), direction)
                                            .thenAccept(response -> {
                                                if (response) {
                                                    removeBatteries();
                                                    System.out.println("Shield used to block the meteor at " + finalRow + "," + finalCol);
                                                    controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Shield used to block the meteor at " + finalRow + "," + finalCol));
                                                    return;
                                                } else {
                                                    System.out.println("Player didn't use battery, tile will be hit at " + finalRow + "," + finalCol);
                                                    controller.update(new GenericConfirmationMessage(player.getNickname(), false,"You didn't use a battery, tile will be hit at " + finalRow + "," + finalCol));
                                                    deleteTile(finalRow, finalCol);
                                                    checkBoardConnections();
                                                    return;
                                                }
                                            });
                                }
                            } else {
                                System.out.println("No batteries available, tile will be hit at " + finalRow + "," + finalCol);
                                controller.update(new GenericConfirmationMessage(player.getNickname(), false,"No batteries available, tile will be hit at " + finalRow + "," + finalCol));
                                deleteTile(finalRow, finalCol);
                                checkBoardConnections();
                                return;
                            }
                        } else {
                            deleteTile(finalRow, finalCol);
                            checkBoardConnections();
                            return;
                        }
                        return;
                    }
                }
            }
        }

        System.out.println("No tiles shot.");
        controller.update(new GenericConfirmationMessage(player.getNickname(), true,"No tiles shot."));
        return;
    }


    /**
     * Handles the impact of a meteor on the player's ship.
     * Based on the meteor's size, direction, and dice roll, this method determines whether the meteor hits the ship,
     * bounces off, gets blocked by a shield, or is destroyed by a drill.
     *
     * For direction:
     * - 1 means the meteor comes from the left (we scan the row from left to right).
     * - 2 means it comes from the top (we scan the column from top to bottom).
     * - 3 means it comes from the right (we scan the row from right to left).
     * - 4 means it comes from the bottom (we scan the column from bottom to top).
     *
     * For small meteors (size = 1), if there is no exposed connector on the side being hit, the meteor bounces off.
     * If a shield is present and there are batteries, the player can choose to use the shield.
     * If the shield is used, the meteor is blocked. Otherwise, the tile is destroyed.
     *
     * For big meteors (size = 2), the method checks for a Drill tile facing the meteor either in the hit tile
     * or in nearby tiles. If a Drill is correctly placed, it destroys the meteor. If not, the tile is destroyed.
     *
     * This method handles both online and offline players and interacts with the controller
     * to show messages and update the game state accordingly.
     *
     * @param size the size of the meteor (1 for small, 2 for big)
     * @param direction the direction from which the meteor is coming (1 = left, 2 = up, 3 = right, 4 = down)
     * @param dice the dice result that decides the target row or column
     * @param controller the game controller used for communication and updates
     */
    public void meteorShoot(int size, int direction, int dice, Controller controller) {
        int row;
        int col;

        // Check for the left right direction
        if (direction == 1 || direction == 3) {
            if (dice == 1 || dice == 2 || dice == 3 || dice == 4 || dice == 10 || dice == 11 || dice == 12) {
                System.out.println("Ship not hit: the meteor passed outside the ship (row " + dice + ").");
                controller.update(new GenericConfirmationMessage(player.getNickname(), true,"The ship wasn't hit: the meteor passed next to the ship (row " + dice + ")."));
                return;
            }
        }

        // Check for uo down directions
        if (direction == 2 || direction == 4) {
            if (dice == 1 || dice == 2 || dice == 3 || dice == 11 || dice == 12) {
                System.out.println("Ship not hit: the meteor passed outside the ship (col " + dice + ").");
                controller.update(new GenericConfirmationMessage(player.getNickname(),true, "The ship wasn't hit: the meteor passed next to the ship (row " + dice + ")."));
                return;
            }
        }

        Tile tileUp = null;
        Tile tileLow = null;
        if (direction == 1) {
            row = dice;
            //looking for the first tile on the upper row
            if ( row-1 > 4 ){
                for (col = 3; col < numColumns; col++) {
                    if (matrixBoard[row-1][col] != null) {
                        tileUp = matrixBoard[row-1][col];
                        break;
                    }
                }
            }
            //looking for the first tile on the lower row
            if ( row+1 < 10 ){
                for (col = 3; col < numColumns; col++) {
                    if (matrixBoard[row+1][col] != null) {
                        tileLow = matrixBoard[row+1][col];
                        break;
                    }
                }
            }
            for (col = 3; col < numColumns; col++) {
                Tile tile = matrixBoard[row][col];
                if (tile != null) {
                    if (size == 1) {
                        if (tile.getConnectors()[0] == 0) {
                            System.out.println("Ship not hit, the meteor bounces off.");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Ship wasn't hit, the meteor bounces off."));
                            return; // bounces off
                        }
                        if (hasShield(direction) && numberBatteries > 0) {
                            int finalRow = row;
                            int finalCol = col;
                            if(controller.getOfflinePlayers().contains(player)){
                                System.out.println("Player didn't use battery, tile will be hit at " + finalRow + "," + finalCol);
                                controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Player didn't use battery, tile will be hit at " + finalRow + "," + finalCol));
                                deleteTile(finalRow, finalCol);
                                return;
                            }else{
                                controller.askUseShieldAsync(player.getNickname(), direction)
                                        .thenAccept(response -> {
                                            if (response) {
                                                removeBatteries();
                                                System.out.println("Shield used to block the meteor.");
                                                controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Shield used to block the meteor."));
                                            } else {
                                                deleteTile(finalRow, finalCol);
                                                System.out.println("Tile hit at " + finalRow + "," + finalCol);
                                                controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Tile hit at " + finalRow + "," + finalCol));
                                            }
                                        });
                            }
                            return; // goes out to wait for async
                        }
                    } else if (size == 2 && !controller.isLearningFlight() && (tile instanceof Drill || tileUp instanceof Drill || tileLow instanceof Drill)) {
                        if (hasDrillFacing(tile, direction) || hasDrillFacing(tileUp, direction) || hasDrillFacing(tileLow, direction)) {
                            System.out.println("Ship not hit, the cannon destroys the meteor.");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), true, "Ship wasn't hit, the meteor gets hit by a drill."));
                            return;
                        }
                    } else if (size == 2 && controller.isLearningFlight() && (tile instanceof Drill)) {
                        if (((Drill) tile).getDirections()[0] == 1 ) {
                            System.out.println("Ship not hit, the cannon destroys the meteor.");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Ship wasn't hit, the meteor gets hit by a drill."));
                            return;
                        }
                    }
                    deleteTile(row, col);
                    System.out.println("Tile hit at " + row + "," + col);
                    controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Tile hit at " + row + "," + col));
                    break;
                }
            }
        } else if (direction == 2) {
            col = dice;
            for (row = 0; row < numRows; row++) {
                Tile tile = matrixBoard[row][col];
                if (tile != null) {
                    if (size == 1) {
                        if (tile.getConnectors()[1] == 0) {
                            System.out.println("Ship not hit, the meteor bounces off.");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), true, "Ship wasn't hit, the meteor bounces off."));
                            return;
                        }
                        if (hasShield(direction) && numberBatteries > 0) {
                            int finalRow = row;
                            int finalCol = col;
                            if(controller.getOfflinePlayers().contains(player)){
                                System.out.println("Player didn't use battery, tile will be hit at " + finalRow + "," + finalCol);
                                controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Player didn't use battery, tile will be hit at " + finalRow + "," + finalCol));
                                deleteTile(finalRow, finalCol);
                                return;
                            }else{
                                controller.askUseShieldAsync(player.getNickname(), direction)
                                        .thenAccept(response -> {
                                            if (response) {
                                                removeBatteries();
                                                System.out.println("Shield used to block the meteor.");
                                                controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Shield used to block the meteor."));
                                            } else {
                                                deleteTile(finalRow, finalCol);
                                                System.out.println("Tile hit at " + finalRow + "," + finalCol);
                                                controller.update(new GenericConfirmationMessage(player.getNickname(),false, "Tile hit at " + finalRow + "," + finalCol));
                                            }
                                        });
                            }
                            return;
                        }
                    } else if (size == 2 && tile instanceof Drill) {
                        if (((Drill) tile).getDirections()[1] == 1) {
                            System.out.println("Ship not hit, the cannon destroys the meteor.");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Ship wasn't hit, the meteor gets hit by a drill."));
                            return;
                        }
                    }
                    deleteTile(row, col);
                    System.out.println("Tile hit at " + row + "," + col);
                    controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Tile hit at " + row + "," + col));
                    break;
                }
            }
        } else if (direction == 3) {
            row = dice;
            //looking for the first tile on the upper row
            if (4 < row-1){
                for (col = numColumns - 1; col >= 3; col--) {
                    if (matrixBoard[row-1][col] != null) {
                        tileUp = matrixBoard[row-1][col];
                        break;
                    }
                }
            }
            //looking for the first tile on the lower row
            if (row+1 < 10) {
                for (col = numColumns - 1; col >= 3; col--) {
                    if (matrixBoard[row+1][col] != null) {
                        tileLow = matrixBoard[row+1][col];
                        break;
                    }
                }
            }

            for (col = numColumns - 1; col >= 3; col--) {
                Tile tile = matrixBoard[row][col];
                if (tile != null) {
                    if (size == 1) {
                        if (tile.getConnectors()[2] == 0) {
                            System.out.println("Ship not hit, the meteor bounces off.");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Ship wasn't hit, the meteor bounces off."));
                            return;
                        }
                        if (hasShield(direction) && numberBatteries > 0) {
                            int finalRow = row;
                            int finalCol = col;
                            if(controller.getOfflinePlayers().contains(player)){
                                System.out.println("Player didn't use battery, tile will be hit at " + finalRow + "," + finalCol);
                                controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Player didn't use battery, tile will be hit at " + finalRow + "," + finalCol));
                                deleteTile(finalRow, finalCol);
                                return;
                            }else{
                                controller.askUseShieldAsync(player.getNickname(), direction)
                                        .thenAccept(response -> {
                                            if (response) {
                                                removeBatteries();
                                                System.out.println("Shield used to block the meteor.");
                                                controller.update(new GenericConfirmationMessage(player.getNickname(),false, "Shield used to block the meteor."));
                                            } else {
                                                deleteTile(finalRow, finalCol);
                                                System.out.println("Tile hit at " + finalRow + "," + finalCol);
                                                controller.update(new GenericConfirmationMessage(player.getNickname(),false, "Tile hit at " + finalRow + "," + finalCol));
                                            }
                                        });
                            }
                            return;
                        }
                    } else if (size == 2 && !controller.isLearningFlight() &&  (tile instanceof Drill || tileUp instanceof Drill || tileLow instanceof Drill)) {
                        if (hasDrillFacing(tile, direction) || hasDrillFacing(tileUp, direction) || hasDrillFacing(tileLow, direction)) {
                            System.out.println("Ship not hit, the cannon destroys the meteor.");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Ship wasn't hit, the meteor gets hit by a drill."));
                            return;
                        }
                    }else if (size == 2 && controller.isLearningFlight() && (tile instanceof Drill)) {
                        if (((Drill) tile).getDirections()[2] == 1 ) {
                            System.out.println("Ship not hit, the cannon destroys the meteor.");
                            controller.update(new GenericConfirmationMessage(player.getNickname(),true, "Ship wasn't hit, the meteor gets hit by a drill."));
                            return;
                        }
                    }
                    deleteTile(row, col);
                    System.out.println("Tile hit at " + row + "," + col);
                    controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Tile hit at " + row + "," + col));
                    break;
                }
            }
        } else if (direction == 4) { // down
            col = dice;
            //looking for the first tile on the left col
            if (col-1 > 3){
                for (row = numRows - 1; row >= 3; row--) {
                    if (matrixBoard[row][col-1] != null) {
                        tileUp = matrixBoard[row][col-1];
                        break;
                    }
                }
            }
            //looking for the first tile on the right col
            if (col+1 < 11) {
                for (row = numRows - 1; row >= 3; row--) {
                    if (matrixBoard[row][col+1] != null) {
                        tileLow = matrixBoard[row][col+1];
                        break;
                    }
                }
            }
            for (row = numRows - 1; row >= 3; row--) {
                Tile tile = matrixBoard[row][col];
                if (tile != null) {
                    if (size == 1) {
                        if (tile.getConnectors()[3] == 0) {
                            System.out.println("Ship not hit, the meteor bounces off.");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Ship wasn't hit, the meteor bounces off."));
                            return;
                        }
                        if (hasShield(direction) && numberBatteries > 0) {
                            int finalRow = row;
                            int finalCol = col;
                            if(controller.getOfflinePlayers().contains(player)){
                                System.out.println("Player didn't use battery, tile will be hit at " + finalRow + "," + finalCol);
                                controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Player didn't use battery, tile will be hit at " + finalRow + "," + finalCol));
                                deleteTile(finalRow, finalCol);
                                return;
                            }else{
                                controller.askUseShieldAsync(player.getNickname(), direction)
                                        .thenAccept(response -> {
                                            if (response) {
                                                removeBatteries();
                                                System.out.println("Shield used to block the meteor.");
                                                controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Shield used to block the meteor."));
                                            } else {
                                                deleteTile(finalRow, finalCol);
                                                System.out.println("Tile hit at " + finalRow + "," + finalCol);
                                                controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Tile hit at " + finalRow + "," + finalCol));
                                            }
                                        });
                            }
                            return;
                        }
                    } else if (size == 2 && !controller.isLearningFlight() && (tile instanceof Drill || tileUp instanceof Drill || tileLow instanceof Drill)) {
                        if (hasDrillFacing(tile, direction) || hasDrillFacing(tileUp, direction) || hasDrillFacing(tileLow, direction)) {
                            System.out.println("Ship not hit, the cannon destroys the meteor.");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Ship wasn't hit, the meteor gets hit by a drill."));
                            return;
                        }
                    } else if (size == 2 && controller.isLearningFlight() && (tile instanceof Drill)) {
                        if (((Drill) tile).getDirections()[3] == 1 ) {
                            System.out.println("Ship not hit, the cannon destroys the meteor.");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Ship wasn't hit, the meteor gets hit by a drill."));
                            return;
                        }
                    }
                    deleteTile(row, col);
                    System.out.println("Tile hit at " + row + "," + col);
                    controller.update(new GenericConfirmationMessage(player.getNickname(), false, "Tile hit at " + row + "," + col));
                    break;
                }
            }
        }
    }

    /**
     * Returns the array of tiles stored in the player's initial stock.
     * This stock can hold up to two tiles reserved by the player.
     *
     * @return an array containing up to two reserved Tile objects
     */
    public Tile[] getStockInitialArray() {
        return stockInitialArray;
    }

    /**
     * Adds a tile to the player's initial stock if there is available space.
     * The stock can contain a maximum of two tiles.
     *
     * @param tile the tile to add to the stock
     * @return true if the tile was successfully added; false if the stock is full
     */
    public boolean addToStock(Tile tile) {
        if (stockInitialArray[0] == null) {
            stockInitialArray[0] = tile;
            return true;
        } else if (stockInitialArray[1] == null) {
            stockInitialArray[1] = tile;
            return true;
        } else{
            System.out.println("Stock is full");
            controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Stock is full"));
            return false;
        }
    }

    /**
     * Returns the matrix representing the current structure of the player's ship.
     * Each position may contain a tile or be null if empty.
     *
     * @return a 2D array representing the player's board layout
     */
    public Tile[][] getMatrixBoard(){
        return this.matrixBoard;
    }

    /**
     * Returns the player who owns this board.
     *
     * @return the associated Player object
     */
    public Player getPlayer(){
        return this.player;
    }


    /**
     * Returns the total number of batteries currently available on the ship.
     *
     * @return the current battery count
     */
    public int getNumberBatteries() {
        return this.numberBatteries;
    }

    /**
     * Scans the board to count how many batteries are available in total.
     * This method updates the battery count based on PowerCenter tiles.
     */
    public void setNumberBatteries() {
        int number=0;
        for (int i = 0; i < numRows; i++) {
            for (int j = 0; j < numColumns; j++) {
                Tile tile = matrixBoard[i][j];
                if (tile instanceof PowerCenter) {
                    number = number + ((PowerCenter) tile).checkBattery();
                }
            }
        }
        System.out.println("Batteries set: "+number+" batteries");
        this.numberBatteries = number;
    }

    /**
     * Removes a battery from a PowerCenter tile.
     * If the player is offline, a random tile is chosen.
     * If the player is online, they are asked to select a tile interactively.
     * The method ensures batteries are only removed from valid PowerCenters.
     */
    public void removeBatteries() {
        String playerName= getPlayer().getNickname();

        if(this.controller.getOfflinePlayers().contains(player)){
            List<Tile> possibleTiles = new ArrayList<>();
            Tile choosenTile= null;
            for (int i = 0; i < numRows; i++) {
                for (int j = 0; j < numColumns; j++) {
                    if (matrixBoard[i][j] instanceof PowerCenter) {
                        possibleTiles.add(matrixBoard[i][j]);
                    }
                }
            }
            Random random = new Random();
            int randomIndex = random.nextInt(possibleTiles.size());
            choosenTile = possibleTiles.get(randomIndex);
            int row = choosenTile.getRow();
            int col = choosenTile.getCol();
            if (matrixBoard[row][col] instanceof PowerCenter) {
                if (((PowerCenter) matrixBoard[row][col]).removeBattery()) {
                    this.numberBatteries--;
                    System.out.println("Battery removed from tile at " + row + "," + col);
                    controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Battery removed from tile at " + row + "," + col));
                    return;
                } else {
                    removeBatteries(); // Ask again
                }
            }
        }else{
            this.controller.askTilePlacementAsync(playerName, "BATTERY", new AskBatteryTileMessage(playerName))
                    .thenAccept(response -> {
                        int row = response.getRow();
                        int col = response.getCol();

                        if (matrixBoard[row][col] == null) {
                            System.out.println("There is no tile in that position. Try an other position!");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), true,"There is no tile in that position. Try an other position!"));
                            removeBatteries(); // Ask again
                            return;
                        }

                        if (matrixBoard[row][col] instanceof PowerCenter) {
                            if (((PowerCenter) matrixBoard[row][col]).removeBattery()) {
                                this.numberBatteries--;
                                System.out.println("Battery removed from tile at " + row + "," + col);
                                controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Battery removed from tile at " + row + "," + col));
                                return;
                            } else {
                                removeBatteries(); // Ask again
                            }
                        } else {
                            System.out.println("Tile requested isn't a power center");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Tile requested isn't a power center"));
                            removeBatteries(); // Ask again
                        }
                    });
        }
    }

    /**
     * Returns a list of all non-null tiles currently placed on the board.
     * Useful for applying global effects or checking status of the ship.
     *
     * @return a list of all placed Tile objects
     */
    public List<Tile> getAllTiles() {
        List<Tile> tiles = new ArrayList<>();
        for (int i = 0; i < matrixBoard.length; i++) {
            for (int j = 0; j < matrixBoard[0].length; j++) {
                Tile tile = matrixBoard[i][j];
                if (tile != null) {
                    tiles.add(tile);
                }
            }
        }
        return tiles;
    }

    /**
     * Replaces the current matrix of tiles on the board with a new one.
     * Each tile from the given matrix is copied into the same position.
     *
     * @param newMatrix the new matrix of tiles to use for updating the board
     */
    public void updateFromMatrix(Tile[][] newMatrix) {
        for (int r = 0; r < newMatrix.length; r++) {
            for (int c = 0; c < newMatrix[r].length; c++) {
                this.matrixBoard[r][c] = newMatrix[r][c];
            }
        }
    }

}
