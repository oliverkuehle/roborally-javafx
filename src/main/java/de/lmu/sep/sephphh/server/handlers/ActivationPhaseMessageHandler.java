package de.lmu.sep.sephphh.server.handlers;

import de.lmu.sep.sephphh.server.socket.ClientHandler;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.actions.SelectedDamageWrapper;
import de.lmu.sep.sephphh.shared.communication.gamecards.PlayCardWrapper;

import java.util.List;

/**
 * handles massages for activation phase
 *
 * @author Tobias
 */
public class ActivationPhaseMessageHandler {
    private ClientHandler toWaitFor;
    private List<Card> selectedDamage;
    private Card playCard;
    private boolean waitSelectedDamage = false;
    private boolean waitPlayCard = false;

    /**
     * wait for the specified player to send a SelectedDamage message and returns its content
     */
    public synchronized List<Card> getSelectedDamage(ClientHandler clientHandler) {
        toWaitFor = clientHandler;
        waitSelectedDamage = true;
        try {
            wait();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        toWaitFor = null;
        waitSelectedDamage = false;
        return selectedDamage;
    }

    /**
     * accepts Selected Damage from Clients
     */
    protected synchronized void handleSelectedDamage(SelectedDamageWrapper wrapper, ClientHandler clientHandler) {
        if (clientHandler.equals(toWaitFor) && waitSelectedDamage) {
            selectedDamage = wrapper.getCards();
            notifyAll();
        }
    }

    /**
     * wait for the specified player to send a PlayCard message and returns its content
     */
    public synchronized Card getPlayCard(ClientHandler clientHandler) {
        toWaitFor = clientHandler;
        waitPlayCard = true;
        try {
            wait();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        toWaitFor = null;
        waitPlayCard = false;
        return playCard;
    }
    /**
     * accepts Selected Damage from Clients
     */
    protected synchronized void handlePlayCard(PlayCardWrapper wrapper, ClientHandler clientHandler) {
        if (clientHandler.equals(toWaitFor) && waitPlayCard) {
            playCard = wrapper.getCard();
            notifyAll();
        }
    }

    /**
     * updates waiting Threads in case a player leaves the game
     */
    public synchronized void updatePlayerLeft(ClientHandler clientHandler) {
        if (clientHandler == toWaitFor) {
            notifyAll();
        }
    }
}
