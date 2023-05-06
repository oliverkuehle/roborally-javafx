package de.lmu.sep.sephphh.server.socket;

import java.util.LinkedList;
import java.util.List;

/**
 * collects all client sockets
 *
 * @author Tobias
 */
public class ClientList{

    private static ClientList instance;
    private final List<ClientHandler> clientInLobbyList;
    private int freeID = 0;
    private final List<Integer> figuresTaken;


    public static ClientList getInstance() {
        if(instance == null){
            instance = new ClientList();
        }
        return instance;
    }

    private ClientList() {
        clientInLobbyList = new LinkedList<>();
        figuresTaken = new LinkedList<>();
    }

    /**
     * @return List of all Clients
     */
    public List<ClientHandler> getClients() {
        return clientInLobbyList;
    }

    /**
     * @param id PlayerID of Client
     * @return the ClientHandler or null if not found
     */
    public ClientHandler getClientFromID(int id) {
        for(ClientHandler client: clientInLobbyList){
            if (client.getInfo().getPlayerID() == id){
                return client;
            }
        }
        return null;
    }

    /**
     * @return an unused ID
     */
    public synchronized int getFreeID(){
        return freeID++;
    }

    /**
     * adds a client
     */
    public synchronized void addClient(ClientHandler client) {
        clientInLobbyList.add(client);
    }

    /**
     * removes a client
     */
    public void removeClient(ClientHandler client) {
        client.close();
        clientInLobbyList.remove(client);
        figuresTaken.remove((Integer)client.getInfo().getFigure());
    }

    /**
     * closes all client sockets
     */
    public void closeClients(){
        for (ClientHandler client : clientInLobbyList){
            client.close();
        }
        clientInLobbyList.clear();
    }

    /**
     * Try to Claim a figure
     * @return if it is successful
     */
    public boolean tryClaimingFigure(int figure){
        /*
         * check if it is already Taken
         */
        if(figuresTaken.contains(figure)){
            return false;
        }

        /*
         * claim the figure
         */
        figuresTaken.add(figure);
        return true;
    }
}
