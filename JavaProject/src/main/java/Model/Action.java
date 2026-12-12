package Model;

import java.io.Serializable;
import java.util.List;

public class Action implements Serializable {

    private String targetCondition;
    private String penaltyType;
    private int penaltyValue;
    private List<Pair> shootsMap;

    /**
     * Constructor of the object Action
     * Defines a penalty or a sequence of shots to apply in base of a specific condition
     * If penaltyType and penaltyValue are defined, shootsMap will be null.
     * Conversely, if you use shootsMap, penaltyType will be null and penaltyValue will be 0
     */

    public Action(String targetCondition, String penaltyType, int penaltyValue, List<Pair> shootsMap) {
        this.targetCondition = targetCondition;
        this.penaltyType = penaltyType;
        this.penaltyValue = penaltyValue;
        this.shootsMap = shootsMap;
    }


    /**
     * Getter for target condition
     * @return the condition that wake the action
     */
    public String getTargetCondition() {
        return targetCondition;
    }

    /**
     * Getter fot the type of penalty to apply
     * @return the type of penalty to apply (days, passenger, cargo)
     */

    public String getPenaltyType() {
        return penaltyType;
    }


    /**
     * Getter for getting the number value associated to the penalty (eg. num of days, passenger, lost cargos)
     * @return penalty values
     */
    public int getPenaltyValue() {
        return penaltyValue;
    }


    /**
     * Getter to get the List of the shots to shoot (size and direction) if defined
     * @return list of size an direction to shoot
     */
    public List<Pair> getShootsMap() {
        return shootsMap;
    }
}
