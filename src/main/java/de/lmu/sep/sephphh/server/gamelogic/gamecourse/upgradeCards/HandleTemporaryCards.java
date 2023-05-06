package de.lmu.sep.sephphh.server.gamelogic.gamecourse.upgradeCards;

import de.lmu.sep.sephphh.server.gamelogic.gamecourse.activationPhase.DamageCardLogic;
import de.lmu.sep.sephphh.server.gamelogic.gamecourse.programmingPhase.HandCards;
import de.lmu.sep.sephphh.server.gamelogic.player.Deck;
import de.lmu.sep.sephphh.server.gamelogic.player.Player;
import de.lmu.sep.sephphh.server.socket.ClientHandler;
import de.lmu.sep.sephphh.server.socket.Sender;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;
import de.lmu.sep.sephphh.shared.communication.actions.ReturnCardsWrapper;
import de.lmu.sep.sephphh.shared.communication.gamecards.PlayCardWrapper;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * class used to handle temporary cards played by player
 *
 * @author Tobias
 */
public class HandleTemporaryCards {
    private static HandleTemporaryCards instance;
    private Map<Player, HandCards> handCardsMap;

    public static HandleTemporaryCards getInstance() {
        if (instance == null) {
            instance = new HandleTemporaryCards();
        }
        return instance;
    }

    private HandleTemporaryCards() {
    }


    /**
     * setter for hand cards map from programming phase
     */
    public void setHandCardsMap(Map<Player, HandCards> handCardsMap) {
        this.handCardsMap = handCardsMap;
    }

    /**
     * handle played temporary upgrade card (memory swap and spam blocker)
     */
    public void handlePlayCard(PlayCardWrapper wrapper, ClientHandler clientHandler) {
        if (handCardsMap == null) {
            return;
        }
        Card card = wrapper.getCard();
        Player player = clientHandler.getPlayer();
        if (card.equals(Card.SpamBlocker)) {
            handleSpamBlocker(player);
        } else if (card.equals(Card.MemorySwap)) {
            handleMemorySwap(player);
        }
        player.getUpgradeSlots().removeUpgrade(card);
        Sender.send(AllWrapperCreator.createCardPlayed(player.getID(), card));
    }

    /**
     * handle return cards message after memory swap
     */
    public void handleReturnCards(ReturnCardsWrapper wrapper, ClientHandler client) {
        List<Card> list = wrapper.getCards();
        Player player = client.getPlayer();
        HandCards handCards = handCardsMap.get(player);
        for (Card card : list) {
            handCards.remove(card);
        }
        Deck deck = player.getDeck();
        deck.discardCards(list);
        Sender.send(AllWrapperCreator.createNotYourCards(player.getID(), handCards.getSize()));
    }

    private void handleMemorySwap(Player player) {
        HandCards handCards = handCardsMap.get(player);
        List<Card> cardsDrawn = drawCards(3, player);
        handCards.addAll(cardsDrawn);
        Sender.sendToOne(AllWrapperCreator.createYourCards(cardsDrawn), player);
        Sender.send(AllWrapperCreator.createNotYourCards(player.getID(), handCards.getSize()));
    }

    private List<Card> drawCards(int amount, Player player) {
        Deck deck = player.getDeck();
        List<Card> result = new LinkedList<>(deck.tryDrawCards(amount));
        int rest = amount - result.size();
        if (rest != 0) {
            deck.shuffleDiscardDeck();
            Sender.send(AllWrapperCreator.createShuffleCoding(player.getID()));
            result.addAll(deck.tryDrawCards(rest));
        }
        return result;
    }

    private void handleSpamBlocker(Player player) {
        HandCards handCards = handCardsMap.get(player);
        int amount = handCards.getAmountSpam();
        for (int i = 0; i < amount; i++) {
            handCards.remove(Card.Spam);
            DamageCardLogic.getInstance().playCard(Card.Spam);
        }
        List<Card> cardsDrawn = drawCards(amount, player);
        handCards.addAll(cardsDrawn);
        Sender.sendToOne(AllWrapperCreator.createYourCards(cardsDrawn), player);
    }
}
