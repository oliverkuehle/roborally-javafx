package de.lmu.sep.sephphh.client.aiLogic;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.communication.MessageSender;
import de.lmu.sep.sephphh.client.viewModel.mainStage.board.BoardBuilderAI;
import de.lmu.sep.sephphh.client.viewModel.mainStage.board.TileFactoryAI;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.Orientation;

import java.util.*;

/**
 * Most advanced AI that chooses the shortest path while also considering the board elements
 * In-game: "Hard" Difficulty
 *
 * @author Sara Ruckstuhl, Luise Donat
 */

public class AIConsidersBoardElements {
    MessageSender messageSender;
    Database database;
    BoardBuilderAI boardBuilderAI;
    LinkedList<Integer> freeRegisters = new LinkedList<>(Arrays.asList(1, 2, 3, 4, 5));
    int roboX;
    int roboY;
    Card cardBefore;
    Orientation robotOrientation;
    Card[] chosenCards = new Card[5];

    int indexOfPlayedCard = 0;
    private int checkpointCount = 1;

    public AIConsidersBoardElements() {
        messageSender = MessageSender.getInstance();
        database = Database.getInstance();
    }

    /**
     * Adds listeners to certain properties which require actions from the AI
     */
    public void addListeners() {
        database.getMyPlayer().isRebootingProperty().addListener((observableValue, wasRebooting, isRebooting) -> {
            if (isRebooting) {
                messageSender.sendRebootDirection(determineMovingDirection(findActiveCheckpoint().getXAxis(), findActiveCheckpoint().getYAxis()));
            }
        });

        database.availableDamageCardsProperty().addListener((damageCards, oldAvailable, newAvailable) -> {
            if (!newAvailable.isEmpty()) {
                Card[] chosenDamageCards = new Card[database.getDamageCardAmountToChoose()];
                for (int i = 0; i < chosenDamageCards.length; i++) {
                    chosenDamageCards[i] = newAvailable.get(0);
                }
                messageSender.sendSelectedDamage(List.of(chosenDamageCards));
            }
        });

        database.currentCheckpointProperty().addListener((checkpoint, oldCheckpoint, newCheckpoint) -> checkpointCount = newCheckpoint.intValue());

        database.gameBoardProperty().addListener((gameBoard, noGameBoard, newGameBoard) -> {
            if (newGameBoard != null) {
                boardBuilderAI = new BoardBuilderAI(newGameBoard);
            }
        });

        database.turnActiveProperty().addListener((turn, turnOld, turnNew) -> {
            switch (database.getGamePhase()) {
                case SetupPhase -> {
                    if (turnNew) {
                        Coordinates chosenStartingPoint = AILogic.chooseStartingField();
                        messageSender.sendSetStartingPoint(chosenStartingPoint.getXAxis(), chosenStartingPoint.getYAxis());
                        roboX = chosenStartingPoint.getXAxis();
                        roboY = chosenStartingPoint.getYAxis();
                        database.setTurnActive(false);
                    }
                }
                case UpgradePhase -> {
                    if (turnNew) {
                        messageSender.sendBuyUpgrade(false, null);
                        database.setTurnActive(false);
                    }
                }
                case ActivationPhase -> {
                    if (turnNew) {
                        messageSender.sendPlayCard(chosenCards[indexOfPlayedCard]);
                        indexOfPlayedCard += 1;
                        database.setTurnActive(false);
                    }
                }
            }
        });
        database.gamePhaseProperty().addListener((gamePhase, oldGamePhase, newGamePhase) -> {
            if (newGamePhase == Database.GamePhase.ProgrammingPhase) {
                database.programmingCardsInHandProperty().addListener((observableValue, oldHandCards, receivedHandCards) -> {
                    if (receivedHandCards.isEmpty())
                        freeRegisters = new LinkedList<>(Arrays.asList(1, 2, 3, 4, 5));
                    if (receivedHandCards.size() == 9 && freeRegisters.size() == 5) {
                        List<Card> copyHandCards = new ArrayList<>(receivedHandCards);
                        selectFiveCardsConsideringWalls(copyHandCards);
                    }
                });
            }
        });
    }

    /**
     * Selects five of the nine given programming cards, while considering
     * 1. Shortest path to the active checkpoint
     * 2. Board Elements (Wall, Antenna, Pits, End of Board, Movement and rotation of Gears and Conveyor Belts)
     */
    private void selectFiveCardsConsideringWalls(List<Card> handCards) {
        indexOfPlayedCard = 0;
        if (freeRegisters.size() > 0) {
            roboX = database.getMyPlayer().getRobotCoordinates().getXAxis();
            roboY = database.getMyPlayer().getRobotCoordinates().getYAxis();
            robotOrientation = database.getMyPlayer().robotOrientationProperty().get();
            for (int i = 0; i < 5; i++) {
                Orientation directionToMove = determineMovingDirection(findActiveCheckpoint().getXAxis(), findActiveCheckpoint().getYAxis());
                while (true) {
                    if (getNonBlockingDirections().contains(directionToMove)) {
                        avoidWall(directionToMove, handCards);
                        break;
                    } else if (getNonBlockingDirections().contains(Orientation.getRight(directionToMove))) {
                        if (robotOrientation == directionToMove) {
                            if (handCards.contains(Card.TurnLeft) && handCards.contains(Card.MoveI) && handCards.contains(Card.TurnRight) && i < 3) {
                                addMovementOrTurning(Card.TurnRight, handCards);
                                addMovementOrTurning(Card.MoveI, handCards);
                                addMovementOrTurning(Card.TurnLeft, handCards);
                                i += 2;
                                if (handCards.contains(Card.MoveI) && i < 4) {
                                    Card movementCard = findBestMovementCard(determineDistanceToCheckpoint(findActiveCheckpoint().getXAxis(), findActiveCheckpoint().getYAxis()), handCards, new Coordinates(roboX, roboY));
                                    addMovementOrTurning(movementCard, handCards);
                                    i += 1;
                                }

                            }
                        } else if (robotOrientation == Orientation.getLeft(directionToMove)) {
                            if (handCards.contains(Card.TurnRight) && handCards.contains(Card.MoveI) && i < 4) {
                                addMovementOrTurning(Card.MoveI, handCards);
                                addMovementOrTurning(Card.TurnRight, handCards);
                                i += 1;
                                if (handCards.contains(Card.MoveI) && i < 4) {
                                    Card movementCard = findBestMovementCard(determineDistanceToCheckpoint(findActiveCheckpoint().getXAxis(), findActiveCheckpoint().getYAxis()), handCards, new Coordinates(roboX, roboY));
                                    addMovementOrTurning(movementCard, handCards);
                                    i += 1;
                                }
                            }
                        } else avoidWall(Orientation.getLeft(directionToMove), handCards);
                        break;
                    } else if (getNonBlockingDirections().contains(Orientation.getLeft(directionToMove))) {
                        if (robotOrientation == directionToMove) {
                            if (handCards.contains(Card.TurnRight) && handCards.contains(Card.MoveI) && handCards.contains(Card.TurnLeft) && i < 3) {
                                addMovementOrTurning(Card.TurnLeft, handCards);
                                addMovementOrTurning(Card.MoveI, handCards);
                                addMovementOrTurning(Card.TurnRight, handCards);
                                i += 2;
                                if (handCards.contains(Card.MoveI) && i < 4) {
                                    Card movementCard = findBestMovementCard(determineDistanceToCheckpoint(findActiveCheckpoint().getXAxis(), findActiveCheckpoint().getYAxis()), handCards, new Coordinates(roboX, roboY));
                                    addMovementOrTurning(movementCard, handCards);
                                    i += 1;
                                }
                            }
                        } else if (robotOrientation == Orientation.getLeft(directionToMove)) {
                            if (handCards.contains(Card.MoveI) && handCards.contains(Card.TurnRight) && i < 4) {
                                addMovementOrTurning(Card.MoveI, handCards);
                                addMovementOrTurning(Card.TurnRight, handCards);
                                i += 1;
                                if (handCards.contains(Card.MoveI) && i < 4) {
                                    Card movementCard = findBestMovementCard(determineDistanceToCheckpoint(findActiveCheckpoint().getXAxis(), findActiveCheckpoint().getYAxis()), handCards, new Coordinates(roboX, roboY));
                                    addMovementOrTurning(movementCard, handCards);
                                    i += 1;
                                }
                            }
                        } else avoidWall(Orientation.getRight(directionToMove), handCards);
                        break;
                    } else if (getNonBlockingDirections().contains(Orientation.getOpposite(directionToMove))) {
                        avoidWall(Orientation.getOpposite(directionToMove), handCards);
                        break;
                    }
                }
            }
        }
    }

    private boolean fieldIsConveyorBelt(Coordinates fieldToCheck) {
        for (int i = 0; i < TileFactoryAI.getConveyorBelts().size(); i++) {
            if (TileFactoryAI.getConveyorBelts().get(i).getPosition() == fieldToCheck) {
                return true;
            }
        }
        return false;
    }

    private void avoidWall(Orientation direction, List<Card> handCards) {
        Coordinates robotPosition = new Coordinates(roboX, roboY);
        if (robotOrientation != direction) {
            List<Card> desiredTurningCards = new ArrayList<>(determineTurningCard(direction));
            Card turningCard = findBestTurningCard(desiredTurningCards, handCards);
            addMovementOrTurning(turningCard, handCards);
        } else {
            int distance = determineDistanceToCheckpoint(findActiveCheckpoint().getXAxis(), findActiveCheckpoint().getYAxis());
            Card movementCard = findBestMovementCard(distance, handCards, robotPosition);
            addMovementOrTurning(movementCard, handCards);
        }
    }

    private Coordinates findActiveCheckpoint() {
        for (int i = 0; i < TileFactoryAI.getCheckpoints().size(); i++) {
            if (TileFactoryAI.getCheckpoints().get(i).getCount() == checkpointCount) {
                return TileFactoryAI.getCheckpoints().get(i).getPosition();
            }
        }
        return null;
    }

    /**
     * Returns a List of Orientations where no wall or pit is blocking the way
     */
    private List<Orientation> getNonBlockingDirections() {
        List<Orientation> nonBlockingDirections = new ArrayList<>(Arrays.asList(Orientation.top, Orientation.left, Orientation.bottom, Orientation.right));
        for (Orientation direction : Orientation.values()) {
            if (checkForWallBlocking(direction, roboX, roboY)) nonBlockingDirections.remove(direction);
        }
        return nonBlockingDirections;
    }

    /**
     * Checks if current field has walls which are blocking the directionToCheck
     */
    private boolean checkForWallBlocking(Orientation directionToCheck, int fieldX, int fieldY) {
        if ((fieldX >= 0 && fieldY >= 0) && (fieldX < database.getGameBoard().size() && fieldY < database.getGameBoard().get(0).size())) {
            if (TileFactoryAI.getBlockingWalls()[fieldX][fieldY] != null) {
                if (!TileFactoryAI.getBlockingWalls()[fieldX][fieldY].isEmpty()) {
                    for (int i = 0; i < TileFactoryAI.getBlockingWalls()[fieldX][fieldY].size(); i++) {
                        if (TileFactoryAI.getBlockingWalls()[fieldX][fieldY].get(i) == directionToCheck) {
                            return true;
                        }
                    }
                }
            }
        }
        return checkNextFieldForWallBlockingOrPit(directionToCheck, fieldX, fieldY);
    }

    /**
     * checks if next field contains a wall or pit
     */
    private boolean checkNextFieldForWallBlockingOrPit(Orientation directionToCheck, int fieldX, int fieldY) {
        int nextFieldX;
        int nextFieldY;
        Coordinates nextRobotCoords = new Coordinates(fieldX, fieldY).getNext(directionToCheck);
        if (nextRobotCoords != null) {
            nextFieldX = nextRobotCoords.getXAxis();
            nextFieldY = nextRobotCoords.getYAxis();
        } else return true;

        // don't know if condition is needed (only if fields that are not part of the board are not labeled as null)
        if ((nextFieldX >= 0 && nextFieldY >= 0) && (nextFieldX < database.getGameBoard().size() && nextFieldY < database.getGameBoard().get(0).size())) {
            if (BoardBuilderAI.getFieldsThatAreNull().contains(nextRobotCoords)) {
                return true;
            }
            if (TileFactoryAI.getAntennaPosition() == nextRobotCoords) {
                return true;
            }
            if (TileFactoryAI.getBlockingWalls()[nextFieldX][nextFieldY] != null) {
                if (!TileFactoryAI.getBlockingWalls()[nextFieldX][nextFieldY].isEmpty()) {
                    for (int i = 0; i < TileFactoryAI.getBlockingWalls()[nextFieldX][nextFieldY].size(); i++) {
                        if (Orientation.getOpposite(directionToCheck) == TileFactoryAI.getBlockingWalls()[nextFieldX][nextFieldY].get(i)) {
                            return true;
                        }
                    }
                }
            }
            return TileFactoryAI.getPits().contains(nextRobotCoords);
        }
        return false;
    }


    private Card findBestMovementCard(int distance, List<Card> handCards, Coordinates robotPosition) {
        Coordinates coordinatesToCheck = robotPosition;
        for (int i = 0; i < 2; i++) {
            coordinatesToCheck = coordinatesToCheck.getNext(robotOrientation);
            int nextFieldX = coordinatesToCheck.getXAxis();
            int nextFieldY = coordinatesToCheck.getYAxis();
            if (checkForWallBlocking(robotOrientation, nextFieldX, nextFieldY)) {
                if (i == 0 && handCards.contains(Card.MoveI) && distance >= 1) {
                    return Card.MoveI;
                } else if (i == 1 && distance >= 2) {
                    if (cardBefore == Card.MoveII && handCards.contains(Card.Again) && freeRegisters.getFirst() != 1) {
                        return Card.Again;
                    }
                    if (handCards.contains(Card.MoveII)) {
                        return Card.MoveII;
                    }
                }
            } else {
                if (distance >= 3) {
                    if (cardBefore == Card.MoveIII && handCards.contains(Card.Again) && freeRegisters.getFirst() != 1) {
                        return Card.Again;
                    }
                    if (handCards.contains(Card.MoveIII)) {
                        return Card.MoveIII;
                    }
                }
            }
        }
        return null;
    }


    private void addMovementOrTurning(Card card, List<Card> handCards) {
        if (card != null) {
            findCardInHandCardsAndAdd(card, handCards);
            if (card == Card.Again) {
                addMovement(cardBefore);
            } else addMovement(card);
        } else {
            findRandomCardAndAdd(handCards);
        }
    }

    private Card findBestTurningCard(List<Card> desiredCards, List<Card> handCards) {
        for (Card desiredCard : desiredCards) {
            if (handCards.contains(desiredCard)) {
                return desiredCard;
            }
            if (cardBefore == desiredCard && handCards.contains(Card.Again) && freeRegisters.getFirst() != 1) {
                return Card.Again;
            }
        }
        return null;
    }

    private void addMovement(Card movementCard) {
        boolean wallIsBlocking = false;
        boolean wallIsBlockingOpposite = false;
        if (checkForWallBlocking(robotOrientation, roboX, roboY)) wallIsBlocking = true;
        if (checkForWallBlocking(Orientation.getOpposite(robotOrientation), roboX, roboY))
            wallIsBlockingOpposite = true;
        int amount = 0;
        switch (movementCard) {
            case BackUp -> {
                if (!wallIsBlockingOpposite) amount = -1;
            }
            case MoveI -> {
                if (!wallIsBlocking) amount = 1;
            }
            case MoveII -> {
                if (!wallIsBlocking) amount = 2;
            }
            case MoveIII -> {
                if (!wallIsBlocking) amount = 3;
            }
            case TurnLeft -> robotOrientation = Orientation.getLeft(robotOrientation);
            case TurnRight -> robotOrientation = Orientation.getRight(robotOrientation);
            case UTurn -> robotOrientation = Orientation.getOpposite(robotOrientation);
        }
        if (amount != 0) {
            switch (robotOrientation) {
                case top -> roboY -= amount;
                case right -> roboX += amount;
                case left -> roboX -= amount;
                case bottom -> roboY += amount;
            }
        }
        updateMovementAfterActivationOfBoardElements();
    }

    private void updateMovementAfterActivationOfBoardElements() {
        boolean standsOnBelt = false;
        Coordinates roboCoords = new Coordinates(roboX, roboY);
        for (int i = 0; i < TileFactoryAI.getConveyorBelts().size(); i++) {
            if (roboCoords == TileFactoryAI.getConveyorBelts().get(i).getPosition()) {
                standsOnBelt = true;
                break;
            }
        }
        if (standsOnBelt) addMovementAndRotationOfBelts();
        updateRotationAfterActivateGear();
    }

    private void updateRotationAfterActivateGear() {
        Coordinates roboCoords = new Coordinates(roboX, roboY);
        for (int i = 0; i < TileFactoryAI.getGears().size(); i++) {
            if (roboCoords == TileFactoryAI.getGears().get(i).getPosition()) {
                if (TileFactoryAI.getGears().get(i).getRotation() == Orientation.clockwise) {
                    robotOrientation = Orientation.getRight(robotOrientation);
                } else {
                    robotOrientation = Orientation.getLeft(robotOrientation);
                }
            }
        }
    }

    private void addMovementAndRotationOfBelts() {
        Coordinates roboCoords = new Coordinates(roboX, roboY);
        Coordinates firstConveyor = null;
        Orientation facingTo = null;
        int speed = 1;
        for (int j = 0; j < speed; j++) {
            for (int i = 0; i < TileFactoryAI.getConveyorBelts().size(); i++) {
                if (roboCoords == TileFactoryAI.getConveyorBelts().get(i).getPosition()) {
                    speed = TileFactoryAI.getConveyorBelts().get(i).getSpeed();
                    firstConveyor = TileFactoryAI.getConveyorBelts().get(i).getPosition();
                    facingTo = TileFactoryAI.getConveyorBelts().get(i).getOrientations().get(0);
                    roboCoords = roboCoords.getNext(facingTo);
                }
            }
            if (firstConveyor == null) break;
            for (int i = 0; i < TileFactoryAI.getConveyorBelts().size(); i++) {
                if (firstConveyor.getNext(facingTo) == TileFactoryAI.getConveyorBelts().get(i).getPosition()) {
                    Orientation facingToTwo = TileFactoryAI.getConveyorBelts().get(i).getOrientations().get(0);
                    if (facingToTwo.equals(Orientation.getLeft(facingTo))) {
                        robotOrientation = Orientation.getLeft(robotOrientation);
                    } else if (facingToTwo.equals(Orientation.getRight(facingTo))) {
                        robotOrientation = Orientation.getRight(robotOrientation);
                    }
                }
            }
        }
        roboX = roboCoords.getXAxis();
        roboY = roboCoords.getYAxis();
    }

    /**
     * searches handCards for specific card, adds if present
     */
    private void findCardInHandCardsAndAdd(Card card, List<Card> handCards) {
        for (int i = 0; i < handCards.size(); i++) {
            if (handCards.get(i) == card) {
                insertUSBAI(handCards.get(i));
                cardBefore = card;
                handCards.set(i, null);
                break;
            }
        }
    }

    private void findRandomCardAndAdd(List<Card> handCards) {
        List<Card> nonNullHandCards = handCards.stream().filter(Objects::nonNull).toList();
        while (true) {
            if (!nonNullHandCards.isEmpty()) {
                Random random = new Random();
                int index = random.nextInt(nonNullHandCards.size());
                Card randomCard = nonNullHandCards.get(index);
                int handCardIndex = handCards.indexOf(randomCard);
                if (!(randomCard == Card.Again && freeRegisters.getFirst() == 1)) {
                    insertUSBAI(handCards.get(handCardIndex));
                    addMovement(randomCard);
                    cardBefore = randomCard;
                    handCards.set(handCardIndex, null);
                    return;
                }
            }
        }
    }

    private void insertUSBAI(Card cardName) {
        int registerIndex = freeRegisters.getFirst();
        chosenCards[registerIndex - 1] = cardName;
        // Inform the server about insertion.
        messageSender.sendSelectedCard(cardName, registerIndex);
        // Label register as filled.
        freeRegisters.removeFirst();
    }

    /**
     * Determines turning card(s) (Left, Right, U-Turn) which result in desired moving direction
     */
    private List<Card> determineTurningCard(Orientation directionToMove) {
        List<Card> possibleTurns = new ArrayList<>();
        if (robotOrientation == directionToMove) {
            possibleTurns.add(Card.TurnRight);
            possibleTurns.add(Card.TurnLeft);
            possibleTurns.add(Card.UTurn);
            possibleTurns.add(Card.BackUp);
        } else if (Orientation.getOpposite(directionToMove) == robotOrientation) {
            possibleTurns.add(Card.UTurn);
            possibleTurns.add(Card.TurnLeft);
            possibleTurns.add(Card.TurnRight);
        } else if (Orientation.getLeft(directionToMove) == robotOrientation) {
            possibleTurns.add(Card.TurnRight);
            possibleTurns.add(Card.UTurn);
            possibleTurns.add(Card.TurnLeft);
        } else if (Orientation.getRight(directionToMove) == robotOrientation) {
            possibleTurns.add(Card.TurnLeft);
            possibleTurns.add(Card.UTurn);
            possibleTurns.add(Card.TurnRight);
        }
        return possibleTurns;
    }


    private int determineDistanceToCheckpoint(int checkpointX, int checkpointY) {
        int xDiff = Math.abs(checkpointX - roboX);
        int yDiff = Math.abs(checkpointY - roboY);

        if (xDiff == 0) {
            return yDiff;
        } else if (yDiff == 0) {
            return xDiff;
        } else return Math.max(xDiff, yDiff);
    }

    /**
     * Determines direction in which robot should move.
     */
    private Orientation determineMovingDirection(int checkpointX, int checkpointY) {
        int xDiff = checkpointX - roboX;
        int yDiff = checkpointY - roboY;
        // Robot is in same row as checkpoint
        if (xDiff == 0) {
            if (yDiff < 0) return Orientation.top; // robot is below checkpoint --> move to the top
            else return Orientation.bottom; // robot is not below checkpoint --> move to the bottom
        }
        // Robot is in same column as checkpoint
        if (yDiff == 0) {
            if (xDiff > 0) return Orientation.right; // checkpoint is to the right of robot --> move right
            else return Orientation.left; // checkpoint is not to the right of robot --> move left
        }

        if (Math.abs(xDiff) >= Math.abs(yDiff)) {
            if (xDiff > 0) return Orientation.right;
            else return Orientation.left;
        } else if (Math.abs(xDiff) < Math.abs(yDiff)) {
            if (yDiff < 0) return Orientation.top;
            else return Orientation.bottom;
        }
        return Orientation.right;
    }
}
