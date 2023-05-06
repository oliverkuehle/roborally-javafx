package de.lmu.sep.sephphh.client.communication;

import de.lmu.sep.sephphh.client.model.GlobalOptions;
import de.lmu.sep.sephphh.shared.BoardName;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.Orientation;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;


/**
 * Creates outgoing Wrappers and transfers these to the server, using a PrintWriter.
 *
 * @author Katharina Urban, Tatevik Gevorgyan
 */
public class MessageSender {

    private static MessageSender singleton = null;
    private PrintWriter out;
    private final GlobalOptions globalOptions = GlobalOptions.getInstance();


    /**
     * Gets or generates a new singleton instance of MessageSender
     *
     * @return Instance of MessageSender
     */
    public static MessageSender getInstance() {
        return singleton == null ? singleton = new MessageSender() : singleton;
    }

    /**
     * Resets all singleton instances to initiate a restart.
     */
    public void resetInstance() {
        singleton = new MessageSender();
    }

    /**
     * Connects client's PrintWriter
     */
    public void connectToServer(Socket clientSocket) throws IOException {
        out = new PrintWriter(clientSocket.getOutputStream(), true);
    }

    /**
     * Closes PrintWriter
     */
    public void close() {
        if (out != null) out.close();
    }

    /**
     * Transfers the finished Wrapper to the SeverSocket.
     *
     * @param json: includes every necessary information for every message type
     */
    private void transferCommunication(String json) {
        out.println(json);
    }


    // CHAPTER 2: CONNECTION

    public void sendAliveMessage() {
        String outgoingMessage = AllWrapperCreator.createAlive().wrapInJson();
        transferCommunication(outgoingMessage);
    }

    public void sendHelloServer(String protocol) {
        String outgoingMessage = AllWrapperCreator.createHelloServer("HektischeHebammen", globalOptions.isAi(), protocol).wrapInJson();
        transferCommunication(outgoingMessage);
    }


    // CHAPTER 3: LOBBY

    public void sendPlayerValues(String name, int figure) {
        String outgoingMessage = AllWrapperCreator.createPlayerValues(name, figure).wrapInJson();
        transferCommunication(outgoingMessage);
    }

    public void sendSetStaus(boolean isReady) {
        String outgoingMessage = AllWrapperCreator.createSetStatus(isReady).wrapInJson();
        transferCommunication(outgoingMessage);
    }

    public void sendMapSelected(BoardName map) {
        String outgoingMessage = AllWrapperCreator.createMapSelected(map).wrapInJson();
        transferCommunication(outgoingMessage);
    }


    // CHAPTER 4: CHAT

    public void sendSendChat(String message, int targetID) {
        String outgoingMessage = AllWrapperCreator.createSendChat(message, targetID).wrapInJson();
        transferCommunication(outgoingMessage);
    }


    // CHAPTER 5: ERROR

    public void sendError(String error) {
        String outgoingMessage = AllWrapperCreator.createError(error).wrapInJson();
        transferCommunication(outgoingMessage);
    }


    // CHAPTER 6: PLAYING CARDS

    public void sendPlayCard(Card card) {
        String outgoingMessage = AllWrapperCreator.createPlayCard(card).wrapInJson();
        transferCommunication(outgoingMessage);
    }


    // CHAPTER 7: GAME

    public void sendSetStartingPoint(int x, int y) {
        String outgoingMessage = AllWrapperCreator.createSetStartingPoint(x, y).wrapInJson();
        transferCommunication(outgoingMessage);
    }

    public void sendSelectedCard(Card card, int register) {
        String outgoingMessage = AllWrapperCreator.createSelectedCard(card, register).wrapInJson();
        transferCommunication(outgoingMessage);
    }

    public void sendBuyUpgrade(boolean isBuying, Card boughtCard) {
        String outgoingMessage = AllWrapperCreator.createBuyUpgrade(isBuying, boughtCard).wrapInJson();
        transferCommunication(outgoingMessage);
    }


    // CHAPTER 8: ACTIONS, EVENTS and EFFECTS

    public void sendSelectedDamage(List<Card> cards) {
        String outgoingMessage = AllWrapperCreator.createSelectedDamage(cards).wrapInJson();
        transferCommunication(outgoingMessage);
    }

    public void sendRebootDirection(Orientation direction) {
        String outgoingMessage = AllWrapperCreator.createRebootDirection(direction).wrapInJson();
        transferCommunication(outgoingMessage);
    }

    public void sendReturnCards(List<Card> cards) {
        String outgoingMessage = AllWrapperCreator.createReturnCards(cards).wrapInJson();
        transferCommunication(outgoingMessage);
    }

    public void sendChooseRegister(int register) {
        String outgoingMessage = AllWrapperCreator.createChooseRegister(register).wrapInJson();
        transferCommunication(outgoingMessage);
    }
}
