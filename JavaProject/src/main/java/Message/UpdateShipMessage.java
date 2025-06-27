package Message;

import Model.Tile;
import Utility.GameConstants;

public class UpdateShipMessage extends Message {
    private final String nickname;
    private final String[][] shipGrid;
    private final int batteries;
    private final int cargo;
    private final int passengers;
    private final int aliens;


    public UpdateShipMessage(String nickname, String[][] shipGrid, int batteries, int cargo, int passengers, int aliens) {
        super(GameConstants.GOD_NAME, MessageType.UPDATE_SHIP);
        this.nickname = nickname;
        this.shipGrid = shipGrid;
        this.batteries = batteries;
        this.cargo = cargo;
        this.passengers = passengers;
        this.aliens = aliens;
    }

    public String getNickname() {
        return nickname;
    }
    public String[][] getShipGrid() {
        return shipGrid;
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



