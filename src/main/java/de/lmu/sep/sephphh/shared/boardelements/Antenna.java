package de.lmu.sep.sephphh.shared.boardelements;

import de.lmu.sep.sephphh.shared.Boards;
import de.lmu.sep.sephphh.shared.Orientation;

/**
 * Antenna, orientation shows direction from which the player turn order is calculated, Robots also spawn in the same orientation as the antenna
 */
public class Antenna extends BoardElement {
    private final Orientation orientation;

    public Antenna(Orientation orientation, Boards isOnBoard) {
        super(isOnBoard);
        this.orientation = orientation;
    }

    public Orientation getOrientation() {
        return orientation;
    }
}
