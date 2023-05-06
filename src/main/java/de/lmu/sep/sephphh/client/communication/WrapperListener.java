package de.lmu.sep.sephphh.client.communication;

import de.lmu.sep.sephphh.shared.communication.AllWrapper;
import javafx.application.Platform;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.net.SocketException;

/**
 * Extra Thread that listens for incoming Wrappers
 *
 * @author Oliver Kühle, Mario Sögtrop
 */
public class WrapperListener extends Thread {

    private final ReceivedWrapperHandler receivedWrapperHandler;
    private BufferedReader in;
    private boolean stopThread = false;


    public WrapperListener(ReceivedWrapperHandler receivedWrapperHandler) {
        this.receivedWrapperHandler = receivedWrapperHandler;
    }

    /**
     * Connects client's BufferedReader
     */
    public void connect(Socket socket) throws IOException {
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.start();
    }

    /**
     * Starts Listener Thread
     */
    public void run() {
        try {
            receiveMessage();
        } catch (SocketException e) {

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Listens for incoming Messages continuously .
     * Unwraps received Wrappers and forwards it to ReceivedWrapperHandler.
     */
    public void receiveMessage() throws IOException {
        while (!stopThread) {
            String inputLine = in.readLine();
            if (inputLine != null) {
                AllWrapper incomingMessage = AllWrapper.unwrapFromJson(inputLine);
                Platform.runLater(() -> {
                    try {
                        receivedWrapperHandler.handleReceivedWrapper(incomingMessage);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
            }
        }
        in.close();
    }

    /**
     * Closes the Thread and BufferedReader
     */
    public void close() {
        stopThread = true;
    }
}
