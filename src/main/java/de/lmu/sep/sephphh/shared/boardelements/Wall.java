package de.lmu.sep.sephphh.shared.boardelements;

import de.lmu.sep.sephphh.shared.Boards;
import de.lmu.sep.sephphh.shared.Orientation;

import java.util.List;

/**
 * Unpassable obstacle for Robots, also blocks lasers
 */
public class Wall extends BoardElement {
    private final List<Orientation> orientations;

    public Wall(List<Orientation> orientations, Boards isOnBoard) {
        super(isOnBoard);
        this.orientations = orientations;
    }

    public List<Orientation> getOrientations() {
        return orientations;
    }
}
