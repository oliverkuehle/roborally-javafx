package de.lmu.sep.sephphh.shared.boardelements;

import de.lmu.sep.sephphh.shared.Boards;

/**
 * Abstract class which gets extended by each possible BoardElement (see {@link FieldTypes})
 */
public abstract class BoardElement {
    private final Boards isOnBoard;

    public BoardElement(Boards isOnBoard) {
        this.isOnBoard = isOnBoard;
    }


    public Boards getIsOnBoard() {
        return isOnBoard;
    }
}
