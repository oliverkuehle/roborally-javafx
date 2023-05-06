package de.lmu.sep.sephphh.client.aiLogic;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.communication.MessageSender;
import de.lmu.sep.sephphh.client.viewModel.mainStage.board.BoardBuilderAI;
import de.lmu.sep.sephphh.client.viewModel.mainStage.board.TileFactoryAI;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.Coordinates;
import javafx.collections.ObservableList;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

/**
 * Most simple AI that always chooses first five cards in deck
 * In-game: "Easy" Difficulty
 * @author Sara Ruckstuhl, Luise Donat
 */

public class AIFirstFive {
    MessageSender messageSender;
    Database database;
    BoardBuilderAI boardBuilderAI;
    LinkedList<Integer> freeRegisters = new LinkedList<>(Arrays.asList(1, 2, 3, 4, 5));
    Card[] chosenCards = new Card[5];
    int indexOfPlayedCard = 0;

    public AIFirstFive() {
        messageSender = MessageSender.getInstance();
        database = Database.getInstance();
    }

    /**
     * Adds listeners to certain properties which require actions from the AI
     */
    public void addListeners() {
        database.getMyPlayer().isRebootingProperty().addListener((observableValue, wasRebooting, isRebooting) -> {
            if (isRebooting) {
                messageSender.sendRebootDirection(TileFactoryAI.getAntennaOrientation());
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
                        selectAndSendFirstFiveProgrammingCards(receivedHandCards);
                    }
                });
            }
        });
    }

    /**
     * Selects first five of the nine given programming cards
     */
    private void selectAndSendFirstFiveProgrammingCards(ObservableList<Card> handCards) {
        // chooses first card, checking for again card
        indexOfPlayedCard = 0;
        if (freeRegisters.size() > 0) {
            int iterations = 5;
            for (int i = 0; i < iterations; i++) {
                Card card = handCards.get(i);
                if (card == Card.Again && freeRegisters.getFirst() == 1) {
                    iterations += 1;
                } else {
                    insertUSB(card);
                }
            }
        }
    }

    private void insertUSB(Card cardName) {
        int registerIndex = freeRegisters.getFirst();
        chosenCards[registerIndex - 1] = cardName;
        // Inform the server about insertion.
        messageSender.sendSelectedCard(cardName, registerIndex);
        // Label register as filled.
        freeRegisters.removeFirst();
    }

}
