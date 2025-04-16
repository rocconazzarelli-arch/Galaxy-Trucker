package Model;
import Controller.*;
import Message.*;

import java.util.function.Consumer;

public class Heater extends Tile {
    private int[] directions;//il motore punta dove c'è 1
    private int heaterType; //1 se singolo, 2 se doppio (e a batteria)

    // Costruttore
    public Heater(int[] connectors, int row, int column, int[] directions, PlayerBoard playerBoard, int heaterType) {
        super(connectors, row, column, playerBoard);
        this.directions = directions;
        this.heaterType = heaterType;
    }

    public void setDirections(int[] directions) {
        this.directions = directions;
    }

    //sempre 1 se singolo, 2 solo se doppio e si usa la batteria
    public void getValue(Controller controller, Consumer<Double> callback) {
        if (heaterType == 1) {
            callback.accept(1.0);
            return;
        }
        if (heaterType == 2) {
            if (getPlayerBoard().getNumberBatteries() == 0) {
                callback.accept(0.0);
                return;
            }

            controller.askPlayer(
                    getPlayerBoard().getPlayer().getNickname(),
                    new AskUseBatteryHeaterMessage(getPlayerBoard().getPlayer().getNickname()),
                    useBattery -> {
                        if (useBattery) {
                            getPlayerBoard().removeBatteries(controller);
                            callback.accept(2.0);
                        } else {
                            callback.accept(0.0);
                        }
                    }
            );
        }
    }

    public int[] getDirections() {
        return directions;
    }
    public int getHeaterType() {
        return this.heaterType;
    }

}

