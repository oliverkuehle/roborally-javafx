package de.lmu.sep.sephphh.shared.boardelements;

import de.lmu.sep.sephphh.shared.Boards;
import de.lmu.sep.sephphh.shared.Orientation;

import java.util.List;

/**
 * ConveyorBelts push the Robot (speed) times in the direction of the ConveyorBelt
 */
public class ConveyorBelt extends BoardElement {
    private final List<Orientation> orientations;
    private final int speed;

    public ConveyorBelt(List<Orientation> orientations, int speed, Boards isOnBoard) {
        super(isOnBoard);
        this.orientations = orientations;
        this.speed = speed;
    }

    public List<Orientation> getOrientations() {
        return orientations;
    }

    public int getSpeed() {
        return speed;
    }
}
