package de.lmu.sep.sephphh.server.handlers;

import de.lmu.sep.sephphh.server.gamelogic.gamecourse.programmingPhase.ProgrammingPhase;
import de.lmu.sep.sephphh.server.socket.ClientHandler;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.turn.programmingphase.SelectedCardWrapper;

import java.util.LinkedList;
import java.util.Queue;

/**
 * handles programming phase messages
 */
public class ProgrammingPhaseMessageHandler {
    private final Queue<CardPlayed> playedCardQueue;
    private boolean timerFinished;
    private ProgrammingPhase programmingPhase;

    public void setProgrammingPhase(ProgrammingPhase programmingPhase) {
        this.programmingPhase = programmingPhase;
    }

    public ProgrammingPhaseMessageHandler() {
        playedCardQueue = new LinkedList<>();
    }

    /**
     * Gets a Played Card or wait for it
     *
     * @return CardPlayed
     */
    public synchronized CardPlayed getSelectedCard() {
        if (playedCardQueue.isEmpty()) {
            try {
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        if (timerFinished) {
            return null;
        }
        return playedCardQueue.poll();
    }

    /**
     * notifies the timer finished
     */
    public synchronized void finishTimer() {
        timerFinished = true;
        notifyAll();
    }

    /**
     * reset the finished timer variable to false
     */
    public void resetTimer() {
        timerFinished = false;
    }

    /**
     * Handles messages of the type SelectedCardWrapper
     *
     * @param wrapper a SelectedCardWrapper
     * @param client  who send the message
     */
    protected synchronized void handleSelectedCard(SelectedCardWrapper wrapper, ClientHandler client) {
        CardPlayed cardPlayed = new CardPlayed(
                wrapper.getCard(),
                wrapper.getRegister(),
                client
        );
        playedCardQueue.add(cardPlayed);
        notifyAll();
    }

    /**
     * updates a Player leaving
     */
    public void updatePlayerLeft(ClientHandler client) {
        if(programmingPhase != null){
            programmingPhase.updatePlayerLeft(client.getPlayer());
        }
    }

    public record CardPlayed(Card card, int register, ClientHandler client) {
    }

}
