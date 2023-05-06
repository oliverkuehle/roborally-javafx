package de.lmu.sep.sephphh.server.gamelogic.gamecourse.activationPhase.boardUtility;

import de.lmu.sep.sephphh.server.gamelogic.board.Board;
import de.lmu.sep.sephphh.server.gamelogic.gamecourse.activationPhase.ActivateBoardElements;
import de.lmu.sep.sephphh.server.gamelogic.player.Player;
import de.lmu.sep.sephphh.server.gamelogic.player.PlayerManager;
import de.lmu.sep.sephphh.server.gamelogic.player.Robot;
import de.lmu.sep.sephphh.server.serverLogic.Constants;
import de.lmu.sep.sephphh.server.socket.Sender;
import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.Orientation;
import de.lmu.sep.sephphh.shared.Pair;
import de.lmu.sep.sephphh.shared.boardelements.BoardElement;
import de.lmu.sep.sephphh.shared.boardelements.CheckPoint;
import de.lmu.sep.sephphh.shared.boardelements.ConveyorBelt;
import de.lmu.sep.sephphh.shared.boardelements.Pit;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;
import de.lmu.sep.sephphh.shared.communication.AnimationType;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * push players and checkpoints along conveyor Belts
 *
 * @author Tobias
 */
public class Belts {
    private final PlayerManager playerManager;
    private final Board board;
    private final ActivateBoardElements activateBoardElements;
    private int phase;
    private List<Player> playersToPush;
    private Map<Player, Coordinates> playerPosition = new HashMap<>();
    /**
     * players standing on ConveyorBelts who can't move because Both robots would end their move on the same conveyor belt space
     */
    private final List<Player> playersStuck;


    public Belts(PlayerManager playerManager, Board board, ActivateBoardElements activateBoardElements) {
        this.playerManager = playerManager;
        this.board = board;
        this.activateBoardElements = activateBoardElements;
        playersStuck = new LinkedList<>();
    }

    /**
     * activates the Belt phase in the activation phase
     *
     * @param number specify the belt type, 1 for green and 2 for blue
     */
    public synchronized void activateBelt(int number) {
        phase = number;
        playersToPush = playerManager.getPlayer();
        playersStuck.clear();

        //filter players
        filterOne();
        filterTwo();

        int amountStuck = 0;
        while (amountStuck != playersStuck.size()) {
            amountStuck = playersStuck.size();
            filterThree();
        }


        for (int i = 0; i < phase; i++) {

            if (phase == 1) {
                Sender.send(AllWrapperCreator.createAnimation(AnimationType.GreenConveyorBelt));
            } else {
                Sender.send(AllWrapperCreator.createAnimation(AnimationType.BlueConveyorBelt));
            }

            for (Player player : playersToPush) {
                pushPlayer(player);
            }

            Map<Coordinates, CheckPoint> mapCheckPoints = new HashMap<>(board.getListCheckPoints());
            for (Map.Entry<Coordinates, CheckPoint> entry : mapCheckPoints.entrySet()) {
                pushCheckPoints(entry);
            }

            try {
                wait(Constants.TIME_BETWEEN_Action);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

    }

    private void pushPlayer(Player player) {
        Robot robot = player.getRobot();
        Coordinates position = robot.getPosition();
        Orientation facingTo;

        //push
        ConveyorBelt conveyorBelt = getBoardElement(position, ConveyorBelt.class);
        if (conveyorBelt != null && conveyorBelt.getSpeed() == phase) {
            facingTo = conveyorBelt.getOrientations().get(0);

            //checks if Roboter is Blocking end of Belt
            Coordinates nextSpot = position.getNext(facingTo);
            ConveyorBelt conveyorBeltNext = getBoardElement(nextSpot, ConveyorBelt.class);
            if (playerManager.getPlayer(nextSpot) != null && conveyorBeltNext == null) {
                return;
            }

            robot.move(facingTo);
            activateBoardElements.checkForPitOrEndOfBoard(player);
        } else {
            return;
        }

        //turn
        position = robot.getPosition();
        conveyorBelt = getBoardElement(position, ConveyorBelt.class); //next field
        if (conveyorBelt != null && conveyorBelt.getSpeed() == phase) {
            Orientation facingToTwo = conveyorBelt.getOrientations().get(0);
            if (facingToTwo.equals(Orientation.getLeft(facingTo))) {
                robot.turnLeft();
            } else if (facingToTwo.equals(Orientation.getRight(facingTo))) {
                robot.turnRight();
            }
        }
    }

    private void pushCheckPoints(Map.Entry<Coordinates, CheckPoint> entry) {
        Coordinates position = entry.getKey().getCopy();
        CheckPoint checkPoint = entry.getValue();
        ConveyorBelt conveyorBelt = getBoardElement(position, ConveyorBelt.class);
        if (conveyorBelt == null) {
            return; // not on checkpoint
        }
        if (conveyorBelt.getSpeed() != phase) {
            return; //false conveyor belt type
        }
        Orientation facing = conveyorBelt.getOrientations().get(0);
        position.setNext(facing);
        Pit pit = getBoardElement(position, Pit.class);
        if (pit != null) { // falls in pit
            Coordinates start = board.getMapStartedCheckpoint().get(checkPoint).getCopy();
            board.moveCheckpoint(entry.getKey(), start);
            Sender.send(AllWrapperCreator.createCheckpointMoved(checkPoint.getCount(), start));
        } else {
            board.moveCheckpoint(entry.getKey(), position);
            Sender.send(AllWrapperCreator.createCheckpointMoved(checkPoint.getCount(), position));
        }
    }

    /**
     * filter if Player is standing on corresponding ConveyorBelt
     */
    private void filterOne() {
        playersToPush = playersToPush.stream()
                .filter(player -> {
                    ConveyorBelt conveyorBelt = getBoardElement(player.getRobot().getPosition(), ConveyorBelt.class);
                    return conveyorBelt != null && conveyorBelt.getSpeed() == phase;
                }).toList();
    }

    /**
     * filter bases on if multiple Players would end up on the same Square
     */
    private void filterTwo() {
        //calculate all ending Points of all Players
        playerPosition = playersToPush.stream()
                .map(player -> {
                    Coordinates position = player.getRobot().getPosition();
                    //calculateEndPoint
                    for (int i = 0; i < phase; i++) {
                        ConveyorBelt conveyorBelt = getBoardElement(position, ConveyorBelt.class);
                        if (conveyorBelt != null && conveyorBelt.getSpeed() == phase) {
                            position.setNext(conveyorBelt.getOrientations().get(0));
                        }
                    }
                    return new Pair<>(player, position);
                }).collect(Collectors.toMap(Pair::first, Pair::second));

        //check if two Player are on the same field
        playersToPush = playerPosition.entrySet().stream()
                .filter(entry -> {
                    if (positionFree(entry, playerPosition)) {
                        return true;
                    } else {
                        playersStuck.add(entry.getKey());
                        return false;
                    }
                })
                .map(Map.Entry::getKey)
                .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * filter based on stuck player
     */
    private void filterThree() {
        List<Coordinates> blocked = playersStuck.stream()
                .map(player -> player.getRobot().getPosition())
                .toList();

        List<Player> playersToRemove = playersToPush.stream()
                .filter(player -> blocked.contains(playerPosition.get(player)))
                .toList();

        playersToPush.removeAll(playersToRemove);
        playersStuck.addAll(playersToRemove);
    }

    private boolean positionFree(Map.Entry<Player, Coordinates> entryToCheck, Map<Player, Coordinates> playerPosition) {
        Player currentPlayer = entryToCheck.getKey();
        Coordinates currentPosition = entryToCheck.getValue();

        return playerPosition.entrySet().stream()
                .allMatch(entry -> {
                    boolean sameField = currentPosition.equals(entry.getValue());
                    boolean samePlayer = currentPlayer.equals(entry.getKey());
                    return !sameField || samePlayer;
                });
    }

    private <B extends BoardElement> B getBoardElement(Coordinates position, Class<B> targetClass) {
        return activateBoardElements.getBoardElement(position, targetClass);
    }
}