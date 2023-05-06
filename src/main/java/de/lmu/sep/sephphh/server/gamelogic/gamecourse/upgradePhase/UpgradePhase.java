package de.lmu.sep.sephphh.server.gamelogic.gamecourse.upgradePhase;

import de.lmu.sep.sephphh.server.gamelogic.gamecourse.activationPhase.Priority;
import de.lmu.sep.sephphh.server.gamelogic.player.Player;
import de.lmu.sep.sephphh.server.gamelogic.player.PlayerManager;
import de.lmu.sep.sephphh.server.gamelogic.player.UpgradeSlots;
import de.lmu.sep.sephphh.server.handlers.GameMessageHandler;
import de.lmu.sep.sephphh.server.serverLogic.Constants;
import de.lmu.sep.sephphh.server.socket.Sender;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.EnergySource;
import de.lmu.sep.sephphh.shared.Utility;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;

import java.util.LinkedList;
import java.util.List;

/**
 * plays the upgrade phase
 *
 * @author Tobias
 */
public class UpgradePhase {
    private final PlayerManager playerManager;
    private final Priority priority;
    private final UpgradeShop shop;
    private final GameMessageHandler gameMessageHandler;
    private boolean firstRound = true;

    public UpgradePhase(PlayerManager playerManager, Priority priority, GameMessageHandler gameMessageHandler) {
        this.playerManager = playerManager;
        this.priority = priority;
        this.gameMessageHandler = gameMessageHandler;
        shop = new UpgradeShop(playerManager);
    }

    /**
     * setup function used in the setup phase, it draws the starting cards of the upgrade shop
     */
    public void setup() {
        shop.setup();
    }

    /**
     * plays the upgrade phase
     */
    public void playUpgradePhase() {
        if (firstRound) {
            firstRound = false;
        } else {
            shop.fillUp();
        }
        List<Player> playerList = new LinkedList<>(playerManager.getPlayer());
        while (!playerList.isEmpty()) {
            Player player = getNext(playerList);
            Sender.send(AllWrapperCreator.createCurrentPlayer(player.getID()));
            purchaseUpgrade(player);
        }
        //end reboot state
        endRebootAllPlayers();
    }


    private void purchaseUpgrade(Player player) {
        UpgradeSlots upgradeSlots = player.getUpgradeSlots();
        Card cardBought;
        do {
            if (player.isAi()) {
                return;
            }
            cardBought = gameMessageHandler.getUpgradePhaseMessageHandler().getUpgradeBought(player.getClientHandler());
            if (cardBought == null) {
                return; //player doesn't buy an upgrade card
            }
        } while (!isAllowed(player, cardBought));
        //buy the card
        int cost = Constants.upgradeCostMap.get(cardBought);
        player.getEnergy().takeEnergy(cost);
        shop.remove(cardBought);
        upgradeSlots.addUpgrade(cardBought);
        Sender.send(AllWrapperCreator.createUpgradeBought(player.getID(), cardBought));
        Sender.send(AllWrapperCreator.createEnergy(player.getID(), player.getEnergy().getEnergyLevel(), EnergySource.BoughtUpgrade));
    }

    private boolean isAllowed(Player player, Card cardBought) {
        UpgradeSlots upgradeSlots = player.getUpgradeSlots();
        //check if he has enough space
        if (!upgradeSlots.hasSpace(cardBought)) {
            Sender.sendToOne(AllWrapperCreator.createError("Can not buy this card, because there is not enough space"), player.getClientHandler());
            return false;
        }
        if (upgradeSlots.hasCard(cardBought) && Utility.isPermanentUpgrade(cardBought)) {
            Sender.send(AllWrapperCreator.createError("Can not buy this card, because you already have this Card"));
            purchaseUpgrade(player);
            return false;
        }
        //check if player has enough energy
        int cost = Constants.upgradeCostMap.get(cardBought);
        int purse = player.getEnergy().getEnergyLevel();
        if (cost > purse) {
            Sender.sendToOne(AllWrapperCreator.createError("Can not buy this card, because you can not afford it"), player.getClientHandler());
            return false;
        }
        return true;
    }

    private Player getNext(List<Player> playerList) {
        // Get Coordinates of all waiting Players
        List<Coordinates> checkFor = new LinkedList<>();
        for (Player player : playerList) {
            checkFor.add(player.getRobot().getPosition());
        }
        Coordinates nextPlayer = priority.getFirst(checkFor);
        Player player = playerManager.getPlayer(nextPlayer);
        playerList.remove(player);
        return player;
    }

    private void endRebootAllPlayers() {
        for (Player player : playerManager.getPlayer()) {
            player.getRobot().endReboot();
        }
    }
}
