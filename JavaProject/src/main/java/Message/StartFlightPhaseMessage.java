package Message;

import Model.Card;
import Model.Player;
import View.GuiRunner.GUI.Gui;

import java.util.List;

public class StartFlightPhaseMessage extends Message {
    private String[] path;
    private List<String> players;
    private String[][] matrix;
    private int batteries;
    private int cargo;
    private int passengers;
    private int aliens;

    public StartFlightPhaseMessage(String receiver, String[] path, List<String> players, String[][] matrix, int batteries, int cargo, int passengers, int aliens
    ) {
        super(receiver, MessageType.START_FLIGHT_PHASE);
        this.path = path;
        this.players = players;
        this.matrix = matrix;
        this.batteries = batteries;
        this.cargo = cargo;
        this.passengers = passengers;
        this.aliens = aliens;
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
    public String[][] getMatrix() {
        return matrix;
    }
    public int getBatteries() {
        return batteries;
    }
    public int getCargo() {
        return cargo;
    }
    public int getPassengers() {
        return passengers;
    }
    public int getAliens() {
        return aliens;
    }
}
