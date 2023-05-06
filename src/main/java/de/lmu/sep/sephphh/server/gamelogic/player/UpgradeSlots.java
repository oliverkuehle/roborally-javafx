package de.lmu.sep.sephphh.server.gamelogic.player;

import de.lmu.sep.sephphh.server.serverGUI.DataModel;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.Utility;

import java.util.LinkedList;
import java.util.List;

/**
 * handle the upgrades the player bought
 *
 * @author Tobias
 */
public class UpgradeSlots {
    private final List<Card> permanentUpgrades;
    private final List<Card> temporaryUpgrades;

    public UpgradeSlots() {
        permanentUpgrades = new LinkedList<>();
        temporaryUpgrades = new LinkedList<>();
    }

    /**
     * adds a upgrade
     */
    public void addUpgrade(Card card) {
        if (Utility.isPermanentUpgrade(card)) {
            permanentUpgrades.add(card);
        } else if (Utility.isTemporaryUpgrade(card)) {
            temporaryUpgrades.add(card);
        }
        DataModel.getInstance().update();
    }

    /**
     * removes a upgrade
     */
    public void removeUpgrade(Card card){
        if (Utility.isPermanentUpgrade(card)) {
            permanentUpgrades.remove(card);
        } else if (Utility.isTemporaryUpgrade(card)) {
            temporaryUpgrades.remove(card);
        }
        DataModel.getInstance().update();
    }

    /**
     * check if there is space for the upgrade (<3)
     */
    public boolean hasSpace(Card card){
        if (Utility.isPermanentUpgrade(card)) {
            return permanentUpgrades.size() < 3;
        } else if (Utility.isTemporaryUpgrade(card)) {
            return temporaryUpgrades.size() < 3;
        }
        throw new RuntimeException("not a supported upgrade Card");
    }

    /**
     * check if the player has this card
     */
    public boolean hasCard(Card card){
        return permanentUpgrades.contains(card) || temporaryUpgrades.contains(card);
    }

    /**
     * get the amount of a specific card the player has in his possession
     */
    public int getAmountOf(Card cardToCheck){
        int result = 0;
        for(Card card:permanentUpgrades){
            if(card.equals(cardToCheck)){
                result++;
            }
        }
        for(Card card:temporaryUpgrades){
            if(card.equals(cardToCheck)){
                result++;
            }
        }
        return result;
    }

    /**
     * get the list of permanent upgrade cards, used for info in server gui
     */
    public List<Card> getPermanentUpgrades() {
        return new LinkedList<>(permanentUpgrades);
    }
    /**
     * get the list of temporary upgrade cards, used for info in server gui
     */
    public List<Card> getTemporaryUpgrades() {
        return new LinkedList<>(temporaryUpgrades);
    }
}
