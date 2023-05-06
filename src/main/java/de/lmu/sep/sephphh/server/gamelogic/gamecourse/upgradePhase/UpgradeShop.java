package de.lmu.sep.sephphh.server.gamelogic.gamecourse.upgradePhase;

import de.lmu.sep.sephphh.server.gamelogic.player.PlayerManager;
import de.lmu.sep.sephphh.server.socket.Sender;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;

import java.util.LinkedList;
import java.util.List;

/**
 * manages the card in the upgrade shop
 */
public class UpgradeShop {
    private final PlayerManager playerManager;
    private final List<Card> shop;
    private final UpgradeCardsPile pile = UpgradeCardsPile.getInstance();

    public UpgradeShop(PlayerManager playerManager) {
        this.playerManager = playerManager;
        shop = new LinkedList<>();
    }

    /**
     * fill up missing cards in th shop or replace all cards if it is still full
     */
    public void fillUp() {
        int maxSize = playerManager.getAmountPlayers();
        int currentSize = shop.size();
        int diff = maxSize - currentSize;
        if (diff == 0) {
            shop.clear();
            List<Card> drawCards = pile.drawCards(maxSize);
            shop.addAll(drawCards);
            Sender.send(AllWrapperCreator.createExchangeShop(drawCards));
        } else {
            List<Card> drawCards = pile.drawCards(diff);
            shop.addAll(drawCards);
            Sender.send(AllWrapperCreator.createRefillShop(drawCards));
        }
    }

    /**
     * removes card after buying
     */
    public void remove(Card card){
        shop.remove(card);
    }

    /**
     * setup in the setup phase
     */
    public void setup(){
        int maxSize = playerManager.getAmountPlayers();
        List<Card> drawCards = pile.drawCards(maxSize);
        shop.addAll(drawCards);
        Sender.send(AllWrapperCreator.createRefillShop(drawCards));
    }
}
