package de.lmu.sep.sephphh.shared.map;

import de.lmu.sep.sephphh.shared.BoardName;
import de.lmu.sep.sephphh.shared.Boards;
import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.Orientation;
import de.lmu.sep.sephphh.shared.boardelements.CheckPoint;
import de.lmu.sep.sephphh.shared.boardelements.RestartPoint;
import de.lmu.sep.sephphh.shared.map.wrapper.MapWrapper;
import de.lmu.sep.sephphh.shared.map.wrapper.Field;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

/**
 * For combining the different boards to the final playable map.
 * @author Mario Sögtrop
 */
public class MapCreator {
    public MapCreator() {
    }

    /**
     * Creates the full chosen map, see RoboRally Rules for different kinds of map. Use one of the following functions and add the restartpoints and checkpoints as values:
     * <ul>
     *     <li>{@link #createSimpleMap}</li>
     *     <li>{@link #createDoubleMap}</li>
     *     <li>{@link #createTripleMap}</li>
     *     <li>{@link #createQuadrupleMap}</li>
     * </ul>
     * @author Mario Sögtrop
     */
    public List<List<List<Field>>> createMap(BoardName boardName) throws Exception {
        Map<Coordinates, CheckPoint> checkPointMap = new HashMap<>();
        Map<Coordinates, RestartPoint> restartPointMap = new HashMap<>();
        switch (boardName) {
            case DizzyHighway -> {
                restartPointMap.put(new Coordinates(7,3), new RestartPoint(Orientation.bottom, Boards.FIVE_B));
                checkPointMap.put(new Coordinates(12,3), new CheckPoint(1, Boards.FIVE_B));
                return createSimpleMap(Boards.START_A, MapRotation.Clockwise, Boards.FIVE_B, MapRotation.Original, checkPointMap, restartPointMap, true);
            }
            case RiskyCrossing -> {
                Boards firstBoard = Boards.FIVE_A;
                restartPointMap.put(new Coordinates(4,9), new RestartPoint(Orientation.top, firstBoard));
                checkPointMap.put(new Coordinates(8,7), new CheckPoint(1, firstBoard));
                checkPointMap.put(new Coordinates(11,0), new CheckPoint(2, firstBoard));
                return createSimpleMap(Boards.START_A, MapRotation.Clockwise, firstBoard, MapRotation.Original, checkPointMap, restartPointMap, true);
            }
            case HighOctane -> {
                Boards firstBoard = Boards.FOUR_B;
                Boards startBoard = Boards.START_A;
                restartPointMap.put(new Coordinates(7,0), new RestartPoint(Orientation.left, firstBoard));
                checkPointMap.put(new Coordinates(12, 3), new CheckPoint(1, firstBoard));
                checkPointMap.put(new Coordinates(5, 6), new CheckPoint(2, firstBoard));
                return createSimpleMap(startBoard, MapRotation.Clockwise, firstBoard, MapRotation.Original, checkPointMap, restartPointMap, true);
            }
            case SprintCamp -> {
                Boards firstBoard = Boards.FIVE_A;
                restartPointMap.put(new Coordinates(12,0), new RestartPoint(Orientation.bottom, firstBoard));
                checkPointMap.put(new Coordinates(12, 8), new CheckPoint(1, firstBoard));
                checkPointMap.put(new Coordinates(5, 2), new CheckPoint(2, firstBoard));
                checkPointMap.put(new Coordinates(4,9), new CheckPoint(3, firstBoard));
                return createSimpleMap(Boards.START_B, MapRotation.Clockwise, firstBoard, MapRotation.Original, checkPointMap, restartPointMap, true);
            }
            case CorridorBlitz -> {
                Boards firstBoard = Boards.TWO_B;
                Boards startBoard = Boards.START_A;
                restartPointMap.put(new Coordinates(3, 5), new RestartPoint(Orientation.top, firstBoard));
                checkPointMap.put(new Coordinates(8, 1), new CheckPoint(1, firstBoard));
                checkPointMap.put(new Coordinates(9, 8), new CheckPoint(2, firstBoard));
                return createSimpleMap(startBoard, MapRotation.Clockwise, firstBoard, MapRotation.Original, checkPointMap, restartPointMap, true);
            }
            case Fractionation -> {
                Boards firstBoard = Boards.SIX_A;
                Boards startBoard = Boards.START_A;
                restartPointMap.put(new Coordinates(5,4), new RestartPoint(Orientation.right, firstBoard));
                checkPointMap.put(new Coordinates(12,9), new CheckPoint(1, firstBoard));
                checkPointMap.put(new Coordinates(12,0), new CheckPoint(2, firstBoard));
                checkPointMap.put(new Coordinates(9,9), new CheckPoint(3, firstBoard));
                return createSimpleMap(startBoard, MapRotation.Clockwise, firstBoard, MapRotation.Original, checkPointMap, restartPointMap, true);
            }
            case Burnout -> {
                Boards startBoard = Boards.START_B;
                Boards firstBoard = Boards.TWO_B;
                restartPointMap.put(new Coordinates(0,6), new RestartPoint(Orientation.right, startBoard));
                checkPointMap.put(new Coordinates(11,5), new CheckPoint(1, firstBoard));
                checkPointMap.put(new Coordinates(3,0), new CheckPoint(2, firstBoard));
                checkPointMap.put(new Coordinates(12,9), new CheckPoint(3, firstBoard));
                return createSimpleMap(startBoard, MapRotation.Clockwise, firstBoard, MapRotation.Clockwise, checkPointMap, restartPointMap, true);
            }
            case LostBearings -> {
                Boards startBoard = Boards.START_A;
                Boards firstBoard = Boards.ONE_A;
                restartPointMap.put(new Coordinates(0,0), new RestartPoint(Orientation.right, startBoard));
                checkPointMap.put(new Coordinates(11,4), new CheckPoint(1, firstBoard));
                checkPointMap.put(new Coordinates(4,5), new CheckPoint(2, firstBoard));
                checkPointMap.put(new Coordinates(8,2), new CheckPoint(3, firstBoard));
                checkPointMap.put(new Coordinates(8,7), new CheckPoint(4, firstBoard));
                return createSimpleMap(startBoard, MapRotation.Clockwise, firstBoard, MapRotation.Clockwise, checkPointMap, restartPointMap, true);
            }
            case PassingLane -> {
                Boards startBoard = Boards.START_B;
                Boards firstBoard = Boards.FOUR_B;
                Boards secondBoard = Boards.FIVE_B;
                restartPointMap.put(new Coordinates(10,9), new RestartPoint(Orientation.top, firstBoard));
                restartPointMap.put(new Coordinates(18,0), new RestartPoint(Orientation.bottom, secondBoard));
                checkPointMap.put(new Coordinates(17,3), new CheckPoint(1, secondBoard));
                checkPointMap.put(new Coordinates(6,6), new CheckPoint(2, firstBoard));
                checkPointMap.put(new Coordinates(22,7), new CheckPoint(3, secondBoard));
                return createDoubleMap(startBoard, MapRotation.Clockwise, firstBoard, MapRotation.CounterClockWise, secondBoard, MapRotation.Clockwise, checkPointMap, restartPointMap, true);
            }
            case Twister -> {
                Boards startBoard = Boards.START_A;
                Boards firstBoard = Boards.SIX_B;
                restartPointMap.put(new Coordinates(0,7), new RestartPoint(Orientation.right, startBoard));
                checkPointMap.put(new Coordinates(10,1), new CheckPoint(1, firstBoard));
                checkPointMap.put(new Coordinates(6,7), new CheckPoint(2, firstBoard));
                checkPointMap.put(new Coordinates(5,3), new CheckPoint(3, firstBoard));
                checkPointMap.put(new Coordinates(9,7), new CheckPoint(4, firstBoard));
                return createSimpleMap(startBoard, MapRotation.Clockwise, firstBoard, MapRotation.Upside_Down, checkPointMap, restartPointMap, true);
            }
            case DodgeThis -> {
                Boards startBoard = Boards.START_A;
                Boards firstBoard = Boards.FOUR_A;
                restartPointMap.put(new Coordinates(4,9), new RestartPoint(Orientation.top, firstBoard));
                checkPointMap.put(new Coordinates(8,6), new CheckPoint(1, firstBoard));
                checkPointMap.put(new Coordinates(12,9), new CheckPoint(2, firstBoard));
                checkPointMap.put(new Coordinates(8,3), new CheckPoint(3, firstBoard));
                return createSimpleMap(startBoard, MapRotation.Clockwise, firstBoard, MapRotation.Clockwise, checkPointMap, restartPointMap, true);
            }
            case ChopShopChallenge -> {
                Boards startBoard = Boards.START_A;
                Boards firstBoard = Boards.TWO_A;
                Boards secondBoard = Boards.THREE_A;
                restartPointMap.put(new Coordinates(4,9), new RestartPoint(Orientation.right, firstBoard));
                restartPointMap.put(new Coordinates(15,0), new RestartPoint(Orientation.left, secondBoard));
                checkPointMap.put(new Coordinates(6,6), new CheckPoint(1, firstBoard));
                checkPointMap.put(new Coordinates(10,4), new CheckPoint(2, firstBoard));
                checkPointMap.put(new Coordinates(14,7), new CheckPoint(3, secondBoard));
                checkPointMap.put(new Coordinates(22,1), new CheckPoint(4, secondBoard));
                checkPointMap.put(new Coordinates(17,3), new CheckPoint(5, secondBoard));
                checkPointMap.put(new Coordinates(22,9), new CheckPoint(6, secondBoard));
                return createDoubleMap(startBoard, MapRotation.Clockwise, firstBoard, MapRotation.Upside_Down, secondBoard, MapRotation.Upside_Down, checkPointMap, restartPointMap, true);
            }
            case Undertow -> {
                Boards startBoard = Boards.START_B;
                Boards firstBoard = Boards.THREE_A;
                Boards secondBoard = Boards.ONE_A;
                Boards thirdBoard = Boards.FOUR_A;
                restartPointMap.put(new Coordinates(4,2), new RestartPoint(Orientation.right, firstBoard));
                restartPointMap.put(new Coordinates(3,16), new RestartPoint(Orientation.top, secondBoard));
                restartPointMap.put(new Coordinates(17,14), new RestartPoint(Orientation.top, thirdBoard));
                checkPointMap.put(new Coordinates(8,1), new CheckPoint(1, firstBoard));
                checkPointMap.put(new Coordinates(22,8), new CheckPoint(2, thirdBoard));
                checkPointMap.put(new Coordinates(8,16), new CheckPoint(3, secondBoard));
                checkPointMap.put(new Coordinates(5,11), new CheckPoint(4, secondBoard));
                checkPointMap.put(new Coordinates(20,13), new CheckPoint(5, thirdBoard));
                return createTripleMap(startBoard, MapRotation.Clockwise, firstBoard, MapRotation.Upside_Down, secondBoard, MapRotation.Upside_Down, thirdBoard, MapRotation.Upside_Down, checkPointMap, restartPointMap, false);
            }
            case HeavyMergeArea -> {
                Boards startBoard = Boards.START_A;
                Boards firstBoard = Boards.ONE_B;
                restartPointMap.put(new Coordinates(12,7), new RestartPoint(Orientation.left, startBoard));
                checkPointMap.put(new Coordinates(2,9), new CheckPoint(1, firstBoard));
                checkPointMap.put(new Coordinates(6,4), new CheckPoint(2, firstBoard));
                checkPointMap.put(new Coordinates(9,9), new CheckPoint(3, firstBoard));
                checkPointMap.put(new Coordinates(0,0), new CheckPoint(4, firstBoard));
                return createSimpleMap(startBoard, MapRotation.CounterClockWise, firstBoard, MapRotation.CounterClockWise, checkPointMap, restartPointMap, false);
            }
            case DeathTrap -> {
                Boards startBoard = Boards.START_A;
                Boards firstBoard = Boards.TWO_A;
                restartPointMap.put(new Coordinates(12,9), new RestartPoint(Orientation.left, startBoard));
                checkPointMap.put(new Coordinates(1,7), new CheckPoint(1, firstBoard));
                checkPointMap.put(new Coordinates(4,4), new CheckPoint(2, firstBoard));
                checkPointMap.put(new Coordinates(7,8), new CheckPoint(3, firstBoard));
                checkPointMap.put(new Coordinates(8,2), new CheckPoint(4, firstBoard));
                checkPointMap.put(new Coordinates(0,1), new CheckPoint(5, firstBoard));
                return createSimpleMap(startBoard, MapRotation.CounterClockWise, firstBoard, MapRotation.Clockwise, checkPointMap, restartPointMap, false);
            }
            case Pilgrimage -> {
                Boards startBoard = Boards.START_A;
                Boards firstBoard = Boards.FIVE_B;
                Boards secondBoard = Boards.FOUR_B;
                Boards thirdBoard = Boards.ONE_B;
                restartPointMap.put(new Coordinates(5,5), new RestartPoint(Orientation.right, firstBoard));
                restartPointMap.put(new Coordinates(13,4), new RestartPoint(Orientation.right, secondBoard));
                restartPointMap.put(new Coordinates(23,9), new RestartPoint(Orientation.top, thirdBoard));
                checkPointMap.put(new Coordinates(7,1), new CheckPoint(1, firstBoard));
                checkPointMap.put(new Coordinates(13,8), new CheckPoint(2, secondBoard));
                checkPointMap.put(new Coordinates(21,4), new CheckPoint(3, thirdBoard));
                return createTripleMap(startBoard, MapRotation.Original, firstBoard, MapRotation.Original, secondBoard, MapRotation.CounterClockWise, thirdBoard, MapRotation.Clockwise, checkPointMap, restartPointMap, true);
            }
            case GearStripper -> {
                Boards firstBoard = Boards.THREE_B;
                Boards secondBoard = Boards.ONE_B;
                Boards startBoard = Boards.START_A;
                restartPointMap.put(new Coordinates(1,2), new RestartPoint(Orientation.right, firstBoard));
                restartPointMap.put(new Coordinates(10,9), new RestartPoint(Orientation.left, secondBoard));
                checkPointMap.put(new Coordinates(1,6), new CheckPoint(1, firstBoard));
                checkPointMap.put(new Coordinates(19,1), new CheckPoint(2, secondBoard));
                checkPointMap.put(new Coordinates(5,3), new CheckPoint(3, firstBoard));
                return createDoubleMap(startBoard, MapRotation.Original, firstBoard, MapRotation.Original, secondBoard, MapRotation.CounterClockWise, checkPointMap, restartPointMap, false);
            }
            case ExtraCrispy -> {
                Boards firstBoard = Boards.FOUR_A;
                Boards startBoard = Boards.START_A;
                restartPointMap.put(new Coordinates(0,0), new RestartPoint(Orientation.right, startBoard));
                checkPointMap.put(new Coordinates(10,2), new CheckPoint(1, firstBoard));
                checkPointMap.put(new Coordinates(5,7), new CheckPoint(2, firstBoard));
                checkPointMap.put(new Coordinates(10,7), new CheckPoint(3, firstBoard));
                checkPointMap.put(new Coordinates(5,2), new CheckPoint(4, firstBoard));
                return createSimpleMap(startBoard, MapRotation.Clockwise, firstBoard, MapRotation.Upside_Down, checkPointMap, restartPointMap, true);
            }
            case BurnRun -> {
                Boards startBoard = Boards.START_B;
                Boards firstBoard = Boards.FIVE_A;
                Boards secondBoard = Boards.ONE_A;
                Boards thirdBoard = Boards.FOUR_B;
                Boards fourthBoard = Boards.SIX_A;
                restartPointMap.put(new Coordinates(12,9), new RestartPoint(Orientation.top, firstBoard));
                restartPointMap.put(new Coordinates(20,0), new RestartPoint(Orientation.left, secondBoard));
                restartPointMap.put(new Coordinates(3,11), new RestartPoint(Orientation.right, thirdBoard));
                restartPointMap.put(new Coordinates(13,19), new RestartPoint(Orientation.top, fourthBoard));
                checkPointMap.put(new Coordinates(7,19), new CheckPoint(1, thirdBoard));
                checkPointMap.put(new Coordinates(17,16), new CheckPoint(2, fourthBoard));
                checkPointMap.put(new Coordinates(19,1), new CheckPoint(3, secondBoard));
                checkPointMap.put(new Coordinates(7,3), new CheckPoint(4, firstBoard));
                checkPointMap.put(new Coordinates(5,12), new CheckPoint(5, thirdBoard));
                checkPointMap.put(new Coordinates(20,12), new CheckPoint(6, fourthBoard));
                return createQuadrupleMap(startBoard, MapRotation.Clockwise, firstBoard, MapRotation.Upside_Down, secondBoard, MapRotation.Upside_Down, thirdBoard, MapRotation.Original, fourthBoard, MapRotation.Original, checkPointMap, restartPointMap);
            }
        }
        return null;
    }

    /**
     * Creates a simple map containing one start board and one game board.
     * @param startOnLeft If true: start board is on the left side, if false: start board is on the right side
     * @author Mario Sögtrop
     */
    private List<List<List<Field>>> createSimpleMap(Boards startBoardName, MapRotation startRotation, Boards boardName, MapRotation boardRotation, Map<Coordinates, CheckPoint> checkPointMap, Map<Coordinates, RestartPoint> restartPointMap, boolean startOnLeft) throws Exception {
        List<List<List<Field>>> xListStartBoard = getBoard(startBoardName);
        List<List<List<Field>>> xListGameBoard = getBoard(boardName);

        xListStartBoard = createRotatedMap(xListStartBoard, startRotation);
        xListGameBoard = createRotatedMap(xListGameBoard, boardRotation);

        List<List<List<Field>>> xListWholeBoard = new ArrayList<>();
        if (startOnLeft) {
            xListWholeBoard.addAll(xListStartBoard);
            xListWholeBoard.addAll(xListGameBoard);
        }
        else {
            xListWholeBoard.addAll(xListGameBoard);
            xListWholeBoard.addAll(xListStartBoard);
        }

        addCheckPoints(xListWholeBoard, checkPointMap);
        addRestartPoints(xListWholeBoard, restartPointMap);

        return xListWholeBoard;
    }

    /**
     * Creates a double map containing one start board and two game boards in a row.
     * @param isLongMap If true: start board is on the left side, if false: start board is on the bottom of the first and second board
     * @author Mario Sögtrop
     */
    private List<List<List<Field>>> createDoubleMap(Boards startBoardName, MapRotation startRotation, Boards firstBoardName, MapRotation firstBoardRotation, Boards secondBoardName, MapRotation secondBoardRotation, Map<Coordinates, CheckPoint> checkPointMap, Map<Coordinates, RestartPoint> restartPointMap, boolean isLongMap) throws Exception {
        List<List<List<Field>>> xListStartBoard = getBoard(startBoardName);
        List<List<List<Field>>> xListFirstGameBoard = getBoard(firstBoardName);
        List<List<List<Field>>> xListSecondGameBoard = getBoard(secondBoardName);

        xListStartBoard = createRotatedMap(xListStartBoard, startRotation);
        xListFirstGameBoard = createRotatedMap(xListFirstGameBoard, firstBoardRotation);
        xListSecondGameBoard = createRotatedMap(xListSecondGameBoard, secondBoardRotation);

        List<List<List<Field>>> xListWholeBoard = new ArrayList<>();
        if (isLongMap) {
            xListWholeBoard.addAll(xListStartBoard);
            xListWholeBoard.addAll(xListFirstGameBoard);
            xListWholeBoard.addAll(xListSecondGameBoard);
        }
        else {
            xListWholeBoard.addAll(xListFirstGameBoard);
            xListWholeBoard.addAll(xListSecondGameBoard);
            for (int i = 0; i < xListWholeBoard.size(); i++) {
                if (i<5 || i>14) {
                    addNullCells(xListWholeBoard.get(i), 3);
                }
                else {
                    xListWholeBoard.get(i).addAll(xListStartBoard.get(i-5));
                }
            }
        }
        addCheckPoints(xListWholeBoard, checkPointMap);
        addRestartPoints(xListWholeBoard, restartPointMap);

        return xListWholeBoard;
    }

    /**
     * Creates a triple map containing one start board and three game boards. Order: see Map "Pilgrimage" as Example
     * @param isLine true: long map with three maps in a line; false: triangular map
     * @author Mario Sögtrop
     */
    private List<List<List<Field>>> createTripleMap(Boards startBoardName, MapRotation startRotation, Boards firstBoardName, MapRotation firstBoardRotation,
                                 Boards secondBoardName, MapRotation secondBoardRotation, Boards thirdBoardName, MapRotation thirdBoardRotation,
                                 Map<Coordinates, CheckPoint> checkPointMap, Map<Coordinates, RestartPoint> restartPointMap, boolean isLine) throws Exception {
        List<List<List<Field>>> xListStartBoard = getBoard(startBoardName);
        List<List<List<Field>>> xListFirstGameBoard = getBoard(firstBoardName);
        List<List<List<Field>>> xListSecondGameBoard = getBoard(secondBoardName);
        List<List<List<Field>>> xListThirdGameBoard = getBoard(thirdBoardName);

        xListStartBoard = createRotatedMap(xListStartBoard, startRotation);
        xListFirstGameBoard = createRotatedMap(xListFirstGameBoard, firstBoardRotation);
        xListSecondGameBoard = createRotatedMap(xListSecondGameBoard, secondBoardRotation);
        xListThirdGameBoard = createRotatedMap(xListThirdGameBoard, thirdBoardRotation);

        List<List<List<Field>>> xListWholeBoard = new ArrayList<>();

        if(isLine) {
            xListWholeBoard.addAll(xListFirstGameBoard);
            xListWholeBoard.addAll(xListSecondGameBoard);
            xListWholeBoard.addAll(xListThirdGameBoard);
            for (int i = 0; i < xListWholeBoard.size(); i++) {
                if (i<10 || i>19) {
                    addNullCells(xListWholeBoard.get(i), 3);
                }
                else {
                    xListWholeBoard.get(i).addAll(xListStartBoard.get(i-10));
                }
            }
        }
        //Triangular
        else {
            //StartBoard section
            createTripleMapSection(xListStartBoard, xListWholeBoard);
            //middle section
            for (int i = 0; i<xListFirstGameBoard.size(); i++) {
                List<List<Field>> column = new ArrayList<>();
                column.addAll(xListFirstGameBoard.get(i));
                column.addAll(xListSecondGameBoard.get(i));
                xListWholeBoard.add(column);
            }
            //final section
            createTripleMapSection(xListThirdGameBoard, xListWholeBoard);
        }
        addCheckPoints(xListWholeBoard, checkPointMap);
        addRestartPoints(xListWholeBoard, restartPointMap);

        return xListWholeBoard;
    }

    /**
     * Adds one board after adding 5 nulls above and below the map (used for the triangular map)
     * @param xListGameBoard the board to be added
     * @param xListWholeBoard the complete board until now
     * @author Mario Sögtrop
     */
    private void createTripleMapSection(List<List<List<Field>>> xListGameBoard, List<List<List<Field>>> xListWholeBoard) {
        for (List<List<Field>> originalColumn : xListGameBoard) {
            List<List<Field>> columnToAdd = new ArrayList<>();
            addNullCells(columnToAdd, 5);
            columnToAdd.addAll(originalColumn);
            addNullCells(columnToAdd, 5);
            xListWholeBoard.add(columnToAdd);
        }
    }


    /**
     * Creates a quadruple map containing one start board and three game boards. Numbering order: top left -> top right -> lower left -> lower right
     * @author Mario Sögtrop
     */
    private List<List<List<Field>>> createQuadrupleMap(Boards startBoardName, MapRotation startRotation, Boards firstBoardName, MapRotation firstBoardRotation,
                                    Boards secondBoardName, MapRotation secondBoardRotation, Boards thirdBoardName, MapRotation thirdBoardRotation,
                                    Boards fourthBoardName, MapRotation fourthMapRotation, Map<Coordinates, CheckPoint> checkPointMap, Map<Coordinates, RestartPoint> restartPointMap) throws Exception {

        List<List<List<Field>>> xListStartBoard = getBoard(startBoardName);
        List<List<List<Field>>> xListFirstGameBoard = getBoard(firstBoardName);
        List<List<List<Field>>> xListSecondGameBoard = getBoard(secondBoardName);
        List<List<List<Field>>> xListThirdGameBoard = getBoard(thirdBoardName);
        List<List<List<Field>>> xListFourthGameBoard = getBoard(fourthBoardName);

        xListStartBoard = createRotatedMap(xListStartBoard, startRotation);
        xListFirstGameBoard = createRotatedMap(xListFirstGameBoard, firstBoardRotation);
        xListSecondGameBoard = createRotatedMap(xListSecondGameBoard, secondBoardRotation);
        xListThirdGameBoard = createRotatedMap(xListThirdGameBoard, thirdBoardRotation);
        xListFourthGameBoard = createRotatedMap(xListFourthGameBoard, fourthMapRotation);

        List<List<List<Field>>> xListWholeBoard = new ArrayList<>();

        //Start section
        for (List<List<Field>> originalColumn : xListStartBoard) {
            addNullCells(originalColumn, 10);
            xListWholeBoard.add(originalColumn);
        }

        //Upper maps
        xListWholeBoard.addAll(xListFirstGameBoard);
        xListWholeBoard.addAll(xListSecondGameBoard);

        //Lower maps
        for (int i=0; i<xListThirdGameBoard.size();i++) {
            List<List<Field>> columnToAdd = xListThirdGameBoard.get(i);
            xListWholeBoard.get(i+3).addAll(columnToAdd);
        }
        for (int i=0; i<xListFourthGameBoard.size();i++) {
            List<List<Field>> columnToAdd = xListFourthGameBoard.get(i);
            xListWholeBoard.get(i+13).addAll(columnToAdd);
        }

        addCheckPoints(xListWholeBoard, checkPointMap);
        addRestartPoints(xListWholeBoard, restartPointMap);
        return xListWholeBoard;
    }

    private void addNullCells(List<List<Field>> column, int amount) {
        List<Field> nullCellList = new ArrayList<>();
        nullCellList.add(null);
        for (int i = 0; i < amount; i++) {
            column.add(nullCellList);
        }
    }

    private List<List<List<Field>>> getBoard(Boards boardName) throws Exception {
        String boardNameString = determineCurrentBoard(boardName);
        return MapWrapper.unwrapFromJson(readFileAsString("C:\\SEPHPRepo\\src\\main\\resources\\de\\lmu\\sep\\sephphh\\shared\\communication\\lobby\\jsons\\singleboards\\"+ boardNameString + ".json")).getGameMap();
    }

    private void addRestartPoints(List<List<List<Field>>> xListWholeBoard, Map<Coordinates, RestartPoint> restartPointMap) {
        for (Map.Entry<Coordinates, RestartPoint> entry : restartPointMap.entrySet()) {
            Coordinates currentCoordinate = entry.getKey();
            RestartPoint restartPoint = entry.getValue();
            String isOnBoard = determineCurrentBoard(restartPoint.getIsOnBoard());
            Field restartPointWrapper = new Field(FieldType.RestartPoint, isOnBoard, null, Collections.singletonList(restartPoint.getOrientationFacing()), null, null);

            List<Field> cell = xListWholeBoard.get(currentCoordinate.getXAxis()).get(currentCoordinate.getYAxis());
            Field currentFieldWrapper = cell.get(0);

            if (currentFieldWrapper.getType() == FieldType.Empty) {
                cell.clear();
            }
            xListWholeBoard.get(entry.getKey().getXAxis()).get(entry.getKey().getYAxis()).add(restartPointWrapper);
        }
    }

    private void addCheckPoints(List<List<List<Field>>> xListWholeBoard, Map<Coordinates, CheckPoint> checkPointMap) {
        for (Map.Entry<Coordinates, CheckPoint> entry : checkPointMap.entrySet()) {
            Coordinates currentCoordinate = entry.getKey();
            CheckPoint checkPoint = entry.getValue();
            String isOnBoard = determineCurrentBoard(checkPoint.getIsOnBoard());
            Field checkPointWrapper = new Field(FieldType.CheckPoint, isOnBoard, null, null, null, checkPoint.getCount());

            List<Field> cell = xListWholeBoard.get(currentCoordinate.getXAxis()).get(currentCoordinate.getYAxis());
            Field currentFieldWrapper = cell.get(0);

            if (currentFieldWrapper.getType() == FieldType.Empty) {
                cell.clear();
            }
            xListWholeBoard.get(currentCoordinate.getXAxis()).get(currentCoordinate.getYAxis()).add(checkPointWrapper);
        }
    }

    private String determineCurrentBoard(Boards isOnBoard) {
        String boardName;
        switch (isOnBoard) {
            case START_A -> boardName = "A";
            case ONE_A -> boardName = "1A";
            case TWO_A -> boardName = "2A";
            case THREE_A -> boardName = "3A";
            case FOUR_A -> boardName = "4A";
            case FIVE_A -> boardName = "5A";
            case SIX_A -> boardName = "6A";
            case START_B -> boardName = "B";
            case ONE_B -> boardName = "1B";
            case TWO_B -> boardName = "2B";
            case THREE_B -> boardName = "3B";
            case FOUR_B -> boardName = "4B";
            case FIVE_B -> boardName = "5B";
            case SIX_B -> boardName = "6B";
            default -> throw new Error("No board with the name " + isOnBoard);
        }
        return boardName;
    }

    /**
     * Gets the old map and returns the rotated version of it
     * @param oldMap the old map
     * @param rotation the desired rotation
     * @return the new rotated map
     * @author Mario Sögtrop
     */
    private List<List<List<Field>>> createRotatedMap(List<List<List<Field>>> oldMap, MapRotation rotation) {
        int oldMapXSize = oldMap.size();
        int oldMapYSize = oldMap.get(0).size();
        int newXSize = oldMapXSize;
        int newYSize = oldMapYSize;
        List<List<List<Field>>> xList = new ArrayList<>();
        switch (rotation) {
            case Clockwise, CounterClockWise -> {
                newXSize = oldMapYSize;
                newYSize = oldMapXSize;
            }
        }
        for (int x = 0; x<newXSize; x++) {
            List<List<Field>> yList = new ArrayList<>();
            for (int y = 0; y<newYSize; y++) {
                List<Field> currentCell = setTileListInNewCell(oldMap, rotation, x, y);
                currentCell = rotateTileList(currentCell, rotation);
                yList.add(currentCell);
            }
            xList.add(yList);
        }
        return  xList;
    }

    private List<Field> rotateTileList(List<Field> currentCell, MapRotation rotation) {
        List<Field> newFieldList = new ArrayList<>();
        for (Field field : currentCell) {
            List<Orientation> oldOrientationList = field.getOrientations();
            if (oldOrientationList != null) {
                field.setOrientations(createRotatedOrientationList(oldOrientationList, rotation));
            }
            newFieldList.add(field);
        }
        return newFieldList;
    }

    private List<Orientation> createRotatedOrientationList(List<Orientation> oldOrientationList, MapRotation rotation) {
        List<Orientation> rotatedOrientationList = new ArrayList<>();
            for (Orientation orientation : oldOrientationList) {
                if (orientation != Orientation.clockwise && orientation != Orientation.counterclockwise)
                switch (rotation) {
                    case Clockwise -> rotatedOrientationList.add(Orientation.getRight(orientation));
                    case Upside_Down -> rotatedOrientationList.add(Orientation.getOpposite(orientation));
                    case CounterClockWise -> rotatedOrientationList.add(Orientation.getLeft(orientation));
                    default -> rotatedOrientationList.add(orientation);
                }
                else {
                    rotatedOrientationList.add(orientation);
                }
            }
        return rotatedOrientationList;
    }

    /**
     * Gets the current x and y coordinate of the new map, and returns the corresponding tileList of the old map depending on the selected rotation
     * @param oldMap the old map
     * @param rotation the rotation
     * @param x the x coordinate of the new map
     * @param y the y coordinate of the new map
     * @return the corresponding tileList
     * @author Mario Sögtrop
     */
    private List<Field> setTileListInNewCell(List<List<List<Field>>> oldMap, MapRotation rotation, int x, int y) {
        int oldMapXSize = oldMap.size();
        int oldMapYSize = oldMap.get(0).size();
        switch (rotation) {
            case CounterClockWise -> {
                return oldMap.get(oldMapXSize - 1 - y).get(x);
            }
            case Upside_Down -> {
                return oldMap.get(oldMapXSize - 1 - x).get(oldMapYSize - 1 - y);
            }
            case Clockwise -> {
                return oldMap.get(y).get(oldMapYSize - 1 -x);
            }
            default -> {
                return oldMap.get(x).get(y);
            }
        }
    }

    private static String readFileAsString(String file) throws IOException {
        return new String(Files.readAllBytes(Paths.get(file)));
    }
}
