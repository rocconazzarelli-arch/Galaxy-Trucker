package Model;
import Controller.*;
import Message.*;

import java.io.Serializable;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Represents a Drill tile used for mining during exploration phases.
 * <p>
 * Each drill has a direction (one of four) and a type:
 * type 1 is a basic drill, and type 2 is an advanced drill that may require a battery
 * to operate at full power.
 * </p>
 */
public class Drill extends Tile implements Serializable {

    /**
     * Array of 4 elements representing the drill's active direction:
     * index 0 = left, 1 = up, 2 = right, 3 = down.
     * A value of 1 at an index indicates the active direction.
     */
    private int[] directions;

    /**
     * The drill type: 1 = basic, 2 = advanced (requires battery).
     */
    private int drillType;

    /**
     * Creates a new Drill tile with connectors, board position, owner, and drill type.
     *
     * @param connectors   tile connectors
     * @param row          board row position
     * @param column       board column position
     * @param playerBoard  the player board this tile belongs to
     * @param id           unique tile identifier
     * @param drillType    the type of the drill (1 = basic, 2 = advanced)
     */
    public Drill(int[] connectors, int row, int column, PlayerBoard playerBoard, String id, int drillType) {
        super(connectors, row, column, playerBoard,id);
        this.directions = new int[]{0, 1, 0, 0};
        this.drillType = drillType;
    }

    /**
     * Returns the drill type: 1 (basic) or 2 (advanced).
     */
    public int getDrillType() {
        return drillType;
    }

    /**
     * Calculates the power of this drill based on its direction and type.
     * <p>
     * - Type 1 drills always work: full power if facing UP, half otherwise.<br>
     * - Type 2 drills require a battery. The controller asks the player whether to use one.<br>
     * - Returns a {@code CompletableFuture<Double>} with the result:
     *   2.0 (max), 1.0, 0.5, or 0.0 if no power or battery is declined.
     * </p>
     *
     * @param controller the game controller, used to request player input
     * @return a future with the computed power
     */
    public CompletableFuture<Double> getPowerAsync(Controller controller) {
        CompletableFuture<Double> future = new CompletableFuture<>();

        if (drillType == 1) {
            // If the direction is UP, it's full power (1.0), otherwise it's half power (0.5)
            if (directions[1] == 1) {
                future.complete(1.0); // Full power
            } else {
                future.complete(0.5); // Half power
            }
            return future;
        }else if (directions[1] == 1 && drillType == 2) {
            if (getPlayerBoard().getNumberBatteries() == 0) {
                future.complete(0.0);
                return future;
            }

            controller.askPlayerAsync(
                    getPlayerBoard().getPlayer().getNickname(),
                    new AskUseBatteryDrillMessage(getPlayerBoard().getPlayer().getNickname())
            ).thenAccept(useBattery -> {
                if (useBattery) {
                    getPlayerBoard().removeBatteries();
                    future.complete(2.0);
                } else {
                    future.complete(0.0);
                }
            });
            return future;
        } else if ((directions[0] == 1 || directions[2] == 1 || directions[3] == 1) && drillType == 2) {
            if (getPlayerBoard().getNumberBatteries() == 0) {
                future.complete(0.0);
                return future;
            }

            controller.askPlayerAsync(
                    getPlayerBoard().getPlayer().getNickname(),
                    new AskUseBatteryDrillMessage(getPlayerBoard().getPlayer().getNickname())
            ).thenAccept(useBattery -> {
                if (useBattery) {
                    getPlayerBoard().removeBatteries();
                    future.complete(1.0); // drillType = 2 / 2 = 1
                } else {
                    future.complete(0.0);
                }
            });
            return future;
        }
        return future;
    }

    /**
     * Computes the drill's power for offline players (no interaction).
     * <p>
     * Type 1 drills behave normally, type 2 drills always return 0.
     *
     * @return the static drill power (0.0, 0.5 or 1.0)
     */
    public double getPower() {
        if (drillType == 1) {
            // If the direction is UP, it's full power (1.0), otherwise it's half power (0.5)
            if (directions[1] == 1) {
                return 1;
            } else {
                return 0.5;
            }
        }else{
            return 0;
        }
    }


    /**
     * Returns the current drill direction array.
     *
     * @return an array of 4 ints indicating the active direction
     */
    public int[] getDirections(){
        return this.directions;
    }

    /**
     * Sets the drill's direction array.
     *
     * @param directions the new direction array (must be length 4)
     */
    public void setDirections(int[] directions) {
        this.directions = directions;
    }

    /**
     * Rotates the tile clockwise and updates the drill's direction as well.
     * <p>
     * The direction array is rotated right (e.g., UP becomes RIGHT).
     */
    @Override
    public void rotate() {
        super.rotate(); // rotates the connectors

        //rotates the direction of the drill
        int[] directions = getDirections();
        int last = directions[directions.length - 1];
        for (int i = directions.length - 1; i > 0; i--) {
            directions[i] = directions[i - 1];
        }
        directions[0] = last;
    }

    /**
     * Returns the text symbol used to represent this tile.
     *
     * @return the letter {@code "D"} for Drill
     */
    @Override
    public String getSymbol() {
        return "D";
    }
}
