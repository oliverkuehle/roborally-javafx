package de.lmu.sep.sephphh.server.handlers;

import de.lmu.sep.sephphh.server.socket.ClientHandler;
import de.lmu.sep.sephphh.server.socket.ClientList;
import de.lmu.sep.sephphh.server.socket.Sender;
import de.lmu.sep.sephphh.shared.communication.AllWrapper;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;
import de.lmu.sep.sephphh.shared.communication.chatmessages.SendChatWrapper;

/**
 * handles chat messages
 *
 * @author Tobias
 */
public class ChatMessageHandler{
    private final ClientList clientList;

    public ChatMessageHandler(ClientList clientList) {
        this.clientList = clientList;
    }

    /**
     * Handles messages of the type SendChatWrapper
     * @param wrapper a SendChatWrapper
     * @param client who send the message
     */
    public void handleSendChat(SendChatWrapper wrapper, ClientHandler client){
        //Message to All
        if(wrapper.getTo() == -1){
            Sender.send(AllWrapperCreator.createReceivedChat(
                    wrapper.getMessage(),
                    client.getInfo().getPlayerID(),
                    false));
            return;
        }

       //Message to one
        AllWrapper message = AllWrapperCreator.createReceivedChat(
                wrapper.getMessage(),
                client.getInfo().getPlayerID(),
                true);
        Sender.sendToOne(message, clientList.getClientFromID(wrapper.getTo()));
    }
}
