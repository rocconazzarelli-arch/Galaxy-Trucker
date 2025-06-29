package Model;

import java.io.Serializable;

/**
 * Utility class that represents a pair of two integers.
 *
 * This class is mainly used in gameplay logic, for example to define
 * the size and direction of meteorites or other paired values.
 */
public class Pair implements Serializable {

    /** The first integer value (e.g., meteorite size). */
    public int first;

    /** The second integer value (e.g., meteorite direction). */
    public int second;

    /**
     * Creates a new pair with the given values.
     *
     * @param first  the first integer in the pair
     * @param second the second integer in the pair
     */
    public Pair(int first, int second) {
        this.first = first;
        this.second = second;
    }

}
