package de.lmu.sep.sephphh.server.gamelogic.player;

import de.lmu.sep.sephphh.server.socket.Sender;
import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.Orientation;
import de.lmu.sep.sephphh.shared.Rotation;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;

/**
 * manages the robot of a Player
 *
 * @author Tobias
 */

public class Robot {
    private boolean rebooting;
    private Orientation orientationFacing;
    private Coordinates position;
    private final Coordinates startingPoint;
    private final int playerID;
    private Coordinates lastPosition;

    public Robot(Orientation orientationFacing, Coordinates startingPoint, int playerID) {
        this.rebooting = false;
        this.orientationFacing = orientationFacing;
        this.position = startingPoint;
        this.startingPoint = startingPoint.getCopy();
        this.playerID = playerID;
    }


    /**
     * getter
     */
    public Orientation getDirectionFacing() {
        return orientationFacing;
    }

    /**
     * set the robot to the new direction and sends turning messages to the clients
     */
    public synchronized void setDirectionFacing(Orientation orientationFacing) {
        Orientation oldDirection = this.orientationFacing;
        this.orientationFacing = orientationFacing;
        if(Orientation.getRight(oldDirection).equals(orientationFacing)){
            Sender.send(AllWrapperCreator.createPlayerTurning(playerID, Rotation.clockwise));
        } else if (Orientation.getLeft(oldDirection).equals(orientationFacing)) {
            Sender.send(AllWrapperCreator.createPlayerTurning(playerID, Rotation.counterclockwise));
        } else if (Orientation.getOpposite(oldDirection).equals(orientationFacing)) {
            Sender.send(AllWrapperCreator.createPlayerTurning(playerID, Rotation.clockwise));
            Sender.send(AllWrapperCreator.createPlayerTurning(playerID, Rotation.clockwise));
        }
    }

    /**
     * getter
     */
    public Coordinates getPosition() {
        return position.getCopy();
    }

    /**
     * setter
     */
    public void setPosition(Coordinates position) {
        if(!this.position.equals(position)) {
            this.position = position.getCopy();
            Sender.send(AllWrapperCreator.createMovement(playerID, this.position));
        }
    }

    /**
     * @return the last postion of the robot, used to identify where to reboot
     */
    public Coordinates getLastPosition() {
        return lastPosition.getCopy();
    }

    /**
     * moves robot and sends Messages to Players
     */
    public void move(Orientation direction) {
        lastPosition = position.getCopy();
        position.setNext(direction);
        Sender.send(AllWrapperCreator.createMovement(playerID, position));
    }

    /**
     * Changes direction of player 90° counterclockwise and sends Messages to Players
     */
    public synchronized void turnLeft() {
        orientationFacing = Orientation.getLeft(orientationFacing);
        Sender.send(AllWrapperCreator.createPlayerTurning(playerID, Rotation.counterclockwise));
    }

    /**
     * Changes direction of player 90° clockwise and sends Messages to Players
     */
    public synchronized void turnRight() {
        orientationFacing = Orientation.getRight(orientationFacing);
        Sender.send(AllWrapperCreator.createPlayerTurning(playerID, Rotation.clockwise));
    }

    /**
     * Changes direction of player 180° and sends Messages to Players
     */
    public synchronized void turnAround() {
        orientationFacing = Orientation.getOpposite(orientationFacing);
        Sender.send(AllWrapperCreator.createPlayerTurning(playerID, Rotation.clockwise));
        Sender.send(AllWrapperCreator.createPlayerTurning(playerID, Rotation.clockwise));
    }

    /**
     * Gives back boolean if player is in reboot state
     *
     * @return reboot state
     */
    public boolean isRebooting() {

        return rebooting;
    }

    /**
     * gets called when robot falls into pit
     */
    public void reboot() {
        Sender.send(AllWrapperCreator.createReboot(playerID));
        rebooting = true;
    }

    /**
     * gets called when round is over to end the reboot state
     */
    public void endReboot() {
        rebooting = false;
    }

    /**
     * @return the coordinate of the starting field where this roboter started
     */
    public Coordinates getStartingPoint() {
        return startingPoint.getCopy();
    }
}
