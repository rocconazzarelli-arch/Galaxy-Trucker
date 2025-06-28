package Message;

import Model.Tile;
import Utility.GameConstants;

import java.util.List;
import java.util.Map;

public class UpdateShipMessage extends Message {
    private final List<String> nickname;
    private final Map<String, String[][]>  shipGrid;
    private final Map<String, Integer> batteries;
    private final Map<String, Integer> cargo;
    private final Map<String, Integer> passengers;
    private final Map<String, Integer> aliens;
    private final Map<String, Double> points;

    public UpdateShipMessage(String sender, List<String> nickname, Map<String, String[][]>  shipGrid, Map<String, Integer>  batteries, Map<String, Integer>  cargo, Map<String, Integer>  passengers, Map<String, Integer>  aliens, Map<String, Double> points) {
        super(sender, MessageType.UPDATE_SHIP);
        this.nickname = nickname;
        this.shipGrid = shipGrid;
        this.batteries = batteries;
        this.cargo = cargo;
        this.passengers = passengers;
        this.aliens = aliens;
        this.points = points;
    }


    public List<String> getNickname() {
        return nickname;
    }
    public Map<String, String[][]>  getShipGrid() {
        return shipGrid;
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
}



