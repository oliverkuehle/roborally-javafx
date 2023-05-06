package de.lmu.sep.sephphh.client.viewModel.mainStage.board;

import de.lmu.sep.sephphh.shared.Coordinates;

/**
 * Lasers are made of Startlaser, MidLaser and EndLaser, this is the interface for all three types
 * @author Mario Sögtrop
 */
public interface Laser {
    /**
     * Sets the rotation and the correct image (wall or robot laser)
     * @param isGif false in initial start, for loading a png instead of a gif
     * @author Mario Sögtrop
     */
    void renderLaser(boolean isGif);

    /**
     * Renders an explosion over a robot if it is in the path of a laser. It is necessary to do it this way because the robot-png is not part of the same javafx-node
     * @author Mario Sögtrop
     */
    void renderExplosion();
    Coordinates getCoordinates();
}
