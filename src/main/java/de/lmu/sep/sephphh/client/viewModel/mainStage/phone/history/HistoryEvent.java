package de.lmu.sep.sephphh.client.viewModel.mainStage.phone.history;

import java.sql.Timestamp;
import java.util.Date;

/**
 * @author Katharina Urban
 */

public class HistoryEvent {

    public String timestamp;
    public int playerId;
    public String move;

    /**
     * @param playerId Id of player
     * @param move is the played move
     */
    public HistoryEvent(int playerId, String move) {
        this. playerId = playerId;
        this.move = move;
        Date now = new java.util.Date();
        Timestamp current = new java.sql.Timestamp(now.getTime());
        this.timestamp = current.toString();
    }

}
