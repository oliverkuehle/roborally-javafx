package de.lmu.sep.sephphh.server.socket;

import de.lmu.sep.sephphh.server.gamelogic.player.Player;
import de.lmu.sep.sephphh.server.gamelogic.player.PlayerManager;
import de.lmu.sep.sephphh.shared.communication.AllWrapper;

import java.util.List;

/**
 * class used to send messages
 *
 * @author Tobias
 */
public class Sender {


    /**
     * sends message to one client
     */
    public static void sendToOne(AllWrapper message, ClientHandler client){
        client.send(message.wrapInJson());
    }
    /**
     * sends message to one client
     */
    public static void sendToOne(AllWrapper message, Player player){
        player.getClientHandler().send(message.wrapInJson());
    }

    /**
     * sends message to all client in the list
     */
    public static void send(AllWrapper message, List<ClientHandler> clientList){
        for (ClientHandler clientHandler : clientList) {
            clientHandler.send(message.wrapInJson());
        }
    }
    /**
     * sends message to all clients
     */
    public static void send(AllWrapper message, PlayerManager playerManager){
        send(message,playerManager.getClientHandler());
    }
    /**
     * sends message to all clients
     */
    public static void send(AllWrapper message){
        send(message,ClientList.getInstance().getClients());
    }
}
