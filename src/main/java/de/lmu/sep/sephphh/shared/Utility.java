package de.lmu.sep.sephphh.shared;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

import static de.lmu.sep.sephphh.shared.Card.*;

/**
 * class with utility methods
 *
 * @author Tobias
 */
public class Utility {
    private static final List<Card> permanentCardsList = new LinkedList<>(Arrays.asList(AdminPrivilege, RearLaser));
    private static final List<Card> temporaryCardsList = new LinkedList<>(Arrays.asList(MemorySwap, SpamBlocker));
    private static final List<Card> damageList = new LinkedList<>(Arrays.asList(Spam, Trojan, Virus, Worm));

    /**
     * adds multiple elements to a list
     */
    public static <B> void addMultiple(List<B> list, B object, int count) {
        for (int i = 0; i < count; i++) {
            list.add(object);
        }
    }

    /**
     * shuffles an array
     */
    public static void arrayShuffle(Card[] arrayDeck) {
        Random randomGenerator = new Random();
        for (int i = 0; i < arrayDeck.length; i++) {
            int swapElementIndex = randomGenerator.nextInt(arrayDeck.length);
            Card swapElement = arrayDeck[swapElementIndex];
            arrayDeck[swapElementIndex] = arrayDeck[i];
            arrayDeck[i] = swapElement;
        }
    }

    /**
     * check if card is a permanent upgrade card
     */
    public static boolean isPermanentUpgrade(Card card) {
        return permanentCardsList.contains(card);
    }

    /**
     * check if a card is a temporary upgrade card
     */
    public static boolean isTemporaryUpgrade(Card card) {
        return temporaryCardsList.contains(card);
    }

    /**
     * check if a card is a damage card
     */
    public static boolean isDamageCard(Card card){
        return damageList.contains(card);
    }
}
