package de.lmu.sep.sephphh.shared.boardelements;

import de.lmu.sep.sephphh.shared.Boards;
import de.lmu.sep.sephphh.shared.Orientation;

/**
 * If a Robot stands in a Laser beam, it (count) times a damage card
 */
public class Laser extends BoardElement {
    private final int count;
    private final Orientation orientationFacing;

    public Laser(int count, Orientation orientationFacing, Boards isOnBoard) {
        super(isOnBoard);
        this.count = count;
        this.orientationFacing = orientationFacing;
    }

    /**
     * Getter for damage of Laser
     *
     * @return count for damage
     */
    public int getDamage() {
        return count;
    }

    /**
     * Getter for direction of Laser
     *
     * @return direction
     */
    public Orientation getDirectionFacing() {
        return orientationFacing;
    }
}
