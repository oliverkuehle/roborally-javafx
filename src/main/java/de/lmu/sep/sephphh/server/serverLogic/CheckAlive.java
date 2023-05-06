package de.lmu.sep.sephphh.server.serverLogic;

import de.lmu.sep.sephphh.server.handlers.GameMessageHandler;
import de.lmu.sep.sephphh.server.socket.ClientHandler;
import de.lmu.sep.sephphh.server.socket.ClientList;
import de.lmu.sep.sephphh.server.socket.Sender;
import de.lmu.sep.sephphh.shared.communication.AllWrapper;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * sends a check alive message every five seconds and handles non responders
 *
 * @author Tobias
 */
public class CheckAlive extends Thread {

    private boolean checking;
    private final Map<ClientHandler, Alive> isClientAlive;
    private final ServerState serverState = ServerState.getInstance();
    private final ClientList clientList;
    private final List<ClientHandler> toBeRemoved;
    private final GameMessageHandler gameMessageHandler;

    public CheckAlive(ClientList clientList) {
        this.clientList = clientList;
        this.gameMessageHandler = GameMessageHandler.getInstance();
        isClientAlive = new HashMap<>();
        toBeRemoved = new LinkedList<>();
    }

    /**
     * checks every five seconds if everyone is still connected
     */
    @Override
    public void run() {
        checking = true;
        while (checking) {
            try {
                synchronized (this) {
                    wait(Constants.TIME_BETWEEN_ALIVE_CHECKS);
                }
                if (checking) {
                    checkAlive();
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * stops the thread
     */
    public synchronized void stopChecking() {
        checking = false;
        notifyAll();
    }

    private void checkAlive() {
        //check for Dead Clients
        for (Map.Entry<ClientHandler, Alive> entry : isClientAlive.entrySet()) {
            if (!entry.getValue().state) {
                handleDead(entry.getKey());
            }
        }
        for (ClientHandler clientHandler : toBeRemoved) {
            isClientAlive.remove(clientHandler);
        }
        toBeRemoved.clear();
        //Set all connected Client dead
        for (Map.Entry<ClientHandler, Alive> entry : isClientAlive.entrySet()) {
            entry.getValue().state = false;
        }
        //add new Clients to Map
        for (ClientHandler clientHandler : clientList.getClients()) {
            if (!isClientAlive.containsKey(clientHandler)) {
                isClientAlive.put(clientHandler, new Alive(false));
            }
        }
        Sender.send(AllWrapperCreator.createAlive(), clientList.getClients());
    }

    /**
     * receive clients alive messages
     */
    public void setAlive(ClientHandler client) {
        if (!isClientAlive.containsKey(client)) {
            return;
        }
        isClientAlive.get(client).state = true;
    }

    private void handleDead(ClientHandler client) {
        if (client.getInfo().isAiControl()) {
            return;
        }
        if (serverState.isGameRunning()) {
            AllWrapper message = AllWrapperCreator.createConnectionUpdate(
                    client.getInfo().getPlayerID(),
                    false,
                    "AIControl"
            );
            Sender.send(message, clientList.getClients());
            client.getInfo().setAiControl(true);
            gameMessageHandler.getUpgradePhaseMessageHandler().updatePlayerLeft(client);
            gameMessageHandler.getSetupPhaseMessageHandler().updatePlayerLeft(client);
            gameMessageHandler.getActivationPhaseMessageHandler().updatePlayerLeft(client);
            gameMessageHandler.getProgrammingPhaseMessageHandler().updatePlayerLeft(client);
            if (isAllPlayersAiControl()) {
                System.exit(1);
            }
        } else {
            //game not running
            clientList.removeClient(client);
            if (client.getInfo().getUserName() != null) {
                AllWrapper message = AllWrapperCreator.createConnectionUpdate(
                        client.getInfo().getPlayerID(),
                        false,
                        "Remove"
                );
                Sender.send(message, clientList.getClients());
            }
            toBeRemoved.add(client);
            //update Lobby
            Lobby lobby = Server.getInstance().getLobby();
            lobby.setReady(client, false);
        }
    }

    private boolean isAllPlayersAiControl() {
        for (ClientHandler clientHandler : clientList.getClients()) {
            if (!clientHandler.getInfo().isAiControl()) {
                return false;
            }
        }
        return true;
    }

    private static class Alive {
        private boolean state;

        public Alive(boolean state) {
            this.state = state;
        }
    }
}
