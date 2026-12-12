package Simulation;

import Controller.Controller;
import Message.*;
import Model.*;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Four bots build their ships and fly them, without a server, a network or an interface.
 * <p>
 * Nothing of the game is simplified: tiles come from the real face-down pile, ships are checked by
 * {@link PlayerBoard}, cards are drawn from the real deck and played by the {@link Controller}.
 * Only the questions a player would answer on screen are answered here, by {@link BotController}.
 * </p>
 * <pre>
 * mvn -q -DskipTests compile
 * java -cp target/classes Simulation.BotFlight            # prints the story of one game
 * java -cp target/classes Simulation.BotFlight game.json  # and saves every move
 * </pre>
 */
public class BotFlight {

    private static final String[] NAMES = {"Vega", "Rigel", "Altair", "Deneb"};
    /** The four sides of a tile, in the order the model uses: left, up, right, down. */
    private static final int[][] SIDES = {{0, -1}, {-1, 0}, {0, 1}, {1, 0}};
    private static final int WANTED_TILES = 21;

    private final Game game = new Game(0, null, null);
    private final BotController controller = new BotController(game);
    private final Set<String> buildable = new HashSet<>();
    private final List<Map<String, Object>> building = new ArrayList<>();
    private final List<Map<String, Object>> flight = new ArrayList<>();
    private final List<Map<String, Object>> moves = new ArrayList<>();
    private final List<Map<String, Object>> crews = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        PrintStream console = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream())); // the model logs every step
        BotFlight bots = new BotFlight();
        try {
            bots.build();
            bots.fly();
        } finally {
            System.setOut(console);
        }
        bots.tell();
        if (args.length > 0) bots.save(Path.of(args[0]));
    }

    // ---- Building ---------------------------------------------------------------------------------------------------

    private void build() {
        game.setController(controller);
        PlayerBoard empty = new PlayerBoard(null, controller);
        for (int row = 5; row < empty.getNumRows(); row++) {
            for (int col = 4; col < empty.getNumColumns(); col++) {
                empty.addTileSenzaMessaggi(new Pipe(new int[4], row, col, empty, ""), row, col);
                if (empty.getMatrixTile(row, col) != null) buildable.add(row + "," + col);
            }
        }
        for (String name : NAMES) game.newPlayer(name);
        game.initializeGameBoard();
        game.setGameBoard(new RecordedBoard(game.getRockets()));
        game.initializeDeck();
        game.setGameState(GameState.BUILDING);

        Map<Player, Integer> tiles = new HashMap<>();
        for (int turn = 0; game.hasFaceDownTiles() && tiles.values().stream().mapToInt(Integer::intValue).sum() < WANTED_TILES * NAMES.length; turn++) {
            Player player = game.getPlayersList().get(turn % NAMES.length);
            if (tiles.getOrDefault(player, 0) >= WANTED_TILES) continue;
            Tile tile = game.drawTileFromFaceDown();
            if (tile instanceof AlienAddOn) continue; // these bots fly with a human crew only
            if (place(player, tile)) tiles.merge(player, 1, Integer::sum);
            else game.addToFaceUp(tile);
        }
        for (Player player : game.getPlayersList()) {
            player.setHasCompletedAssembly(true);
            controller.preparePlayerForGame(player);
            crews.add(new TreeMap<>(Map.of("name", player.getNickname(), "color", player.getColor(),
                    "start", player.getMyRocket().getBoardLocation(), "tiles", player.getMyBoard().getAllTiles().size())));
        }
    }

    /** Tries the tile in every free cell and rotation and keeps the best one, if it is good enough. */
    private boolean place(Player player, Tile tile) {
        PlayerBoard board = player.getMyBoard();
        double best = 0.0;
        int[] chosen = null;
        for (int rotation = 0; rotation < 4; rotation++) {
            for (String cell : buildable) {
                int row = Integer.parseInt(cell.split(",")[0]), col = Integer.parseInt(cell.split(",")[1]);
                double value = value(board, tile, row, col);
                if (value > best) {
                    best = value;
                    chosen = new int[]{row, col, rotation};
                }
            }
            tile.rotate();
        }
        if (chosen == null) return false;
        for (int i = 0; i < chosen[2]; i++) tile.rotate();
        tile.setPlayerBoard(board);
        board.addTileSenzaMessaggi(tile, chosen[0], chosen[1]);
        building.add(describe(player, tile));
        return true;
    }

    /** How good a position is: joined to the ship, few open connectors, engines low, cannons high, symmetric. */
    private double value(PlayerBoard board, Tile tile, int row, int col) {
        if (board.getMatrixTile(row, col) != null) return -1;
        int joined = 0, open = 0;
        for (int side = 0; side < 4; side++) {
            Tile other = at(board, row + SIDES[side][0], col + SIDES[side][1]);
            int mine = tile.getConnectors()[side];
            if (other == null) {
                if (mine != 0) open++;
                continue;
            }
            boolean fits = side == 0 ? board.matchesConnectorHor(other, tile) : side == 2 ? board.matchesConnectorHor(tile, other)
                    : side == 1 ? board.matchesConnectorVer(tile, other) : board.matchesConnectorVer(other, tile);
            if (!fits || looksAt(other, (side + 2) % 4) || looksAt(tile, side)) return -1;
            if (mine != 0) joined++;
        }
        if (joined == 0) return -1;
        if (tile instanceof Heater && !looksAt(tile, 3)) return -1; // engines must point backwards
        long same = board.getAllTiles().stream().filter(t -> t.getClass() == tile.getClass()).count();
        double value = 2.4 * joined - 0.6 * open - 0.15 * Math.abs(col - 7) - 0.1 * Math.abs(row - 7);
        if (at(board, row, 14 - col) != null) value += 1.2;
        if (tile instanceof Heater) value += 2.5 - 0.8 * same + 0.8 * (row - 7);
        if (tile instanceof Drill) value += (looksAt(tile, 1) ? 2.0 : -1.5) - 0.8 * same + 0.8 * (7 - row);
        if (tile instanceof Shield || tile instanceof PowerCenter) value += 1.6 - 1.2 * same;
        if (tile instanceof HousingUnit || tile instanceof Storage) value += 1.8 - 0.7 * same;
        return value;
    }

    private static Tile at(PlayerBoard board, int row, int col) {
        return row < 0 || col < 0 || row >= board.getNumRows() || col >= board.getNumColumns() ? null : board.getMatrixTile(row, col);
    }

    /** True if the tile is a cannon or an engine whose open end is on that side: the cell there must stay empty. */
    private static boolean looksAt(Tile tile, int side) {
        return tile instanceof Drill drill && drill.getDirections()[side] == 1 || tile instanceof Heater heater && heater.getDirections()[side] == 1;
    }

    private static Map<String, Object> describe(Player player, Tile tile) {
        Map<String, Object> entry = new TreeMap<>();
        entry.put("name", player.getNickname());
        entry.put("kind", tile.getClass().getSimpleName());
        entry.put("row", tile.getRow());
        entry.put("col", tile.getCol());
        entry.put("connectors", Arrays.stream(tile.getConnectors()).boxed().toList());
        int[] sides = tile instanceof Drill drill ? drill.getDirections() : tile instanceof Heater heater ? heater.getDirections()
                : tile instanceof Shield shield ? shield.getDefence() : new int[4];
        entry.put("sides", Arrays.stream(sides).boxed().toList());
        entry.put("size", tile instanceof Drill drill ? drill.getDrillType() : tile instanceof Heater heater ? heater.getHeaterType()
                : tile instanceof PowerCenter power ? power.capacityBattery : tile instanceof Storage storage ? storage.checkCapacity() : 0);
        return entry;
    }

    // ---- Flying -----------------------------------------------------------------------------------------------------

    private void fly() throws Exception {
        game.setGameState(GameState.FLIGHT);
        game.getDeck().initializeGameDeck();
        controller.startNextAdventureCard();
        while (game.getGameState() == GameState.FLIGHT) {
            Map<String, Set<String>> before = ships();
            Map<String, Double> credits = credits();
            Card card = game.getDeck().getGameDeck().get(0);
            moves.clear();
            controller.onMessageReceived(new DrawCardMessage(controller.leader), null); // the same message a client sends
            if (game.getDeck().getGameDeck().isEmpty()) break; // the last card only ends the flight

            Map<String, Object> entry = new TreeMap<>();
            entry.put("card", card.getClass().getSimpleName());
            entry.put("level", card.getLevel());
            entry.put("moves", new ArrayList<>(moves));
            List<Map<String, Object>> lost = new ArrayList<>();
            Map<String, Set<String>> after = ships();
            before.forEach((name, cells) -> cells.stream().filter(cell -> !after.get(name).contains(cell)).sorted()
                    .forEach(cell -> lost.add(new TreeMap<>(Map.of("name", name, "row", Integer.parseInt(cell.split(",")[0]), "col", Integer.parseInt(cell.split(",")[1]))))));
            entry.put("lost", lost);
            entry.put("credits", credits().entrySet().stream().filter(e -> !e.getValue().equals(credits.get(e.getKey())))
                    .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue() - credits.get(e.getKey()), (a, b) -> a, TreeMap::new)));
            entry.put("order", game.getRockets().stream().map(r -> r.getRocketPlayer().getNickname()).toList());
            flight.add(entry);
        }
    }

    private Map<String, Set<String>> ships() {
        Map<String, Set<String>> ships = new LinkedHashMap<>();
        for (Player player : game.getPlayersList()) {
            ships.put(player.getNickname(), player.getMyBoard().getAllTiles().stream().map(t -> t.getRow() + "," + t.getCol()).collect(Collectors.toSet()));
        }
        return ships;
    }

    private Map<String, Double> credits() {
        return game.getPlayersList().stream().collect(Collectors.toMap(Player::getNickname, Player::getScore, (a, b) -> a, LinkedHashMap::new));
    }

    /** The shared board, which also writes down who moved and by how much. */
    private class RecordedBoard extends Gameboard {
        RecordedBoard(List<Rocket> rockets) {
            super(false, rockets, controller);
        }

        @Override
        public void movePlayer(Rocket rocket, double steps) {
            int from = rocket.getBoardLocation();
            super.movePlayer(rocket, steps);
            moves.add(new TreeMap<>(Map.of("name", rocket.getRocketPlayer().getNickname(), "steps", (int) Math.floor(steps), "from", from, "to", rocket.getBoardLocation())));
        }
    }

    // ---- Answers ----------------------------------------------------------------------------------------------------

    /** The game's own controller. It only differs in who answers: a simple rule instead of a person. */
    private static class BotController extends Controller {
        private String leader;

        BotController(Game game) {
            super(game);
        }

        @Override
        public void update(Message message) {
            if (message instanceof AskDrawCardMessage) leader = message.getSender();
            if (message instanceof AskPassengerTypeMessage ask) {
                ((HousingUnit) board(ask.getSender()).getMatrixTile(ask.getRow(), ask.getColumn())).setPassengers("ASTRONAUT", this);
            }
        }

        @Override
        public void broadcast(Message message) {
        }

        /** Batteries are always used, stops are made while there is a crew to spare, nobody retires. */
        @Override
        public CompletableFuture<Boolean> askPlayerAsync(String name, Message message) {
            boolean explores = message instanceof AskExploreMessage && board(name).checkPassengersPower() > 5;
            return CompletableFuture.completedFuture(explores || message instanceof AskUseBatteryDrillMessage || message instanceof AskUseBatteryHeaterMessage);
        }

        @Override
        public CompletableFuture<Integer> askPlanetChoiceAsync(String name, Message message) {
            return CompletableFuture.completedFuture(((AskWhichPlanetMessage) message).getAvailablePlanets().get(0));
        }

        @Override
        public CompletableFuture<Boolean> askUseShieldAsync(String name, int direction) {
            return CompletableFuture.completedFuture(true);
        }

        @Override
        public CompletableFuture<Boolean> askKeepCargoAsync(String name, AskKeepCargoMessage message) {
            return CompletableFuture.completedFuture(hold(name, message.getCargoType()).isPresent());
        }

        @Override
        public CompletableFuture<TileToDeleteFromResponse> askTilePlacementAsync(String name, String action, Message message) {
            Tile tile = switch (action) {
                case "BATTERY" -> board(name).getAllTiles().stream().filter(t -> t instanceof PowerCenter power && power.checkBattery() > 0).findFirst().orElseThrow();
                case "CARGO" -> hold(name, ((AskCargoPlacementMessage) message).getCargoType()).orElseThrow();
                default -> board(name).getAllTiles().stream().filter(t -> t instanceof HousingUnit unit && unit.countPassengers() > 0).findFirst().orElse(board(name).getMatrixTile(7, 7));
            };
            return CompletableFuture.completedFuture(new TileToDeleteFromResponse(name, tile.getRow(), tile.getCol()));
        }

        private PlayerBoard board(String name) {
            return getGame().getPlayerByNickname(name).getMyBoard();
        }

        private Optional<Tile> hold(String name, int cargo) {
            return board(name).getAllTiles().stream().filter(t -> t instanceof Storage storage && storage.checkCapacity() > 0 && (cargo != 4 || storage.checkRed())).findFirst();
        }
    }

    // ---- Output -----------------------------------------------------------------------------------------------------

    private void tell() {
        System.out.println("Ships: " + crews.stream().map(c -> c.get("name") + " (" + String.valueOf(c.get("color")).toLowerCase() + ", " + c.get("tiles") + " tiles)").collect(Collectors.joining(", ")) + "\n");
        for (Map<String, Object> entry : flight) {
            StringBuilder line = new StringBuilder(String.format("%-17s", entry.get("card")));
            for (String name : NAMES) {
                int days = list(entry, "moves").stream().filter(m -> m.get("name").equals(name)).mapToInt(m -> (int) m.get("steps")).sum();
                long lost = list(entry, "lost").stream().filter(m -> m.get("name").equals(name)).count();
                String text = (days == 0 ? "" : String.format("%+d days", days)) + (lost == 0 ? "" : (days == 0 ? "" : ", ") + "-" + lost + (lost == 1 ? " tile" : " tiles"));
                line.append(String.format("%-20s", text.isEmpty() ? "" : name + " " + text));
            }
            System.out.println(line.toString().stripTrailing());
        }
        System.out.println("\nFinal credits: " + credits().entrySet().stream().sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .map(e -> e.getKey() + " " + e.getValue().intValue()).collect(Collectors.joining(", ")));
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> list(Map<String, Object> entry, String key) {
        return (List<Map<String, Object>>) entry.get(key);
    }

    private void save(Path path) throws IOException {
        Files.writeString(path, json(new TreeMap<>(Map.of("players", crews, "building", building, "flight", flight, "credits", credits()))));
    }

    private static String json(Object value) {
        if (value instanceof Map<?, ?> map) return map.entrySet().stream().map(e -> "\"" + e.getKey() + "\":" + json(e.getValue())).collect(Collectors.joining(",", "{", "}"));
        if (value instanceof Collection<?> items) return items.stream().map(BotFlight::json).collect(Collectors.joining(",", "[", "]"));
        return value instanceof Number ? value.toString() : "\"" + value + "\"";
    }
}
