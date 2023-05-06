package de.lmu.sep.sephphh.server.gamelogic.player;

import de.lmu.sep.sephphh.shared.Card;

/**
 * manages a single register of a player
 *
 * @author Tobias
 */
public class Register {
    private Card card;

    /**
     * getter
     */
    public Card getCard() {
        return card;
    }

    /**
     * setter
     */
    public void setCard(Card card) {
        this.card = card;
    }

    /**
     * @return true, if this register is empty
     */
    public boolean isEmpty() {
        return card == null;
    }
}
