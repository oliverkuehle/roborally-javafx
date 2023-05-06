package de.lmu.sep.sephphh.server;

import de.lmu.sep.sephphh.server.gamelogic.gamecourse.programmingPhase.HandCards;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.Coordinates;

import java.util.ArrayList;
import java.util.List;

/**
 * class defining action by robots under AI Control
 *
 * @author Tobias, Sara, Luise
 */
public class AI {

    /**
     * @return starting Point
     */
    public static Coordinates chooseStartingPoint(List<Coordinates> startingFields, List<Coordinates> startingFieldAlreadyTaken) {
        for (Coordinates startingField : startingFields) {
            if (!startingFieldAlreadyTaken.contains(startingField)) {
                return startingField;
            }
        }
        return null;
    }

    /**
     * @return cards for registers
     */
    public static List<Card> chooseRegisters(HandCards handCards) {
        List<Card> chosenCards = new ArrayList<>();
        int iterations = 5;
        for (int i = 0; i < iterations; i++) {
            Card card = handCards.getHandCards().get(i);
            if (card == Card.Again) {
                if (i != 0) {
                    chosenCards.add(card);
                } else {
                    iterations += 1;
                }
            } else {
                chosenCards.add(card);
            }
        }
        return chosenCards;
    }

}
