package Model;

import java.io.Serializable;

/**
 * Represents an alien presents on the ship, associated to a housingunit and characterized by a color
 */

public class Alien implements Serializable {

    private HousingUnit housingUnit;

    private AlienColor color;

    /**
     * Builds an object Alien associating it to an HousingUnit and labeling it a  specified color
     *
     * @param housingUnit Housing unit where the Alien is put
     * @param color Color of the Alien (PURPLE o BROWN)
     */
    public Alien(HousingUnit housingUnit, AlienColor color) {
        this.housingUnit = housingUnit;
        this.color = color;
    }

    /**
     * Getter for the color of the alien
     * @return the color (PURPLE or BROWN)
     */
    public AlienColor getColor() {
        return color;
    }


    /**
     * Getter for the HousingUnit associated to the alien
     * @return the housing unit of the alien
     */
    public HousingUnit getHousingUnit() {
        return housingUnit;
    }
}
