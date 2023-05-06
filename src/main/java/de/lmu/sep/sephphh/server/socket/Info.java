package de.lmu.sep.sephphh.server.socket;

/**
 * stores infos about one client
 *
 * @author Tobias
 */
public class Info {
    private String userName;
    private Integer playerID;
    private boolean ready;
    private int figure; //  which roboter the Client has
    private boolean isAI;
    private String group;
    private boolean aiControl;

    public Info(){
        userName = null;
        ready = false;
        playerID = null;
        figure = -1;
        isAI = false;
        group = null;
        aiControl  = false;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public boolean isReady() {
        return ready;
    }

    public void setReady(boolean ready) {
        this.ready = ready;
    }

    public Integer getPlayerID() {
        return playerID;
    }

    public void setPlayerID(Integer playerID) {
        this.playerID = playerID;
    }

    public int getFigure() {
        return figure;
    }

    public void setFigure(int figure) {
        this.figure = figure;
    }

    public boolean isAI() {
        return isAI;
    }

    public void setAI(boolean AI) {
        isAI = AI;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public boolean isAiControl() {
        return aiControl;
    }

    public void setAiControl(boolean aiControl) {
        this.aiControl = aiControl;
    }
}
