package de.lmu.sep.sephphh.server.gamelogic.gamecourse.programmingPhase;

import de.lmu.sep.sephphh.server.gamelogic.player.Deck;
import de.lmu.sep.sephphh.server.gamelogic.player.Player;
import de.lmu.sep.sephphh.server.serverGUI.DataModel;
import de.lmu.sep.sephphh.server.serverLogic.Constants;
import de.lmu.sep.sephphh.server.socket.Sender;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * Manages  HandCards of one Player during  Programming Phase
 *
 * @author Tobias
 */
public class HandCards {
    private final List<Card> handCards;
    private final Player owner;

    public HandCards(Player owner) {
        this.handCards = new LinkedList<>();
        this.owner = owner;
    }

    /**
     * draw 9 Cards
     */
    public void drawCards() {
        do {
            tryDrawCards();
        } while (handCards.size() < Constants.CARDS_DRAWN);
        DataModel.getInstance().update();
    }

    private void tryDrawCards() {
        Deck deck = owner.getDeck();
        //Shuffle
        if (deck.isEmpty()) {
            deck.shuffleDiscardDeck();
            Sender.send(AllWrapperCreator.createShuffleCoding(owner.getID()));
        }
        //Draw  Cards
        int amount = Constants.CARDS_DRAWN - handCards.size();
        List<Card> cardsDrawn = deck.tryDrawCards(amount);
        handCards.addAll(cardsDrawn);
        //Send Cards to Player
        Sender.sendToOne(AllWrapperCreator.createYourCards(cardsDrawn), owner.getClientHandler());
        Sender.send(AllWrapperCreator.createNotYourCards(owner.getID(), handCards.size()));
    }

    /**
     * @return amount of hand cards
     */
    public int getSize() {
        return handCards.size();
    }

    /**
     * clear the hand cards and discard them onto the discard pile
     */
    public void clearHandCards() {
        owner.getDeck().discardCards(handCards);
        handCards.clear();
        DataModel.getInstance().update();
    }

    /**
     * check if the player has finished programming based on number of cards left in hand
     */
    public boolean isFinished() {
        return handCards.size() == 4;
    }

    /**
     * removes one card
     *
     * @return true if the hand cards contained the specified element
     */
    public boolean remove(Card card) {
        boolean result = handCards.remove(card);
        DataModel.getInstance().update();
        return result;
    }

    /**
     * removes all cards specified
     */
    public void removeAll(Collection<Card> cardsToRemove) {
        for (Card card : cardsToRemove) {
            remove(card);
        }
    }

    /**
     * add one card
     */
    public void add(Card card) {
        handCards.add(card);
        DataModel.getInstance().update();
    }

    /**
     * add all cards
     */
    public void addAll(Collection<Card> cards) {
        handCards.addAll(cards);
        DataModel.getInstance().update();
    }

    /**
     * Returns true if this list contains the specified element. More formally, returns true if and only if this list contains at least one element e such that Objects.equals(o, e).
     */
    public boolean contains(Card card) {
        return handCards.contains(card);
    }

    /**
     * get amount of spam cards in hand
     */
    public int getAmountSpam() {
        int result = 0;
        for (Card card : handCards) {
            if (card.equals(Card.Spam)) {
                result++;
            }
        }
        return result;
    }

    public List<Card> getHandCards() {
        return handCards;
    }

    /**
     * @return a copy of the handCardsList
     */
    public List<Card> getNewHandCards() {
        return new LinkedList<>(handCards);
    }
}
