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
 * AI that chooses cards based on the shortest path to the next checkpoint
 * In-game: "Medium" Difficulty
 * @author Sara Ruckstuhl, Luise Donat
 */

public class AIShortestPath {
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

    public AIShortestPath() {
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
                        selectFirstFiveCardsWithShortestPathLeft(copyHandCards);
                    }
                });
            }
        });
    }

    /**
     * selects five cards which result in shortest path to the checkpoint without considering board elements or other robots.
     *
     * @param handCards 9 cards drawn from deck
     */
    private void selectFirstFiveCardsWithShortestPathLeft(List<Card> handCards) {
        indexOfPlayedCard = 0;
        if (freeRegisters.size() > 0) {
            roboX = database.getMyPlayer().getRobotCoordinates().getXAxis();
            roboY = database.getMyPlayer().getRobotCoordinates().getYAxis();
            robotOrientation = database.getMyPlayer().robotOrientationProperty().get();
            int iterations = 5;
            for (int i = 0; i < iterations; i++) {
                Orientation directionToMove;
                Orientation robotOrientation = database.getMyPlayer().robotOrientationProperty().getValue();
                List<Card> desiredTurningCards;
                directionToMove = determineMovingDirection(findActiveCheckpoint().getXAxis(), findActiveCheckpoint().getYAxis());
                // if robot has to change direction, determine turning card which should be added to register
                if (robotOrientation != directionToMove) {
                    desiredTurningCards = determineTurningCard(directionToMove);
                    Card turningCard = findBestTurningCard(desiredTurningCards, handCards);
                    addMovementOrTurning(turningCard, handCards);

                    // if robot already looks in right direction, moving cards should be added to register
                } else {
                    int distance = determineDistanceToCheckpoint(findActiveCheckpoint().getXAxis(), findActiveCheckpoint().getYAxis());
                    Card movementCard = findBestMovementCard(distance, handCards);
                    if (distance > 0) {
                        addMovementOrTurning(movementCard, handCards);
                    } else iterations += 1;
                }
            }

        }
    }

    private Coordinates findActiveCheckpoint() {
        Coordinates checkpoint = null;
        for (int i = 0; i < TileFactoryAI.getCheckpoints().size(); i++) {
            if (TileFactoryAI.getCheckpoints().get(i).getCount() == checkpointCount) {
                checkpoint = TileFactoryAI.getCheckpoints().get(i).getPosition();
            }
        }
        return checkpoint;
    }

    private void addMovementOrTurning(Card card, List<Card> handCards) {
        if (card != null) {
            findCardInHandCardsAndAdd(card, handCards);
            addMovement(card);
        } else {
            findRandomCardAndAdd(handCards);
        }
    }

    private Card findBestTurningCard(List<Card> desiredCards, List<Card> handCards) {
        for (Card desiredCard : desiredCards) {
            if (handCards.contains(desiredCard)) {
                return desiredCard;
            }
            if (cardBefore == desiredCard && handCards.contains(Card.Again)  && freeRegisters.getFirst() != 1) {
                return Card.Again;
            }
        }
        return null;
    }

    private Card findBestMovementCard(int distance, List<Card> handCards) {
        if (distance >= 3) {
            if (handCards.contains(Card.Again) && cardBefore == Card.MoveIII) return Card.Again;
            if (handCards.contains(Card.MoveIII)) return Card.MoveIII;
        }
        if (distance >= 2) {
            if (handCards.contains(Card.Again) && cardBefore == Card.MoveII) return Card.Again;
            if (handCards.contains(Card.MoveII)) return Card.MoveII;
        }
        if (distance >= 1) {
            if (handCards.contains(Card.Again) && cardBefore == Card.MoveI) return Card.Again;
            if (handCards.contains(Card.MoveI)) return Card.MoveI;
        }
        return null;
    }

    private void addMovement(Card movementCard) {
        int amount = 0;
        switch (movementCard) {
            case BackUp -> amount = -1;
            case MoveI -> amount = 1;
            case MoveII -> amount = 2;
            case MoveIII -> amount = 3;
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
    }

    private void findRandomCardAndAdd(List<Card> handCards) {
        List<Card> nonNullHandCards = handCards.stream().filter(Objects::nonNull).toList();
        while (true) {
            if (!nonNullHandCards.isEmpty()) {
                Random random = new Random();
                int index = random.nextInt(nonNullHandCards.size());
                Card randomCard = nonNullHandCards.get(index);
                int handCardIndex = handCards.indexOf(randomCard);
                if (!(randomCard == Card.Again) || !(freeRegisters.getFirst() == 1)) {
                    insertUSBAI(handCards.get(handCardIndex));
                    addMovement(randomCard);
                    cardBefore = randomCard;
                    handCards.set(handCardIndex, null);
                    break;
                }
            }
        }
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

    /**
     * Determines direction in which robot should move.
     */
    private Orientation determineMovingDirection( int checkpointX, int checkpointY) {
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

    private void insertUSBAI(Card cardName) {
        int registerIndex = freeRegisters.getFirst();
        chosenCards[registerIndex - 1] = cardName;
        // Inform the server about insertion.
        messageSender.sendSelectedCard(cardName, registerIndex);
        // Label register as filled.
        freeRegisters.removeFirst();
    }
}
