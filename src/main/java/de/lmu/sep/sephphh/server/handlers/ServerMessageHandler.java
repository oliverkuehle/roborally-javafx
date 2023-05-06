package de.lmu.sep.sephphh.server.handlers;

import de.lmu.sep.sephphh.server.serverLogic.CheckAlive;
import de.lmu.sep.sephphh.server.serverLogic.Constants;
import de.lmu.sep.sephphh.server.serverLogic.Lobby;
import de.lmu.sep.sephphh.server.socket.ClientHandler;
import de.lmu.sep.sephphh.server.socket.ClientList;
import de.lmu.sep.sephphh.server.socket.Sender;
import de.lmu.sep.sephphh.shared.BoardName;
import de.lmu.sep.sephphh.shared.communication.AllWrapper;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;
import de.lmu.sep.sephphh.shared.communication.connection.HelloServerWrapper;
import de.lmu.sep.sephphh.shared.communication.lobby.MapSelectedWrapper;
import de.lmu.sep.sephphh.shared.communication.lobby.PlayerValuesWrapper;
import de.lmu.sep.sephphh.shared.communication.lobby.SetStatusWrapper;

/**
 * handles messages for the server
 *
 * @author Tobias Stoeckel, Katharina Urban
 */
public class ServerMessageHandler {
    private final ClientList clientList;
    private final CheckAlive checkAlive;
    private final Lobby lobby;

    public ServerMessageHandler(ClientList clientList, CheckAlive checkAlive, Lobby lobby) {
        this.clientList = clientList;
        this.checkAlive = checkAlive;
        this.lobby = lobby;
    }

    /**
     * Handles messages of the type HelloServer
     *
     * @param wrapper a HelloServerWrapper
     * @param client  who send the message
     */
    public void handleHelloServer(HelloServerWrapper wrapper, ClientHandler client) {
        /*
         * Check if Protocol Version matches
         */
        if (!wrapper.getProtocol().equals(Constants.PROTOCOL_VERSION)) {
            AllWrapper message = AllWrapperCreator.createError(String.format("wrong protocol version: got: %s, need: %s", wrapper.getProtocol(), Constants.PROTOCOL_VERSION));
            Sender.sendToOne(message, client);
        }

        /*
         * Save Group and IsAI Info
         */
        client.getInfo().setAI(wrapper.isAI());
        client.getInfo().setGroup(wrapper.getGroup());

        /*
         * Gets and Returns Client ID
         */
        int id = clientList.getFreeID();
        client.getInfo().setPlayerID(id);
        Sender.sendToOne(AllWrapperCreator.createWelcome(id), client);

        /*
         * handles AI Join
         */
        if (wrapper.isAI()) {
            client.getInfo().setReady(true);
        }

        /*
         * Sends info about already joined Players (only players with valid names & figures)
         */
        for (int i = 0; i < clientList.getClients().size(); i++) {
            ClientHandler otherClient = clientList.getClients().get(i);
            if(client.equals(otherClient)){
                continue;
            }
            if (otherClient.getInfo().getUserName() != null) {
                AllWrapper message = AllWrapperCreator.createPlayerAdded(
                        otherClient.getInfo().getPlayerID(),
                        otherClient.getInfo().getUserName(),
                        otherClient.getInfo().getFigure()
                );
                Sender.sendToOne(message, client);

                message = AllWrapperCreator.createPlayerStatus(
                        otherClient.getInfo().getPlayerID(),
                        otherClient.getInfo().isReady()
                );
                Sender.sendToOne(message, client);
            }
        }
    }

    /**
     * Handles messages of the type PlayerValuesWrapper
     *
     * @param wrapper a PlayerValuesWrapper
     * @param client  who send the message
     */
    public void handlePlayerValues(PlayerValuesWrapper wrapper, ClientHandler client) {
        /*
         * Check if the Protocol Version got already checked
         */
        if (client.getInfo().getPlayerID() == null) {
            AllWrapper message = AllWrapperCreator.createError("server handshake failed");
            Sender.sendToOne(message, client);
            return;
        }
        /*
         * Checks if Figure is available and sets it
         */
        if (!clientList.tryClaimingFigure(wrapper.getFigure())) {
            AllWrapper message = AllWrapperCreator.createError("figure already taken");
            Sender.sendToOne(message, client);
            return;
        }

        /*
         * Sets Name and figure
         */
        client.getInfo().setUserName(wrapper.getName());
        client.getInfo().setFigure(wrapper.getFigure());

        /*
         * Send message to all Clients
         */
        AllWrapper message = AllWrapperCreator.createPlayerAdded(
                client.getInfo().getPlayerID(),
                client.getInfo().getUserName(),
                client.getInfo().getFigure());
        Sender.send(message, clientList.getClients());

        /*
         * Updates Lobby of new Join in case of KI
         */
        lobby.update();

        //send map selected if it is already selected
        BoardName mapSelected = lobby.getMapSelected();
        if(mapSelected != null){
            message = AllWrapperCreator.createMapSelected(mapSelected);
            Sender.sendToOne(message, client);
        }

        //send ready if is AI
        if(client.getInfo().isAI()){
            //send ready
            message = AllWrapperCreator.createPlayerStatus(
                    client.getInfo().getPlayerID(),
                    client.getInfo().isReady());
            Sender.send(message);
        }
    }

    /**
     * Handles messages of the type AliveWrapper
     *
     * @param client who send the message
     */
    public void handleAlive(ClientHandler client) {
        checkAlive.setAlive(client);
    }

    /**
     * Handles messages of the type SetStatusWrapper
     *
     * @param wrapper a SetStatusWrapper
     * @param client  who send the message
     */
    public void handleSetStatus(SetStatusWrapper wrapper, ClientHandler client) {
        /*
         * set Ready Status of Player
         */
        client.getInfo().setReady(wrapper.isReady());

        /*
         * Message to All
         */
        AllWrapper message = AllWrapperCreator.createPlayerStatus(
                client.getInfo().getPlayerID(),
                client.getInfo().isReady());
        Sender.send(message, clientList.getClients());

        /*
         * Notify and Updates Lobby
         */
        lobby.setReady(client, wrapper.isReady());
    }

    /**
     * Handles messages of the type MapSelectedWrapper
     *
     * @param wrapper a MapSelectedWrapper
     * @param client  who send the message
     */
    public void handleMapSelected(MapSelectedWrapper wrapper, ClientHandler client) {
        /*
         * check for right client occurs in Lobby.java
         */
        lobby.selectMap(client, wrapper.getMap());
    }
}
