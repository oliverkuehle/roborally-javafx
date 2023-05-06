package de.lmu.sep.sephphh.server.gamelogic.player;

import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.Pair;
import de.lmu.sep.sephphh.shared.Utility;

import java.util.Stack;

import static de.lmu.sep.sephphh.server.serverLogic.Constants.*;

/**
 * builds a deck
 *
 * @author Tobias
 */
public class DeckBuilder {

    /**
     * generates new deck
     * @return new deck
     */
    public static Stack<Card> getNewDeck(){
        Stack<Card> result = new Stack<>();
        for(Pair<Integer, Card> pair : CARD_AMOUNT_IN_DECK_OF_CARDS_IN_DECK){
            Utility.addMultiple(result, pair.second(), pair.first());
        }
        return result;
    }
}
