package de.lmu.sep.sephphh.server.serverLogic;

import de.lmu.sep.sephphh.server.gamelogic.Hub;
import de.lmu.sep.sephphh.server.serverGUI.DataModel;
import de.lmu.sep.sephphh.shared.BoardName;
import de.lmu.sep.sephphh.server.handlers.GameMessageHandler;
import de.lmu.sep.sephphh.server.socket.ClientHandler;
import de.lmu.sep.sephphh.server.socket.ClientList;
import de.lmu.sep.sephphh.server.socket.Sender;
import de.lmu.sep.sephphh.shared.communication.AllWrapper;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

/**
 * class for tracking when to start the server during the lobby phase and on this Thread runs the game
 *
 * @author Tobias
 */
public class Lobby extends Thread {
    private final ClientList clientList;
    private final ServerState serverState  = ServerState.getInstance();
    private BoardName mapSelected;
    private final List<ClientHandler> firstReady;
    private final GameMessageHandler gameMessageHandler;

    public Lobby(ClientList clientList, GameMessageHandler gameMessageHandler) {
        this.clientList = clientList;
        this.mapSelected = null;
        this.firstReady = new LinkedList<>();
        this.gameMessageHandler = gameMessageHandler;
    }

    /**
     * Wait for all Players ready and lets them choose a map and a Roboter
     */
    @Override
    public void run() {
        waitForStart();
    }

    private synchronized void waitForStart(){
        while (true) {
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

            boolean aiStart = isEnoughPlayers() && isEveryoneAI();
            if (aiStart) {
                if(mapSelected == null){
                    BoardName[] boardNameList = BoardName.values();
                    Random random = new Random();
                    int randomInt = random.nextInt(boardNameList.length -  1);
                    mapSelected = boardNameList[randomInt];
                    sendMapJson();
                }
                break;
            }
            boolean normalStart = isEnoughPlayers() && isEveryoneReady() && mapSelected != null;
            if (normalStart) {
                break;
            }
        }
        startGame();
    }

    private boolean isEveryoneAI() {
        for (ClientHandler clientHandler : clientList.getClients()) {
            if (!clientHandler.getInfo().isAI()) {
                return false;
            }
        }
        return true;
    }

    private boolean isEveryoneReady() {
        for (ClientHandler clientHandler : clientList.getClients()) {
            if (!clientHandler.getInfo().isReady()) {
                return false;
            }
        }
        return true;
    }

    private boolean isEnoughPlayers() {
        return clientList.getClients().size() >= serverState.getMin_Players();
    }

    /**
     * handles when a player sets his status to ready
     */
    public synchronized void setReady(ClientHandler client, boolean ready) {
        /*
         * a Client changes his status from not-ready to ready
         */
        if (ready && !firstReady.contains(client)) {
            /*
             * send Map select message
             */
            if (firstReady.isEmpty()) {
                List<BoardName> maps = new LinkedList<>(Arrays.asList(Constants.mapList));
                Sender.sendToOne(AllWrapperCreator.createSelectMap(maps), client);
            }
            firstReady.add(client);
            notifyAll();
        }
        /*
         * a Client sets his status form ready to not-ready
         */
        else if (!ready && firstReady.contains(client)) {
            /*
             * send Map select message
             */
            if (firstReady.size() > 1 && firstReady.get(0).equals(client)) {
                List<BoardName> maps = new LinkedList<>(Arrays.asList(Constants.mapList));
                Sender.sendToOne(AllWrapperCreator.createSelectMap(maps), firstReady.get(1));
            }
            firstReady.remove(client);
        }
    }

    /**
     * handles when a client selects a map
     */
    public synchronized void selectMap(ClientHandler client, BoardName mapSelected) {
        if (!firstReady.isEmpty() && firstReady.get(0).equals(client)) {
            this.mapSelected = mapSelected;
            sendMapJson();
            notifyAll();
        }
    }

    /**
     * check for start conditions
     */
    public synchronized void update() {
        notifyAll();
    }

    private void startGame() {
        //send Game Started
        try {
            AllWrapper  message  = AllWrapperCreator.createGameStarted(mapSelected);
            Sender.send(message, clientList.getClients());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        //start game
        serverState.setGameRunning(true);
        Hub hub = new Hub(clientList, mapSelected, gameMessageHandler);
        hub.startGame();

        //game Finished
        mapSelected = null;
        for (ClientHandler clientHandler : clientList.getClients()) {
            clientHandler.getInfo().setReady(false);
        }
        serverState.setGameRunning(false);
        DataModel.getInstance().resetNewGame();
        waitForStart();
    }

    private void sendMapJson(){
        AllWrapper message = AllWrapperCreator.createMapSelected(mapSelected);
        Sender.send(message, clientList.getClients());
    }

    public BoardName getMapSelected() {
        return mapSelected;
    }
}
