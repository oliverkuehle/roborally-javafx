package de.lmu.sep.sephphh.server.gamelogic.gamecourse.activationPhase;

import de.lmu.sep.sephphh.server.gamelogic.player.Deck;
import de.lmu.sep.sephphh.server.gamelogic.player.Player;
import de.lmu.sep.sephphh.server.handlers.GameMessageHandler;
import de.lmu.sep.sephphh.server.serverGUI.DataModel;
import de.lmu.sep.sephphh.server.serverLogic.Constants;
import de.lmu.sep.sephphh.server.socket.Sender;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.Pair;
import de.lmu.sep.sephphh.shared.Utility;
import de.lmu.sep.sephphh.shared.communication.AllWrapper;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * class for managing draw decks for damage Cards
 *
 * @author Tobias
 */
public class DamageCardLogic {
    private static DamageCardLogic instance;
    private final GameMessageHandler gameMessageHandler = GameMessageHandler.getInstance();
    private final Map<Card, Pile> map;

    public static DamageCardLogic getInstance() {
        if (instance == null) {
            instance = new DamageCardLogic();
        }
        return instance;
    }

    private DamageCardLogic() {
        map = Constants.DAMAGE_CARD_MAP.stream()
                .collect(Collectors.toMap(Pair::second,pair -> new Pile(pair.first())));
    }

    /**
     * increases the amount of the specified Card in the pile by one
     */
    public void playCard(Card card) {
        map.get(card).increase();
        DataModel.getInstance().update();
    }

    /**
     * Tries to add Spam Cards to player discard deck
     */
    public void discardCard(Player player, Card card, int count) {
        Deck deck = player.getDeck();
        List<Card> cardDrawn = drawCards(player, card, count);
        deck.discardCards(cardDrawn);

        Sender.send(AllWrapperCreator.createDrawDamage(player.getID(), cardDrawn));
        DataModel.getInstance().update();
    }

    private List<Card> drawCards(Player player, Card card, int count) {
        List<Card> cardDrawn = new LinkedList<>();
        Pile pile = map.get(card);
        int cardsLeft = pile.amount;

        if (cardsLeft >= count) {
            Utility.addMultiple(cardDrawn, card, count);
            pile.decrease(count);
            return cardDrawn;
        }
        //if they are not enough cards first on all piles
        if (count >= getRemainingCards()) {
            for (Map.Entry<Card, Pile> entry : map.entrySet()) {
                Utility.addMultiple(cardDrawn, entry.getKey(), entry.getValue().amount);
            }
            return cardDrawn;
        }
        //add remaining cards first in pile
        Utility.addMultiple(cardDrawn, card, cardsLeft);
        pile.decrease(cardsLeft);
        int remaining = count - cardsLeft;

        List<Card> selectedDamage = getSelectedDamage(player, remaining);
        for (Card cardSelected : selectedDamage) {
            cardDrawn.addAll(drawCards(player, cardSelected, 1));
        }
        return cardDrawn;
    }

    private int getRemainingCards() {
        int result = 0;
        for (Pile pile : map.values()) {
            result += pile.amount;
        }
        return result;
    }

    private List<Card> getSelectedDamage(Player player, int remaining) {
        //get all non-empty piles
        List<Card> availablePiles = new LinkedList<>();
        for (Map.Entry<Card, Pile> entry : map.entrySet()) {
            if (entry.getValue().amount > 0) {
                availablePiles.add(entry.getKey());
            }
        }
        AllWrapper message = AllWrapperCreator.createPickDamage(remaining, availablePiles);
        Sender.sendToOne(message, player.getClientHandler());

        List<Card> selectedDamage;
        //receive "SelectedDamage" message
        if (player.isAi()) {
            selectedDamage = new LinkedList<>();
            selectedDamage.add(availablePiles.get(0));
        } else {
            selectedDamage = gameMessageHandler.getActivationPhaseMessageHandler().getSelectedDamage(player.getClientHandler());
            if (player.isAi()) {
                selectedDamage = new LinkedList<>();
                Utility.addMultiple(selectedDamage, availablePiles.get(0), remaining);
            }
        }
        //check if selected the second type of card
        for (Card cardSelected : selectedDamage) {
            if (!availablePiles.contains(cardSelected)) {
                Sender.sendToOne(AllWrapperCreator.createError("Not a pile to choose from"), player.getClientHandler());
                return getSelectedDamage(player, remaining);
            }
        }

        //check correct amount
        if (selectedDamage.size() != remaining) {
            Sender.sendToOne(AllWrapperCreator.createError("Choose wrong amount of cards"), player.getClientHandler());
            return getSelectedDamage(player, remaining);
        }

        return selectedDamage;
    }

    /**
     * getter
     */
    public Map<Card, Pile> getMap() {
        return map;
    }

    public static class Pile {
        private int amount;

        private Pile(int amount) {
            this.amount = amount;
        }

        private void increase() {
            amount++;
        }

        private void decrease(int count) {
            amount -= count;
        }

        public int getAmount() {
            return amount;
        }
    }

}
