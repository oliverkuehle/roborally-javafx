package de.lmu.sep.sephphh.shared;

import java.util.HashMap;
import java.util.Map;

/**
 * enum for orientation
 *
 * @author Tobias
 */
public enum Orientation {
    top,
    right,
    bottom,
    left,
    clockwise,
    counterclockwise;

    private static final Map<Integer, Orientation> ordinalToEnumValuesMapping = new HashMap<>();

    static {
        for (Orientation orientation : Orientation.values()) {
            ordinalToEnumValuesMapping.put(
                    orientation.ordinal(),
                    orientation
            );
        }
    }

    private static Orientation castIntToEnum(int ordinal){
        return ordinalToEnumValuesMapping.get(ordinal);
    }

    /**
     * Returns the direction to the right/ turning clockwise
     * @param orientation input direction
     * @return new direction
     */
    public static Orientation getRight(Orientation orientation){
        return Orientation.castIntToEnum((orientation.ordinal() + 1) % 4);
    }

    /**
     * Returns the direction to the left/ turning counterclockwise
     * @param orientation input direction
     * @return new direction
     */
    public static Orientation getLeft(Orientation orientation){
        return Orientation.castIntToEnum((orientation.ordinal() + 3) % 4);
    }

    /**
     * Returns the direction opposite
     * @param orientation input direction
     * @return new direction
     */
    public static Orientation getOpposite(Orientation orientation){
        return Orientation.castIntToEnum((orientation.ordinal() + 2) % 4);
    }
}
