package de.lmu.sep.sephphh.server.handlers;

import de.lmu.sep.sephphh.server.socket.ClientHandler;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.turn.upgradephase.BuyUpgradeWrapper;

/**
 * messages for the upgrade phase and upgrades in general
 *
 * @author Tobias
 */
public class UpgradePhaseMessageHandler {
    private Card upgradeBought;
    private ClientHandler toWaitFor;

    /**
     * waits for a player to send UpgradeBought message and returns its conten
     */
    public synchronized Card getUpgradeBought(ClientHandler clientHandler) {
        toWaitFor = clientHandler;
        try {
            wait();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        toWaitFor = null;
        return upgradeBought;
    }

    /**
     * handle upgrade bought messages
     */
    protected synchronized void handeUpgradeBought(BuyUpgradeWrapper wrapper, ClientHandler client){
        if(client.equals(toWaitFor)){
            if(wrapper.isBuying()){
                upgradeBought = wrapper.getCard();
            } else {
                upgradeBought = null;
            }
            notifyAll();
        }
    }

    /**
     * signals waiting threads that a player left
     */
    public synchronized void updatePlayerLeft(ClientHandler clientHandler){
        if(clientHandler  ==  toWaitFor){
            upgradeBought =  null;
            notifyAll();
        }
    }
}
