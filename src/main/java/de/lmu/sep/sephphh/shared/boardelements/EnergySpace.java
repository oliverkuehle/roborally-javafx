package de.lmu.sep.sephphh.shared.boardelements;

import de.lmu.sep.sephphh.shared.Boards;

/**
 * Robots get one EnergySpace when getting on one which is still active
 */
public class EnergySpace extends BoardElement {
    private int count;

    public EnergySpace(int count, Boards isOnBoard) {
        super(isOnBoard);
        this.count = count;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }
}
