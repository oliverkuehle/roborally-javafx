package de.lmu.sep.sephphh.server.serverLogic;

import de.lmu.sep.sephphh.server.socket.ClientHandler;
import de.lmu.sep.sephphh.server.handlers.MessageHandler;
import de.lmu.sep.sephphh.server.socket.ClientList;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * accepts clients trying to connect to the server
 *
 * @author Tobias
 */
public class ClientAcceptor extends Thread{

    private final ClientList clientList;
    private final int port;
    private final MessageHandler messageHandler;
    private ServerSocket serverSocket;

    public ClientAcceptor(ClientList clientList, int port, MessageHandler messageHandler) {
        this.clientList = clientList;
        this.port = port;
        this.messageHandler = messageHandler;
    }

    /**
     * Starts a while loop to accept new Clients
     */
    public void run(){

        /*
         * initialise Serversocket
         */
        try {
            serverSocket = new ServerSocket(port);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        /*
         * Accept new Clients
         */
        while (true) {
            Socket clientSocket;
            try {
                clientSocket = serverSocket.accept();
            } catch (IOException e) {
                break;
            }
            if(ServerState.getInstance().isGameRunning()){
                try {
                    PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
                    out.println(AllWrapperCreator.createError("game running").wrapInJson());
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                continue;
            }
            ClientHandler newClient = new ClientHandler(clientSocket, messageHandler);
            newClient.start();
            clientList.addClient(newClient);
            }
    }


    /**
     * stops while Loop
     */
    public void stopAccepting() {
        try {
            serverSocket.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
