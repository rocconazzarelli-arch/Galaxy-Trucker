package Model;
import Controller.*;
import Message.*;
import Model.Pair;

import java.io.Serializable;
import java.util.List;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

// Classe che rappresenta la plancia personale di un giocatore.
// Gestisce la matrice di tile della nave, passeggeri, batterie, scorte iniziali, costruzione, punteggi, e logiche di difesa e attacco.

public class PlayerBoard implements Serializable {
    // Numero di righe della plancia
    private int numRows;
    private int minRows;

    // Numero di colonne della plancia
    private int numColumns;
    private int minColumns;

    //PosVietate
    private Set<String> posVietate;

    // Matrice che rappresenta la disposizione delle tile del giocatore
    private Tile[][] matrixBoard;

    // Giocatore proprietario della plancia
    private Player player;

    // Potenza totale fornita dai passeggeri (astronauti e alieni)
    private int passengersPower;

    // Numero di batterie attualmente disponibili
    private int numberBatteries;

    // Array di tile riservate inizialmente dal giocatore (massimo 2)
    private Tile[] stockInitialArray;

    //Controller
    private Controller controller;


    // Costruttore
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


    public void setController(Controller controller) {
        this.controller = controller;
    }
    public Controller getController(){
        return this.controller;
    }

    public int getNumRows() {
        return numRows;
    }
    public int getNumColumns() {
        return numColumns;
    }

    public Tile getMatrixTile(int row, int column) {
        return matrixBoard[row][column];
    }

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

        // Invia il messaggio con la rappresentazione della nave al giocatore
        this.controller.update(new PrintShipMessage(recipientNickname, shipRepresentation.toString()));
    }


    public void setPlayer (Player player) {
        this.player = player;
    }


    // Metodo per aggiungere una tessera
    public void addTile(Tile tile, int row, int col) {
        tile.setRow(row);
        tile.setCol(col);
        String pos = row + "," + col;
        System.out.println("Metodo add tile usato per tile: " + tile+"in ("+pos+")");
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

    public void addTileSenzaMessaggi(Tile tile, int row, int col) {
        tile.setRow(row);
        tile.setCol(col);
        String pos = row + "," + col;
        System.out.println("Metodo add tile usato per tile: " + tile+"in ("+pos+")");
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


    // Metodo per contare i connettori aperti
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

    public boolean checkBoardConnections() {
        for (int i = 0; i < numRows; i++) {
            for (int j = 0; j < numColumns; j++) {
                if (matrixBoard[i][j] == null) continue;

                Tile currentTile = matrixBoard[i][j];

                // Connessione sinistra
                if (j > 0 && matrixBoard[i][j - 1] != null &&
                        !matchesConnectorHor(matrixBoard[i][j - 1], currentTile)) {
                    System.out.println("Errore connessione sinistra tra (" + i + "," + (j - 1) + ") e (" + i + "," + j + ")");
                    controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Errore connessione sinistra tra (" + i + "," + (j - 1) + ") e (" + i + "," + j + ")"));
                    if (!(i == 7 && j - 1 == 7)) deleteTile(i, j - 1);
                    if (!(i == 7 && j == 7)) deleteTile(i, j);
                    return checkBoardConnections();
                }

                // Connessione destra
                if (j < numColumns - 1 && matrixBoard[i][j + 1] != null &&
                        !matchesConnectorHor(currentTile, matrixBoard[i][j + 1])) {
                    System.out.println("Errore connessione destra tra (" + i + "," + j + ") e (" + i + "," + (j + 1) + ")");
                    controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Errore connessione destra tra (" + i + "," + j + ") e (" + i + "," + (j + 1) + ")"));
                    if (!(i == 7 && j == 7)) deleteTile(i, j);
                    if (!(i == 7 && j + 1 == 7)) deleteTile(i, j + 1);
                    return checkBoardConnections();
                }

                // Connessione sopra
                if (i > 0 && matrixBoard[i - 1][j] != null &&
                        !matchesConnectorVer(currentTile, matrixBoard[i - 1][j])) {
                    System.out.println("Errore connessione sopra tra (" + i + "," + j + ") e (" + (i - 1) + "," + j + ")");
                    controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Errore connessione sopra tra (" + i + "," + j + ") e (" + (i - 1) + "," + j + ")"));
                    if (!(i == 7 && j == 7)) deleteTile(i, j);
                    if (!(i - 1 == 7 && j == 7)) deleteTile(i - 1, j);
                    return checkBoardConnections();
                }

                // Connessione sotto
                if (i < numRows - 1 && matrixBoard[i + 1][j] != null &&
                        !matchesConnectorVer(matrixBoard[i + 1][j], currentTile)) {
                    System.out.println("Errore connessione sotto tra (" + (i + 1) + "," + j + ") e (" + i + "," + j + ")");
                    controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Errore connessione sotto tra (" + (i + 1) + "," + j + ") e (" + i + "," + j + ")"));
                    if (!(i + 1 == 7 && j == 7)) deleteTile(i + 1, j);
                    if (!(i == 7 && j == 7)) deleteTile(i, j);
                    return checkBoardConnections();
                }

                // Drill
                if (currentTile instanceof Drill) {
                    int[] dir = ((Drill) currentTile).getDirections();
                    if ((dir[0] == 1 && j > 0 && matrixBoard[i][j - 1] != null) ||
                            (dir[1] == 1 && i > 0 && matrixBoard[i - 1][j] != null) ||
                            (dir[2] == 1 && j < numColumns - 1 && matrixBoard[i][j + 1] != null) ||
                            (dir[3] == 1 && i < numRows - 1 && matrixBoard[i + 1][j] != null)) {
                        System.out.println("Tile davanti a un drill in (" + i + ", " + j + ")");
                        controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Tile davanti a un drill in (" + i + ", " + j + ")"));
                        if (!(i == 7 && j == 7)) deleteTile(i, j);
                        return checkBoardConnections();
                    }
                }

                // Heater
                if (currentTile instanceof Heater) {
                    int[] dir = ((Heater) currentTile).getDirections();
                    if (dir[3] != 1 || (i < numRows - 1 && matrixBoard[i + 1][j] != null)) {
                        System.out.println("Errore heater in (" + i + ", " + j + ")");
                        controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Tile davanti a un heater in (" + i + ", " + j + ")"));
                        if (!(i == 7 && j == 7)) deleteTile(i, j);
                        return checkBoardConnections();
                    }
                }
            }
        }

        // Controllo connessioni alla centrale
        boolean[][] connected = new boolean[numRows][numColumns];
        markConnectedTiles(7, 7, connected);

        // Rimuovi solo una tile scollegata alla volta
        for (int i = 0; i < numRows; i++) {
            for (int j = 0; j < numColumns; j++) {
                if (matrixBoard[i][j] != null && !connected[i][j]) {
                    if (i == 7 && j == 7) continue; // non rimuovere la centrale
                    System.out.println("Tile scollegata in (" + i + ", " + j + "), rimossa");
                    controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Tile scollegata in (" + i + ", " + j + "), rimossa"));
                    deleteTile(i, j);
                    return checkBoardConnections();
                }
            }
        }
        return true;
    }

    public boolean matchesConnectorHor(Tile tileleft, Tile tileright) {
        if (tileleft.getConnectors()[2] == tileright.getConnectors()[0] || (tileleft.getConnectors()[2] == 3 && tileright.getConnectors()[0] != 0) ||(tileleft.getConnectors()[2] != 0 && tileright.getConnectors()[0] == 3)) {
            return true;
        } else {
            return false;
        }
    }


    public boolean matchesConnectorVer(Tile tiledown, Tile tileup) {
        if (tiledown.getConnectors()[1] == tileup.getConnectors()[3] || (tiledown.getConnectors()[1] == 3 && tileup.getConnectors()[3] != 0) || (tiledown.getConnectors()[1] != 0 && tileup.getConnectors()[3] == 3)) {
            return true;
        } else {
            return false;
        }
    }


    private boolean[][] markConnectedTiles(int i, int j, boolean[][] connected) {

        if (i < 0 || i >= numRows || j < 0 || j >= numColumns) return connected;
        if (connected[i][j] || matrixBoard[i][j] == null) return connected;

        connected[i][j] = true;
        Tile current = matrixBoard[i][j];

        // sinistra
        if (j > 0 && matrixBoard[i][j - 1] != null) {
            Tile left = matrixBoard[i][j - 1];
            if (matchesConnectorHor(left, current)) {
                markConnectedTiles(i, j - 1, connected);
            } else {
                deleteTile(i, j - 1);
            }
        }

        // destra
        if (j < numColumns - 1 && matrixBoard[i][j + 1] != null) {
            Tile right = matrixBoard[i][j + 1];
            if (matchesConnectorHor(current, right)) {
                markConnectedTiles(i, j + 1, connected);
            } else {
                deleteTile(i, j + 1);
            }
        }

        // sopra
        if (i > 0 && matrixBoard[i - 1][j] != null) {
            Tile up = matrixBoard[i - 1][j];
            if (matchesConnectorVer(current, up)) {
                markConnectedTiles(i - 1, j, connected);
            } else {
                deleteTile(i - 1, j);
            }
        }

        // sotto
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


    // Metodo che elimina una tile quando non è connessa bene
    public void deleteTile(int row, int col) {
        if (matrixBoard[row][col] == null) return;


        //if an AlienAddOn gets deleted then the Alien dies and the number of passengers decreases
        if (matrixBoard[row][col] instanceof AlienAddOn) {
            AlienColor color = ((AlienAddOn) matrixBoard[row][col]).getColor();
            if(matrixBoard[row+1][col] instanceof HousingUnit && ((HousingUnit) matrixBoard[row][col]).getAlienColor()==color ) {
                ((HousingUnit) matrixBoard[row][col]).removeAliens();
                passengersPower= passengersPower-2;
            }
        }
        if (matrixBoard[row][col] instanceof HousingUnit) {
            passengersPower = passengersPower - ((HousingUnit) matrixBoard[row][col]).countPassengers();
        }
        if (matrixBoard[row][col] instanceof PowerCenter) {
            numberBatteries = numberBatteries - ((PowerCenter) matrixBoard[row][col]).checkBattery();
        }

        matrixBoard[row][col] = null;
        System.out.println("Tile eliminated in (" + row + ", " + col + ")");
        controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Tile eliminated in (" + row + ", " + col + ")"));

        if(!(controller.isLearningFlight() && controller.getGame().getGameState()==GameState.BUILDING)){
            this.player.addScore(-1);
        }
        player.getMyBoard().printPlayerBoard2(player.getNickname());
        checkBoardConnections();
    }


    //FIREPOWER:
    //Check the fire power of the playerBoard
    //attenzione a quando bisogna vedere se uno vuole usare le batterie o no e bisogna fare scegliere ai giocatori in ordine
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

    //HEATER:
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
                    // Alieno marrone aggiunge 2
                    futures.add(CompletableFuture.completedFuture(2.0));
                } else {
                    // Altro => aggiunge 0
                    futures.add(CompletableFuture.completedFuture(0.0));
                }
            }
        }

        // Combina tutte le future → quando tutte completate, somma i risultati
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream().mapToDouble(f -> f.join()).sum());
    }

    //ALIENS:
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

    //PASSENGER:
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

    public void resetPassengers() {
        this.passengersPower = checkPassengersPower();
    }

    //At the start of the game (to set the attribute)
    public void setPassengerPower(){
        int number = 2; //la centralHU ha già i due astronauti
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
    //During the game to modify the attribute and the tiles
    public void modifyPassengerPower(int passengerLoss, Controller controller){
        deletePassenger(passengerLoss, controller);
        resetPassengers();
        System.out.println("Passengers power of "+ getPlayer().getNickname() +": " + passengersPower);
        controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Passengers power of "+ getPlayer().getNickname() +": " + passengersPower));
    }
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
                deletePassenger(remaining - removed, controller);  // continua ricorsivamente
            } else {
                System.out.println("Invalid or empty tile. Asking again...");
                controller.update(new GenericConfirmationMessage(player.getNickname(),true, "Invalid or empty tile. Asking again..."));
                deletePassenger(remaining, controller); // riprova
            }
        }
        controller.askTilePlacementAsync(player.getNickname(), "PASSENGER", new AskPassengerTileMessage(player.getNickname(), controller))
                .thenAccept(tileResponse -> {
                    int row = tileResponse.getRow();
                    int col = tileResponse.getCol();

                    int removed = tryRemovePassengerAt(row, col);
                    if (removed > 0) {
                        System.out.println("Passenger removed from " + row + "," + col);
                        controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Passenger removed from " + row + "," + col));
                        deletePassenger(remaining - removed, controller);  // continua ricorsivamente
                    } else {
                        System.out.println("Invalid or empty tile. Asking again...");
                        controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Invalid or empty tile. Asking again..."));
                        deletePassenger(remaining, controller); // riprova
                    }
                });
    }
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
    public int getPassengersPower() {
        return passengersPower;
    }


    //Restituisce la lista di Tile che sono cabine connesse direttamente
    // a cui quindi bisogna togliere un personaggio
    public List<Tile> checkCabinConnection() {
        List<Tile> connectedCabins = new ArrayList<>();
        boolean[][] visited = new boolean[numRows][numColumns];

        for (int i = 0; i < numRows; i++) {
            for (int j = 0; j < numColumns; j++) {
                if (!visited[i][j] && (matrixBoard[i][j] instanceof HousingUnit || matrixBoard[i][j] instanceof CentralHousingUnit)) {
                    List<Tile> group = new ArrayList<>();
                    exploreConnectedCabins(i, j, visited, group);
                    if (group.size() > 1) { // solo se almeno 2 cabine collegate
                        connectedCabins.addAll(group);
                    }
                }
            }
        }

        return connectedCabins;
    }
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
            addStorage(load);  // passa al prossimo
            return;
        }else{
            controller.askKeepCargoAsync(playerName, new AskKeepCargoMessage(playerName, cargo))
                    .thenAccept(wantsToKeep -> {
                        if (!wantsToKeep) {
                            System.out.println("Player discarded cargo " + cargo);
                            load.remove(0);
                            addStorage(load);  // passa al prossimo
                            return;
                        }
                        // Se il player vuole tenere il cargo: chiedi dove piazzarlo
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
                            // Se pieno: valutiamo la sostituzione
                            List<Integer> values = new ArrayList<>(storage.getCargoValues());
                            values.sort(Integer::compareTo);  // ordina valori crescenti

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
                            // Se arrivo qui, qualcosa è andato storto, si riprova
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
                                            addStorage(load);  // Riproponi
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
                                        // Se pieno: valutiamo la sostituzione
                                        List<Integer> values = new ArrayList<>(storage.getCargoValues());
                                        values.sort(Integer::compareTo);  // ordina valori crescenti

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
                                        // Se arrivo qui, qualcosa è andato storto, si riprova
                                        System.out.println("Couldn't place cargo. Asking again...");
                                        controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Couldn't place cargo. Asking again..."));
                                        addStorage(load);
                                    });
                        }
                    });
        }
    }

    //rimuove n cargo più importanti, se il giocatore non ha n cargo,
    // ritorna il numero di cargo che ancora non ha tolto
    // (che verrà sostituito da batterie)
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
        return n; // valore rimanente non rimosso
    }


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

    //SHOOT
    public void shoot(Pair pair, int dice, Controller controller) {
        int size = pair.first;
        int direction = pair.second;
        System.out.println("Dice: " + dice + ", Pair: size " + size + ", direction " + direction);
        controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Dice: " + dice + ", Pair: size " + size + ", direction " + direction));

        int row, col;
        // Iniziamo la logica di sparo in base alla direzione
        if (direction == 1) { // sinistra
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
        } else if (direction == 2) { // su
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
        } else if (direction == 3) { // destra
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
        } else if (direction == 4) { // giù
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


    //Controlla subito se il dado è troppo grande o piccolo e sicuramente non colpirà la nave
    //Poi controlla a seconda della direzione quale sarà la tile colpita e se:
    //size=1 controlla se rimbalza (non ci sono connettori esposti) o se c'è uno scudo
    //size=2 controlla se c'è un cannone in quella tile o, per i colpi da sx e dx, se c'è anche
    // sulle righe sopra e sotto, e per i colpi dal basso, se c'è sulle colonne a sinistra o a destra
    public void meteorShoot(int size, int direction, int dice, Controller controller) {
        int row;
        int col;

        // Controllo per direzione sinistra/destra (usa dice come row)
        if (direction == 1 || direction == 3) {
            if (dice == 1 || dice == 2 || dice == 3 || dice == 4 || dice == 10 || dice == 11 || dice == 12) {
                System.out.println("Nave non colpita: il meteorite ha colpito fuori dalla nave (row " + dice + ").");
                controller.update(new GenericConfirmationMessage(player.getNickname(), true,"The ship wasn't hit: the meteor passed next to the ship (row " + dice + ")."));
                return;  // esce subito
            }
        }

        // Controllo per direzione su/giù (usa dice come col)
        if (direction == 2 || direction == 4) {
            if (dice == 1 || dice == 2 || dice == 3 || dice == 11 || dice == 12) {
                System.out.println("Nave non colpita: il meteorite ha colpito fuori dalla nave (col " + dice + ").");
                controller.update(new GenericConfirmationMessage(player.getNickname(),true, "The ship wasn't hit: the meteor passed next to the ship (row " + dice + ")."));
                return;  // esce subito
            }
        }

        Tile tileUp = null;
        Tile tileLow = null;
        if (direction == 1) { // sinistra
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
                            System.out.println("Nave non colpita, il meteorite rimbalza.");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Ship wasn't hit, the meteor bounces off."));
                            return; // rimbalza
                        }
                        if (hasShield(0) && numberBatteries > 0) {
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
                            return; // esce per aspettare async
                        }
                    } else if (size == 2 && !controller.isLearningFlight() && (tile instanceof Drill || (tileUp != null && tileUp instanceof Drill) || (tileLow != null && tileLow instanceof Drill))) {
                        if (((Drill) tile).getDirections()[0] == 1 || (tileUp != null && ((Drill) tileUp).getDirections()[0] == 1) || (tileLow != null && ((Drill) tileLow).getDirections()[0] == 1)) {
                            System.out.println("Nave non colpita, il meteorite viene distrutto dal cannone.");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), true, "Ship wasn't hit, the meteor gets hit by a drill."));
                            return;
                        }
                    } else if (size == 2 && controller.isLearningFlight() && (tile instanceof Drill)) {
                        if (((Drill) tile).getDirections()[0] == 1 ) {
                            System.out.println("Nave non colpita, il meteorite viene distrutto dal cannone.");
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
        } else if (direction == 2) { // su
            col = dice;
            for (row = 0; row < numRows; row++) {
                Tile tile = matrixBoard[row][col];
                if (tile != null) {
                    if (size == 1) {
                        if (tile.getConnectors()[1] == 0) {
                            System.out.println("Nave non colpita, il meteorite rimbalza.");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), true, "Ship wasn't hit, the meteor bounces off."));
                            return;
                        }
                        if (hasShield(1) && numberBatteries > 0) {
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
                            System.out.println("Nave non colpita, il meteorite viene distrutto dal cannone.");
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
        } else if (direction == 3) { // destra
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
                            System.out.println("Nave non colpita, il meteorite rimbalza.");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Ship wasn't hit, the meteor bounces off."));
                            return;
                        }
                        if (hasShield(2) && numberBatteries > 0) {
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
                    } else if (size == 2 && !controller.isLearningFlight() &&  (tile instanceof Drill || (tileUp != null && tileUp instanceof Drill) || (tileLow != null && tileLow instanceof Drill))) {
                        if (((Drill) tile).getDirections()[2] == 1 || (tileUp != null && ((Drill) tileUp).getDirections()[2] == 1) || (tileLow != null && ((Drill) tileLow).getDirections()[2] == 1)) {
                            System.out.println("Nave non colpita, il meteorite viene distrutto dal cannone.");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Ship wasn't hit, the meteor gets hit by a drill."));
                            return;
                        }
                    }else if (size == 2 && controller.isLearningFlight() && (tile instanceof Drill)) {
                        if (((Drill) tile).getDirections()[2] == 1 ) {
                            System.out.println("Nave non colpita, il meteorite viene distrutto dal cannone.");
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
        } else if (direction == 4) { // giù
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
                            System.out.println("Nave non colpita, il meteorite rimbalza.");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Ship wasn't hit, the meteor bounces off."));
                            return;
                        }
                        if (hasShield(3) && numberBatteries > 0) {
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
                    } else if (size == 2 && !controller.isLearningFlight() && (tile instanceof Drill || (tileUp != null && tileUp instanceof Drill) || (tileLow != null && tileLow instanceof Drill))) {
                        if (((Drill) tile).getDirections()[3] == 1|| (tileUp != null && ((Drill) tileUp).getDirections()[3] == 1) || (tileLow != null && ((Drill) tileLow).getDirections()[3] == 1)) {
                            System.out.println("Nave non colpita, il meteorite viene distrutto dal cannone.");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), true,"Ship wasn't hit, the meteor gets hit by a drill."));
                            return;
                        }
                    } else if (size == 2 && controller.isLearningFlight() && (tile instanceof Drill)) {
                        if (((Drill) tile).getDirections()[3] == 1 ) {
                            System.out.println("Nave non colpita, il meteorite viene distrutto dal cannone.");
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

    public Tile[] getStockInitialArray() {
        return stockInitialArray;
    }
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
    public Tile[][] getMatrixBoard(){
        return this.matrixBoard;
    }
    public Player getPlayer(){
        return this.player;
    }

    //BATTERIES
    public int getNumberBatteries() {
        return this.numberBatteries;
    }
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

    public void updateFromMatrix(Tile[][] newMatrix) {
        for (int r = 0; r < newMatrix.length; r++) {
            for (int c = 0; c < newMatrix[r].length; c++) {
                this.matrixBoard[r][c] = newMatrix[r][c];
            }
        }
    }



}
