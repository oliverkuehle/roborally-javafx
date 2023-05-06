package de.lmu.sep.sephphh.client.communication;

import de.lmu.sep.sephphh.client.model.GlobalOptions;

import java.io.IOException;
import java.net.Socket;


/**
 * Handles the clientSocket:
 * Starts and stops connection to the server.
 */
public class ConnectionHandler {

    private static ConnectionHandler singleton = null;
    private final GlobalOptions globalOptions = GlobalOptions.getInstance();
    private Socket clientSocket;
    private final MessageSender messageSender = MessageSender.getInstance();
    private final ReceivedWrapperHandler receivedWrapperHandler = ReceivedWrapperHandler.getInstance();


    /**
     * Gets or generates a new singleton instance of ConnectionHandler
     * @return Instance of ConnectionHandler
     */
    public static ConnectionHandler getInstance() {
        return singleton == null ? singleton = new ConnectionHandler() : singleton;
    }

    /**
     * Creates ClientSocket and connects to server
     */
    public void startConnection() throws IOException {
        clientSocket = new Socket(globalOptions.getServerIp(), Integer.parseInt(globalOptions.getServerPort()));
        receivedWrapperHandler.connectToServer(clientSocket);
        messageSender.connectToServer(clientSocket);
    }

    /**
     * Closes connection to server
     */
    public void stopConnection() {
        receivedWrapperHandler.close();
        messageSender.close();
        if (clientSocket != null) {
            try {
                clientSocket.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Resets all singleton instances to initiate a restart.
     */
    public void resetInstance() {
        messageSender.resetInstance();
        receivedWrapperHandler.resetInstance();
        singleton = new ConnectionHandler();
    }
}
