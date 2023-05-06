package de.lmu.sep.sephphh.server.gamelogic.gamecourse.upgradePhase;

import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.Utility;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Stack;

import static de.lmu.sep.sephphh.shared.Card.*;

/**
 * track cards in upgrade deck
 *
 * @author Tobias
 */
public class UpgradeCardsPile {
    private static UpgradeCardsPile instance;
    private final Stack<Card> pile;

    public static UpgradeCardsPile getInstance() {
        if (instance == null) {
            instance = new UpgradeCardsPile();
        }
        return instance;
    }

    private UpgradeCardsPile() {
        pile = new Stack<>();
        createDeck();
    }

    /**
     * Draw the specified amount of cards from the deck
     * if the deck is empty it returns an empty list
     */
    public List<Card> drawCards(int amount) {
        List<Card> result = new LinkedList<>();
        for (int i = 0; i < amount; i++) {
            if (pile.empty()) {
                return result;
            }
            result.add(pile.pop());
        }
        return result;
    }

    private void createDeck() {
        Card[] cardTypes = {AdminPrivilege, RearLaser, MemorySwap, SpamBlocker};
        int amount = 10;

        for (Card card : cardTypes) {
            Utility.addMultiple(pile, card, amount);
        }
        shufflePile();
    }

    /**
     * shuffles the deck
     */
    private void shufflePile() {
        Card[] arrayDeck = new Card[pile.size()];
        for (int i = 0; i < arrayDeck.length; i++) {
            arrayDeck[i] = pile.get(i);
        }
        Utility.arrayShuffle(arrayDeck);
        pile.clear();
        pile.addAll(Arrays.asList(arrayDeck));
    }


}
