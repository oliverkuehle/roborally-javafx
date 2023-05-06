package de.lmu.sep.sephphh.shared.boardelements;

import de.lmu.sep.sephphh.shared.Boards;

/**
 * Turns a Robot either clockwise or counterclockwise
 */
public class Gear extends BoardElement {
    private final boolean clockWise;


    public Gear(boolean clockWise, Boards isOnBoard) {
        super(isOnBoard);
        this.clockWise = clockWise;
    }

    public boolean isClockWise() {
        return clockWise;
    }
}
