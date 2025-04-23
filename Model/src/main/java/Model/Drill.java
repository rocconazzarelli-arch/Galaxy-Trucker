package Model;
import Controller.*;
import Message.*;

import java.util.function.Consumer;

public class Drill extends Tile {
    private int[] directions;//array di 4 elementi che ha la punta dove c'è 1
    private int drillType; // 1 o 2

    // Costruttore
    public Drill(int[] connectors, int row, int column, PlayerBoard playerBoard, int drillType, int[] directions) {
        super(connectors, row, column, playerBoard);
        this.directions = directions;
        this.drillType = drillType;
    }

    //returns the power of the Drill
    public void getPower(Controller controller, Consumer<Double> callback) {
        if (directions[1] == 1 && drillType == 2) {
            if (getPlayerBoard().getNumberBatteries() == 0) {
                callback.accept(0.0);
                return;
            }

            controller.askPlayer(
                    getPlayerBoard().getPlayer().getNickname(),
                    new AskUseBatteryDrillMessage(getPlayerBoard().getPlayer().getNickname()),
                    useBattery -> {
                        if (useBattery) {
                            getPlayerBoard().removeBatteries(controller);
                            callback.accept(2.0);
                        } else {
                            callback.accept(0.0);
                        }
                    }
            );
            return;
        }

        if ((directions[0] == 1 || directions[2] == 1 || directions[3] == 1) && drillType == 2) {
            if (getPlayerBoard().getNumberBatteries() == 0) {
                callback.accept(0.0);
                return;
            }

            controller.askPlayer(
                    getPlayerBoard().getPlayer().getNickname(),
                    new AskUseBatteryDrillMessage(getPlayerBoard().getPlayer().getNickname()),
                    useBattery -> {
                        if (useBattery) {
                            getPlayerBoard().removeBatteries(controller);
                            callback.accept(1.0); // drillType = 2 / 2 = 1
                        } else {
                            callback.accept(0.0);
                        }
                    }
            );
            return;
        } else if ((directions[0] == 1 || directions[2] == 1 || directions[3] == 1) && drillType == 1) {
            callback.accept(0.5);
            return;
        } else{
            callback.accept(1.0);
        }

        callback.accept((double) drillType);
    }

    public int[] getDirections(){
        return this.directions;
    }
    public void setDirections(int[] directions) {
        this.directions = directions;
    }

    @Override
    public void rotate() {
        super.rotate(); // ruota i connectors

        //rotates the direction of the drill
        int[] directions = getDirections();
        int last = directions[directions.length - 1];
        for (int i = directions.length - 1; i > 0; i--) {
            directions[i] = directions[i - 1];
        }
        directions[0] = last;
    }
}
