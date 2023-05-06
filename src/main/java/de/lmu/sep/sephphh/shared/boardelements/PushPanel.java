package de.lmu.sep.sephphh.shared.boardelements;

import de.lmu.sep.sephphh.shared.Boards;
import de.lmu.sep.sephphh.shared.Orientation;

import java.util.List;

/**
 * PushPanels move the Robot in the given orientation on the given registers
 */
public class PushPanel extends BoardElement {

    private final List<Integer> registers;

    private final Orientation orientation;

    public PushPanel(List<Integer> registers, Orientation orientation, Boards isOnBoard) {
        super(isOnBoard);
        this.registers = registers;
        this.orientation = orientation;
    }

    public List<Integer> getRegisters() {
        return registers;
    }

    public Orientation getOrientation() {
        return orientation;
    }
}
