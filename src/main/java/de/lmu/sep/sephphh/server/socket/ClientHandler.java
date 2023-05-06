package de.lmu.sep.sephphh.server.socket;

import de.lmu.sep.sephphh.server.gamelogic.player.Player;
import de.lmu.sep.sephphh.server.handlers.MessageHandler;
import de.lmu.sep.sephphh.server.serverLogic.Constants;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * Thread for managing a client socket
 *
 * @author Tobias
 */
public class ClientHandler extends Thread{

    private final Socket clientSocket;
    private final MessageHandler messageHandler;
    private final PrintWriter out;
    private final BufferedReader in;
    private final Info info;
    private Player player;
    private boolean stopThread;

    public ClientHandler(Socket socket, MessageHandler messageHandler) {
        info = new Info();
        this.clientSocket = socket;
        this.messageHandler= messageHandler;
        try {
            out = new PrintWriter(clientSocket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * send Hello Client message and starts while loop for receiving  messages
     */
    @Override
    public void run() {
        /*
         * Send Protocol version to Client
         */
        Sender.sendToOne(AllWrapperCreator.createHelloClient(Constants.PROTOCOL_VERSION), this);

        try {
            receive();
        } catch (IOException ignored) {
        }
    }

    private void receive() throws IOException {
        String inputLine;
        while (!stopThread) {
            inputLine = in.readLine();
            if(inputLine != null) {
                messageHandler.handleMessage(inputLine, this);
            }
        }
        in.close();
    }

    /**
     * @param message Gets a String in form of an AllWrapper-json
     * @author Tobias Stöckel, Mario Sögtrop
     */
    void send(String message){
        out.println(message);
    }

    /**
     * closes the socket
     */
    public void close() {
        try {
            stopThread = true;
            out.close();
            clientSocket.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public Info getInfo() {
        return info;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }
}
