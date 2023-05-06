package de.lmu.sep.sephphh.server.serverLogic;

import de.lmu.sep.sephphh.server.handlers.ChatMessageHandler;
import de.lmu.sep.sephphh.server.handlers.GameMessageHandler;
import de.lmu.sep.sephphh.server.handlers.MessageHandler;
import de.lmu.sep.sephphh.server.handlers.ServerMessageHandler;
import de.lmu.sep.sephphh.server.socket.ClientList;

/**
 * main server class
 *
 * @author Tobias
 */

public class Server extends Thread{

    private static Server instance;
    private ClientAcceptor clientAcceptor;
    private final ClientList clientList;
    private final Lobby lobby;
    private final MessageHandler messageHandler;
    private final CheckAlive checkAlive;

    public static Server getInstance(){
        if(instance == null){
            instance = new Server();
        }
        return instance;
    }

    private Server() {
        clientList = ClientList.getInstance();
        checkAlive = new CheckAlive(clientList);
        GameMessageHandler gameMessageHandler = GameMessageHandler.getInstance();
        lobby = new Lobby(clientList, gameMessageHandler);
        messageHandler = new MessageHandler(
                new ServerMessageHandler(clientList,checkAlive, lobby),
                new ChatMessageHandler(clientList),
                gameMessageHandler);
    }

    /**
     * starts Server
     */
    public void startServer(int port) {
        ServerState.getInstance().setServerRunning(true);
        checkAlive.start();
        clientAcceptor = new ClientAcceptor(clientList, port, messageHandler);
        clientAcceptor.start();
        lobby.start();
    }

    /**
     * closes server
     */
    public void closeServer() {
        if(ServerState.getInstance().isServerRunning()) {
            clientAcceptor.stopAccepting();
            clientList.closeClients();
            checkAlive.stopChecking();
        }
    }

    public Lobby getLobby() {
        return lobby;
    }
}
