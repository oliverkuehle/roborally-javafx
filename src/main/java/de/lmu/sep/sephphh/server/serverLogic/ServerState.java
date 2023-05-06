package de.lmu.sep.sephphh.server.serverLogic;

/**
 * saves status information of the server
 *
 * @author Tobias
 */
public class ServerState {
    private static ServerState instance;
    private boolean gameRunning;
    private boolean serverRunning;
    private int min_Players;

    public static ServerState getInstance(){
        if(instance == null){
            instance = new ServerState();
        }
        return instance;
    }

    private ServerState() {
        gameRunning = false;
        min_Players = Constants.MIN_PLAYERS;
    }

    public boolean isGameRunning() {
        return gameRunning;
    }

    public void setGameRunning(boolean gameRunning) {
        this.gameRunning = gameRunning;
    }

    public boolean isServerRunning() {
        return serverRunning;
    }

    public void setServerRunning(boolean serverRunning) {
        this.serverRunning = serverRunning;
    }

    public int getMin_Players() {
        return min_Players;
    }

    public void setMin_Players(int min_Players) {
        if (Constants.MIN_PLAYERS <= min_Players && min_Players <= Constants.MAX_PLAYERS){
            this.min_Players = min_Players;
        }
    }
}
