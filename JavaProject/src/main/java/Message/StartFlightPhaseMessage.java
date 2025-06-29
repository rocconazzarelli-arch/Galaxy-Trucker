package Message;

import Model.Card;
import Model.Player;
import Model.TileInfo;
import View.GuiRunner.GUI.Gui;

import java.util.List;
import java.util.Map;

public class StartFlightPhaseMessage extends Message {
    private String[] path;
    private List<String> players;
    private Map<String, TileInfo[][]> matrix;
    private Map<String, Integer> batteries;
    private Map<String, Integer> cargo;
    private Map<String, Integer> passengers;
    private Map<String, Integer> aliens;
    private  Map<String, Double> points;
    private boolean isLearningFlight;

    public StartFlightPhaseMessage(String receiver, String[] path, List<String> players, Map<String, TileInfo[][]> matrix, Map<String, Integer> batteries, Map<String, Integer> cargo, Map<String, Integer> passengers, Map<String, Integer> aliens , Map<String, Double> points, boolean isLearningFlight) {
        super(receiver, MessageType.START_FLIGHT_PHASE);
        this.path = path;
        this.players = players;
        this.matrix = matrix;
        this.batteries = batteries;
        this.cargo = cargo;
        this.passengers = passengers;
        this.aliens = aliens;
        this.points = points;
        this.isLearningFlight = isLearningFlight;
    }

    public String[] getPath() {
        return path;
    }

    @Override
    public String getSender() {
        return super.getSender();
    }

    public List<String> getPlayers() {
        return players;
    }
    public Map<String, TileInfo[][]> getMatrix() {
        return matrix;
    }
    public Map<String, Integer> getBatteries() {
        return batteries;
    }
    public Map<String, Integer> getCargo() {
        return cargo;
    }
    public Map<String, Integer> getPassengers() {
        return passengers;
    }
    public Map<String, Integer> getAliens() {
        return aliens;
    }
    public Map<String, Double> getPoints() {
        return points;
    }
    public boolean isLearningFlight() {
        return isLearningFlight;
    }
}
