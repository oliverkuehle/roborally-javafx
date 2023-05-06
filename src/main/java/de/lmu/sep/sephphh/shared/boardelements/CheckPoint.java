package de.lmu.sep.sephphh.shared.boardelements;

import de.lmu.sep.sephphh.shared.Boards;

/**
 * Robots have to reach all CheckPoints in order to win the game
 */
public class CheckPoint extends BoardElement {
    private final int count;

    public CheckPoint(int count, Boards isOnBoard) {
        super(isOnBoard);
        this.count = count;
    }

    public int getCount() {
        return count;
    }
}
