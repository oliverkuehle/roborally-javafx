package de.lmu.sep.sephphh.server.gamelogic.board;

import de.lmu.sep.sephphh.shared.BoardName;
import de.lmu.sep.sephphh.shared.Boards;
import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.boardelements.*;
import de.lmu.sep.sephphh.shared.communication.lobby.GameStartedWrapper;
import de.lmu.sep.sephphh.shared.map.wrapper.Field;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * stores Information about the board
 *
 * @author Tobias
 */
public class Board {

    private Container[][] board;
    private final Map<Coordinates, CheckPoint> listCheckPoints; // maps Coordinates to Checkpoints
    private final Map<CheckPoint, Coordinates> mapStartedCheckpoint; // maps  CheckPoints to their starting Positions
    private final Map<Coordinates, RestartPoint> listReboots;
    private final List<Coordinates> listStartingFields;
    private Coordinates priorityAntenna;
    private Antenna antenna;
    private boolean oneRebootOnly; //when the Board has a Special Rule that any robots that reboot will reboot onto that reboot token
    private boolean hasGreenConveyorBelts = false;
    private boolean hasBlueConveyorBelts = false;
    private boolean hasPushPanels = false;
    private boolean hasGears = false;

    /**
     * constructor
     *
     * @param boardName specify which board is to be loaded in
     */
    public Board(BoardName boardName) {
        this.listCheckPoints = new HashMap<>();
        this.listReboots = new HashMap<>();
        this.listStartingFields = new LinkedList<>();
        this.mapStartedCheckpoint = new HashMap<>();
        createBoard(boardName);
        // check for oneRebootOnly
        for (RestartPoint restartPoint : listReboots.values()) {
            Boards boards = restartPoint.getIsOnBoard();
            oneRebootOnly = boards == Boards.START_A || boards == Boards.START_B;
            break;
        }
    }

    /**
     * builds a boards based on boards name given
     *
     * @param boardName the name of the board to be created
     */
    private void createBoard(BoardName boardName) {
        //create Map
        List<List<List<Field>>> map;
        try {
            map = new GameStartedWrapper(boardName).getGameMap();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        //initialize Board
        board = new Container[map.size()][map.get(0).size()];
        //convert List<List> to Matrix
        for (int i = 0; i < map.size(); i++) {
            List<List<Field>> yListMap = map.get(i);
            for (int j = 0; j < yListMap.size(); j++) {
                List<Field> fieldList = yListMap.get(j);
                //leere Felder
                if (fieldList.get(0) == null) {
                    board[i][j] = null;
                    continue;
                }
                board[i][j] = new Container();
                List<BoardElement> boardElementList = new LinkedList<>();
                for (Field field : fieldList) {
                    BoardElement boardElement = TransformField.transformField(field);
                    boardElementList.add(boardElement);
                    addToList(boardElement, new Coordinates(i, j));
                }
                board[i][j].inventory = boardElementList;
            }
        }
    }

    private void addToList(BoardElement boardElement, Coordinates position) {
        if (boardElement instanceof CheckPoint checkPoint) {
            listCheckPoints.put(position, checkPoint);
            mapStartedCheckpoint.put(checkPoint, position);
        } else if (boardElement instanceof RestartPoint restartPoint) {
            listReboots.put(position, restartPoint);
        } else if (boardElement instanceof StartingPoint) {
            listStartingFields.add(position);
        } else if (boardElement instanceof Antenna antenna1) {
            priorityAntenna = position;
            this.antenna = antenna1;
        } else if (boardElement instanceof ConveyorBelt conveyorBelt) {
            if (conveyorBelt.getSpeed() == 1) {
                hasGreenConveyorBelts = true;
            } else {
                hasBlueConveyorBelts = true;
            }
        } else if (boardElement instanceof PushPanel) {
            hasPushPanels = true;
        } else if (boardElement instanceof Gear) {
            hasGears = true;
        }
    }


    /**
     * returns a specific block of the board
     *
     * @param position the position we are interested in
     * @return the content at the specified position
     */
    public List<BoardElement> getElement(Coordinates position) {
        int x = position.getXAxis();
        int y = position.getYAxis();

        if (x < 0 || board.length <= x) {
            return null;
        }
        if (y < 0 || board[0].length <= y) {
            return null;
        }
        if (board[x][y] == null) {
            return null;
        }
        return board[x][y].inventory;
    }

    /**
     * moves a checkpoint from one position to another
     *
     * @param coordinatesOld the original coordinates of the checkpoint
     * @param coordinatesNew the new coordinates of the checkpoint
     */
    public void moveCheckpoint(Coordinates coordinatesOld, Coordinates coordinatesNew) {
        if (!listCheckPoints.containsKey(coordinatesOld)) {
            return;
        }
        CheckPoint checkPoint = listCheckPoints.get(coordinatesOld);
        listCheckPoints.remove(coordinatesOld);
        listCheckPoints.put(coordinatesNew, checkPoint);

        List<BoardElement> oldFieldList = board[coordinatesOld.getXAxis()][coordinatesOld.getYAxis()].inventory;
        List<BoardElement> newFieldList = board[coordinatesNew.getXAxis()][coordinatesNew.getYAxis()].inventory;
        oldFieldList.remove(checkPoint);
        newFieldList.add(checkPoint);
    }

    /**
     * @return a map mapping Coordinates to all RestartPoints
     */
    public Map<Coordinates, RestartPoint> getListReboots() {
        return listReboots;
    }

    /**
     * @return a map mapping Coordinates to all CheckPoints
     */
    public Map<Coordinates, CheckPoint> getListCheckPoints() {
        return listCheckPoints;
    }

    /**
     * @return a list containing the coordinates of all StartingFields
     */
    public List<Coordinates> getListStartingFields() {
        return listStartingFields;
    }

    /**
     * @return the coordinates of the priority antenna
     */
    public Coordinates getPriorityAntennaPosition() {
        return priorityAntenna;
    }

    /**
     * @return the only Antenna object on this board
     */
    public Antenna getPriorityAntenna() {
        return antenna;
    }

    /**
     * @return if it is a map with only one reboot on either starting Boards
     */
    public boolean isOneRebootOnly() {
        return oneRebootOnly;
    }

    /**
     * @return a map mapping every checkpoint to the coordinates it sits on
     */
    public Map<CheckPoint, Coordinates> getMapStartedCheckpoint() {
        return mapStartedCheckpoint;
    }

    /**
     * @return if the board contains green ConveyorBelts
     */
    public boolean isHasGreenConveyorBelts() {
        return hasGreenConveyorBelts;
    }

    /**
     * @return if the board contains blue ConveyorBelts
     */
    public boolean isHasBlueConveyorBelts() {
        return hasBlueConveyorBelts;
    }

    /**
     * @return if the board contains PushPanels
     */
    public boolean isHasPushPanels() {
        return hasPushPanels;
    }

    /**
     * @return if the board contains Gears
     */
    public boolean isHasGears() {
        return hasGears;
    }

    private static class Container {
        private List<BoardElement> inventory;

        public Container() {
            this.inventory = new LinkedList<>();
        }
    }
}
