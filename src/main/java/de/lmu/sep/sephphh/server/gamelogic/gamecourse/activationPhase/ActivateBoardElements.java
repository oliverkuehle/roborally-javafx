package de.lmu.sep.sephphh.server.gamelogic.gamecourse.activationPhase;

import de.lmu.sep.sephphh.server.gamelogic.board.Board;
import de.lmu.sep.sephphh.server.gamelogic.gamecourse.activationPhase.boardUtility.Belts;
import de.lmu.sep.sephphh.server.gamelogic.player.Player;
import de.lmu.sep.sephphh.server.gamelogic.player.PlayerManager;
import de.lmu.sep.sephphh.server.gamelogic.player.Robot;
import de.lmu.sep.sephphh.server.serverLogic.Constants;
import de.lmu.sep.sephphh.server.socket.Sender;
import de.lmu.sep.sephphh.shared.*;
import de.lmu.sep.sephphh.shared.boardelements.*;
import de.lmu.sep.sephphh.shared.communication.AllWrapper;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;
import de.lmu.sep.sephphh.shared.communication.AnimationType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Map;

/**
 * activates board elements in the activation phase
 *
 * @author Tobias Stoeckel, Katharina Urban
 */
public class ActivateBoardElements {
    private final PlayerManager playerManager;
    private final Board board;
    private final Belts belts;
    private ActivateCard activateCard;
    private static final Logger LOGGER = LogManager.getLogger(ActivateBoardElements.class);

    public ActivateBoardElements(PlayerManager playerManager, Board board) {
        this.playerManager = playerManager;
        this.board = board;
        this.belts = new Belts(playerManager, board, this);
    }

    /**
     * activates all Board Element, used in the activation phase after the cards in one register have been played
     * BoardElements wich aren't present on the board aren't executed
     */
    public synchronized void activateBoardElements(int register) {
        try {
            if (board.isHasBlueConveyorBelts()) {
                belts.activateBelt(2); //BlueBelts
            }
            if (board.isHasGreenConveyorBelts()) {
                belts.activateBelt(1); //GreenBelts
            }
            if (board.isHasPushPanels()) {

                activatePushPanels(register);

            }
            if (board.isHasGears()) {
                activateGears();
            }
            activateBoardLasers();
            activateRobotLasers();
            activateEnergySpaces(register);
            activateCheckpoints();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * setter
     */
    public void setActivateCard(ActivateCard activateCard) {
        this.activateCard = activateCard;
    }


    private void activatePushPanels(int register) throws InterruptedException {
        Sender.send(AllWrapperCreator.createAnimation(AnimationType.PushPanel));
        playerManager.getPlayer().forEach(player -> {
            Coordinates playerCoordinates = player.getRobot().getPosition();
            PushPanel pushPanel = getBoardElement(playerCoordinates, PushPanel.class);
            if (pushPanel != null && pushPanel.getRegisters().contains(register + 1)) {
                Orientation direction = pushPanel.getOrientation();
                activateCard.moveOneForward(player, direction);
                LOGGER.info("Activating Pushpanel on (" + playerCoordinates.getXAxis() + ", " + playerCoordinates.getYAxis() + ") for player " + player.getID() + ". New position: (" + player.getRobot().getPosition().getXAxis() + ", " + player.getRobot().getPosition().getYAxis() + ").");
            }
        });
        wait(Constants.TIME_BETWEEN_Action);
    }


    private void activateGears() throws InterruptedException {
        Sender.send(AllWrapperCreator.createAnimation(AnimationType.Gear));
        playerManager.getPlayer().forEach(player -> {
            Coordinates playerCoordinates = player.getRobot().getPosition();
            Gear gear = getBoardElement(playerCoordinates, Gear.class);
            if (gear != null) {
                if (gear.isClockWise()) {
                    activateCard.turnRight(player);
                } else {
                    activateCard.turnLeft(player);
                }
            }
        });
        wait(Constants.TIME_BETWEEN_Action);
    }

    private void activateBoardLasers() throws InterruptedException {
        Sender.send(AllWrapperCreator.createAnimation(AnimationType.WallShooting));
        // iterates through all player coordinates and checks for every direction if board laser hits them
        Orientation[] directions = {Orientation.top, Orientation.right, Orientation.bottom, Orientation.left};
        playerManager.getPlayer().forEach(player -> {
            for (Orientation direction : directions) {
                checkIfRobotIsHitByLaser(player, direction);
            }
        });
        wait(Constants.TIME_BETWEEN_Action);
    }

    /**
     * checks if any robot is by laser board element
     */
    private void checkIfRobotIsHitByLaser(Player player, Orientation directionToCheck) {
        Coordinates potentialLaserBeam = player.getRobot().getPosition();
        while (true) {
            Laser laser = getBoardElement(potentialLaserBeam, Laser.class);
            if (laser != null && laser.getDirectionFacing() == Orientation.getOpposite(directionToCheck)) {
                int damage = laser.getDamage();
                activateCard.discardSpam(player, damage);
                break;
            }
            if (board.getElement(potentialLaserBeam) == null) {
                break;
            }
            if (isNextFieldOccupied(potentialLaserBeam, directionToCheck)) {
                break;
            }
            if (wallIsBlocking(potentialLaserBeam, directionToCheck)) {
                break;
            }
            potentialLaserBeam.setNext(directionToCheck);
        }
    }

    /**
     * activates robot lasers and checks if other robot is hit by it
     */
    private void activateRobotLasers() throws InterruptedException {
        Sender.send(AllWrapperCreator.createAnimation(AnimationType.PlayerShooting));
        // Iterate through every player
        for (Player player : playerManager.getPlayer()) {
            Coordinates playerCoordinates = player.getRobot().getPosition();
            //check if Player is Rebooting
            if (player.getRobot().isRebooting()) {
                continue;
            }
            Orientation shootingDirection = playerManager.getPlayer(playerCoordinates).getRobot().getDirectionFacing();
            Coordinates laserBeam = playerCoordinates.getCopy();
            shootRobotLaser(laserBeam.getCopy(), shootingDirection);
            //rearLaser
            if (player.getUpgradeSlots().hasCard(Card.RearLaser)) {
                shootRobotLaser(laserBeam.getCopy(), Orientation.getOpposite(shootingDirection));
            }
        }
        wait(Constants.TIME_BETWEEN_Action);
    }

    private void shootRobotLaser(Coordinates laserBeam, Orientation shootingDirection) {
        // laser beam goes up one in the direction the robot is facing until it is stopped by robot, wall or antenna
        while (true) {
            //checks if laser beam is out of bounds of the board
            if (board.getElement(laserBeam) == null) {
                break;
            }
            if (wallIsBlocking(laserBeam, shootingDirection)) {
                break;
            }
            // check if object that got hit by laser, is another robot, in this case a spam card is added to his discard deck
            if (isNextFieldOccupied(laserBeam, shootingDirection)) {
                Player shotPlayer = playerManager.getPlayer(laserBeam.getNext(shootingDirection));
                activateCard.discardSpam(shotPlayer, 1);
                break;
            }
            laserBeam.setNext(shootingDirection);
        }
    }

    private void activateEnergySpaces(int register) {
        Sender.send(AllWrapperCreator.createAnimation(AnimationType.EnergySpace));
        for (Player player : playerManager.getPlayer()) {
            Coordinates playerCoordinates = player.getRobot().getPosition();
            EnergySpace energySpace = getBoardElement(playerCoordinates, EnergySpace.class);
            if (energySpace != null) {
                boolean gotEnergy = false;
                if (energySpace.getCount() > 0) {
                    player.getEnergy().addEnergy();
                    energySpace.setCount(0);
                    gotEnergy = true;
                }
                if (register == 4) {
                    player.getEnergy().addEnergy();
                    gotEnergy = true;
                }
                if (gotEnergy) {
                    int playerID = player.getClientHandler().getInfo().getPlayerID();
                    int energyCount = player.getEnergy().getEnergyLevel();
                    AllWrapper message = AllWrapperCreator.createEnergy(
                            playerID,
                            energyCount,
                            EnergySource.EnergySpace
                    );
                    Sender.send(message, playerManager.getClientHandler());
                }
            }
        }
        //wait(Constants.TIME_BETWEEN_Action); //TODO uncomment when we have animation
    }

    /**
     * activates checkpoints and checks if player is on the right checkpoint
     */
    private void activateCheckpoints() throws InterruptedException {
        // Iterate through every player position
        for (Player player : playerManager.getPlayer()) {
            if (player.getRobot().isRebooting()) {
                continue; //When Player and Checkpoint fall into Pit by Conveyor belt
            }
            Coordinates playerCoordinates = player.getRobot().getPosition();
            // check if player is standing on BoardElement which has a Checkpoint as Field type
            CheckPoint checkpoint = getBoardElement(playerCoordinates, CheckPoint.class);
            if (checkpoint != null) {
                int clientID = player.getClientHandler().getInfo().getPlayerID();
                player.getCheckpoint().reachedCheckpoint(checkpoint.getCount(), clientID);
            }
        }
        Sender.send(AllWrapperCreator.createAnimation(AnimationType.CheckPoint));
        wait(Constants.TIME_BETWEEN_Action);
    }


    /**
     * Checks if wall, push panel or antenna is blocking the way. Cases:
     * wall/push panel is element of current field and orientated in direction the robot is moving
     * wall/push panel is element of next field and orientated in opposite direction the robot is moving
     * next field element is the antenna, which acts as a board element with a wall on each side
     */
    public boolean wallIsBlocking(Coordinates coordinates, Orientation direction) {
        List<BoardElement> cell = board.getElement(coordinates);
        if (cell == null) {
            return false;
        }
        for (BoardElement boardElement : cell) {
            if (boardElement instanceof Wall wall) {
                for (Orientation wallOrientation : wall.getOrientations()) {
                    if (direction == wallOrientation) {
                        return true;
                    }
                }
            }
            if (boardElement instanceof PushPanel pushPanel) {
                if (Orientation.getOpposite(pushPanel.getOrientation()) == direction) {
                    return true;
                }
            }
        }
        List<BoardElement> cellNext = board.getElement(coordinates.getNext(direction));
        if (cellNext == null) {
            return false;
        }
        for (BoardElement boardElementOfNextField : cellNext) {
            if (boardElementOfNextField instanceof Antenna) {
                return true;
            }
            if (boardElementOfNextField instanceof Wall wall) {
                for (Orientation wallOrientation : wall.getOrientations()) {
                    if (Orientation.getOpposite(direction) == wallOrientation) {
                        return true;
                    }
                }
            }
            if (boardElementOfNextField instanceof PushPanel pushPanel) {
                if (pushPanel.getOrientation() == Orientation.getOpposite(direction)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks if the field the robot wants to move on is occupied by another robot
     */
    public boolean isNextFieldOccupied(Coordinates coordinates, Orientation orientation) {
        Coordinates nextField = coordinates.getNext(orientation);
        return isFieldOccupied(nextField);
    }

    /**
     * Check if the field is occupied by a Roboter
     */
    public boolean isFieldOccupied(Coordinates coordinates) {
        return playerManager.getPlayer(coordinates) != null;
    }

    /**
     * Checks if player is on Pit or end of board, reboots him and sends him to Restart Point
     */
    public void checkForPitOrEndOfBoard(Player player) {
        List<BoardElement> cell = board.getElement(player.getRobot().getPosition());
        // player fell off board
        if (cell == null) {
            // check which board the player fell off to determine restart point
            Coordinates fieldToCheck = player.getRobot().getLastPosition();
            BoardElement boardElementToCheck = board.getElement(fieldToCheck).get(0);
            sendToRestartPoint(player, boardElementToCheck.getIsOnBoard());
            return;
        }
        for (BoardElement boardElement : board.getElement(player.getRobot().getPosition())) {
            // player fell in pit
            if (boardElement instanceof Pit pit) {
                Boards currentBoard = pit.getIsOnBoard();
                sendToRestartPoint(player, currentBoard);
                return;
            }
        }
    }

    /**
     * sends player to restart point of board and reboots
     */
    public void sendToRestartPoint(Player player, Boards currentBoard) {
        //Board only has one Reboot
        if (board.isOneRebootOnly()) {
            for (Map.Entry<Coordinates, RestartPoint> entry : board.getListReboots().entrySet()) {
                rebootOne(player, entry.getKey(), entry.getValue().getOrientationFacing());
                return;
            }
        }
        // if player dies on start board, the restart point is equivalent to his starting position
        if (currentBoard == Boards.START_A || currentBoard == Boards.START_B) {
            //check if his startingPosition is taken
            Coordinates position = player.getRobot().getStartingPoint();
            rebootOne(player, position, board.getPriorityAntenna().getOrientation());
            return;
        }
        //find restart point on board the robot died on
        for (Map.Entry<Coordinates, RestartPoint> entry : board.getListReboots().entrySet()) {
            RestartPoint reboot = entry.getValue();
            if (reboot.getIsOnBoard() == currentBoard) {
                rebootOne(player, entry.getKey(), reboot.getOrientationFacing());
                return;
            }
        }

    }

    /**
     * put player in reboot state and add two spam cards to his discard pile
     */
    private void rebootOne(Player player, Coordinates position, Orientation toPush) {
        //check if Point is taken and robots needs to be pushed
        if (isFieldOccupied(position)) {
            Player occupyingPlayer = playerManager.getPlayer(position);
            activateCard.moveOneForward(occupyingPlayer, toPush);
        }
        //check if field is clear
        if (!isFieldOccupied(position)) {
            rebootTwo(player, position);
            return;
        }
        //search for empty StartingPoint
        for (Coordinates startingPoint : board.getListStartingFields()) {
            if (!isFieldOccupied(startingPoint)) {
                rebootTwo(player, startingPoint);
                return;
            }
        }

    }

    private void rebootTwo(Player player, Coordinates position) {
        Robot robot = player.getRobot();
        robot.setPosition(position.getCopy());
        robot.setDirectionFacing(Orientation.top);
        robot.reboot();
        activateCard.discardSpam(player, 2);
    }

    /**
     * tries to get the board element at the specified location, returns null if it couldn't be found
     *
     * @param targetClass musst be same as the expected return
     */
    public <B extends BoardElement> B getBoardElement(Coordinates position, Class<B> targetClass) {
        List<BoardElement> boardElementList = board.getElement(position);
        if (boardElementList == null) {
            return null;
        }
        for (BoardElement boardElement : boardElementList) {
            if (boardElement.getClass().equals(targetClass)) {
                return (B) boardElement;
            }
        }
        return null;
    }
}
