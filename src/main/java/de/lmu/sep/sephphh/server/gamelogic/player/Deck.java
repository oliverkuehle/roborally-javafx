package de.lmu.sep.sephphh.server.gamelogic.player;

import de.lmu.sep.sephphh.server.serverGUI.DataModel;
import de.lmu.sep.sephphh.server.socket.Sender;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.Utility;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;

import java.util.LinkedList;
import java.util.List;
import java.util.Stack;

/**
 * deck of a player
 *
 * @author Tobias
 */
public class Deck {
    private final Stack<Card> discardPile;
    private final Stack<Card> programmingDeck;

    public Deck() {
        this.discardPile = DeckBuilder.getNewDeck();
        this.programmingDeck = new Stack<>();
        shuffleDiscardDeck();
    }

    /**
     * get back list of drawn cards, can't draw more cards than on Programming Deck
     */
    public List<Card> tryDrawCards(int amount) {

        List<Card> cards = drawCards(Math.min(amount, programmingDeck.size()));
        DataModel.getInstance().update();
        return cards;
    }

    /**
     * gets a Card form the Deck and shuffles it if needed
     *
     * @param clientID of Player drawing a Card
     * @return drawn Card
     */
    public Card drawCard(int clientID) {
        if (programmingDeck.empty()) {
            shuffleDiscardDeck();
            Sender.send(AllWrapperCreator.createShuffleCoding(clientID));
        }
        Card card = programmingDeck.pop();
        DataModel.getInstance().update();
        return card;
    }

    /**
     * get back list of drawn cards
     */
    private List<Card> drawCards(int amount) {
        List<Card> result = new LinkedList<>();
        for (int i = 0; i < amount; i++) {
            result.add(programmingDeck.pop());
        }
        return result;
    }

    /**
     * discard list of cards
     *
     * @param cardList cards to be discarded
     */
    public void discardCards(List<Card> cardList) {
        discardPile.addAll(cardList);
        DataModel.getInstance().update();
    }

    /**
     * discards on card
     *
     * @param card card to be discarded
     */
    public void discardCard(Card card) {
        discardPile.add(card);
        DataModel.getInstance().update();
    }

    /**
     * shuffles the DiscardDeck and move it to the Programming Deck
     */
    public void shuffleDiscardDeck() {
        programmingDeck.addAll(discardPile);
        discardPile.clear();


        Card[] arrayDeck = new Card[programmingDeck.size()];
        for (int i = 0; i < arrayDeck.length; i++) {
            arrayDeck[i] = programmingDeck.pop();
        }
        Utility.arrayShuffle(arrayDeck);
        for (Card card : arrayDeck) {
            programmingDeck.push(card);
        }
        DataModel.getInstance().update();
    }

    /**
     * gets the discard pile, only used for info menu in server gui
     */
    public Stack<Card> getDiscardPile() {
        return discardPile;
    }

    /**
     * gets the programming pile, only used for info menu in server gui
     */
    public Stack<Card> getProgrammingDeck() {
        return programmingDeck;
    }

    /**
     * check if the programming deck is empty
     */
    public boolean isEmpty() {
        return programmingDeck.isEmpty();
    }
}
