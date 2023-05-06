package de.lmu.sep.sephphh.server.gamelogic.player;

import de.lmu.sep.sephphh.server.socket.Sender;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;


/**
 * manges the reached checkpoint of a player
 *
 * @author Tobias
 */
public class Checkpoint {
    private int checkpointReached;

    public Checkpoint() {
        this.checkpointReached = 0;
    }

    /**
     * Gets called when player reaches a checkpoint and checks if it is the correct one
     * @param numberOfCheckpoint Number on the Checkpoint reached
     */
    public void reachedCheckpoint(int numberOfCheckpoint, int clientID){
        if(numberOfCheckpoint == checkpointReached + 1 ){
            checkpointReached++;
            Sender.send(AllWrapperCreator.createCheckPointReached(clientID, checkpointReached));
        }
    }

    /**
     * @return the checkpoint the player already reached
     */
    public int getCheckpointReached(){
        return checkpointReached;
    }
}
