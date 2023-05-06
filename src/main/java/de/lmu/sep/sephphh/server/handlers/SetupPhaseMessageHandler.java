package de.lmu.sep.sephphh.server.handlers;

import de.lmu.sep.sephphh.server.socket.ClientHandler;
import de.lmu.sep.sephphh.server.socket.Sender;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;
import de.lmu.sep.sephphh.shared.communication.turn.setupphase.SetStartingPointWrapper;

/**
 * handles messages for the setup phase
 *
 * @author Tobias
 */
public class SetupPhaseMessageHandler {
    private SetStartingPointWrapper setStartingPointWrapper;
    private ClientHandler clientHandlerToWaitFor;

    public SetupPhaseMessageHandler() {
    }

    /**
     * Waits for Player to set his startingPoint
     *
     * @param clientHandler tp wait for
     * @return a SetStartingPointWrapper
     */
    public synchronized SetStartingPointWrapper getSetStartingPointWrapper(ClientHandler clientHandler) {
        clientHandlerToWaitFor = clientHandler;
        setStartingPointWrapper = null;
        try {
            wait();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        clientHandlerToWaitFor = null;
        return setStartingPointWrapper;
    }

    /**
     * Handles messages of the type SetStartingPointWrapper
     *
     * @param wrapper a SetStartingPointWrapper
     * @param client  who send the message
     */
    protected synchronized void handleSetStartingPoint(SetStartingPointWrapper wrapper, ClientHandler client) {
        if (client == clientHandlerToWaitFor) {
            setStartingPointWrapper = wrapper;
            notifyAll();
            return;
        }
        Sender.sendToOne(AllWrapperCreator.createError("It's not your turn"), client);
    }

    /**
     * signals waiting threads that a player left
     */
    public synchronized void updatePlayerLeft(ClientHandler clientHandler) {
        if (clientHandler == clientHandlerToWaitFor) {
            notifyAll();
        }
    }
}
