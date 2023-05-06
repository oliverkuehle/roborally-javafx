package de.lmu.sep.sephphh.shared.boardelements;

import de.lmu.sep.sephphh.shared.Boards;
import de.lmu.sep.sephphh.shared.Orientation;

/**
 * Point where Robot gets set if it falls from the board
 */
public class RestartPoint extends BoardElement {
    private final Orientation orientationFacing;

    public RestartPoint(Orientation orientationFacing, Boards isOnBoard ) {
        super(isOnBoard);
        this.orientationFacing = orientationFacing;
    }

    public Orientation getOrientationFacing() {
        return orientationFacing;
    }
}
