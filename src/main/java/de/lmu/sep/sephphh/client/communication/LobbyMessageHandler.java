package de.lmu.sep.sephphh.client.communication;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.shared.communication.lobby.*;
import javafx.collections.FXCollections;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


/**
 * Handles following wrapper types:
 * <ul>
 *     <li>PlayerAdded</li>
 *     <li>PlayerStatus</li>
 *     <li>SelectMap</li>
 *     <li>MapSelected</li>
 *     <li>GameStarted</li>
 * </ul>
 *
 * @author Oliver Kühle
 */
public class LobbyMessageHandler {

    private final Database database = Database.getInstance();
    private static final Logger LOGGER = LogManager.getLogger(LobbyMessageHandler.class);


    /**
     * Adds new player (id, name, figure) to database.
     * If player information is of one's onw id, sets ConnectionState to 'ReceivedNameAndFigure'.
     * @param wrapper {@link PlayerAddedWrapper}
     */
    public void handlePlayerAdded(PlayerAddedWrapper wrapper) {
        int id = wrapper.getClientID();
        String name = wrapper.getName();
        int figure = wrapper.getFigure();

        if (database.getPlayerList().size() < 6) {
            database.addPlayer(id, name, figure);
        } else LOGGER.error("LobbyMessageHandler can't add player to playersList, because size >= 6");
    }

    /**
     * Sets the client's player isReady property to true/false.
     */
    public void handlePlayerStatus(PlayerStatusWrapper wrapper) {
        database.getPlayerById(wrapper.getClientID()).setIsReady(wrapper.isReady());
    }

    /**
     * Saves the received list of available maps in a property.
     *
     * @param wrapper {@link SelectMapWrapper}
     */
    public void handleSelectMap(SelectMapWrapper wrapper) {
        database.setAvailableMaps(FXCollections.observableArrayList(wrapper.getAvailableMapsList()));
    }

    /**
     * Saves the received selected map name in a StringProperty.
     *
     * @param wrapper {@link MapSelectedWrapper}
     */
    public void handleMapSelected(MapSelectedWrapper wrapper) {
        database.setSelectedBoardName(wrapper.getMap().toString());
    }

    /**
     * Saves the received game board list in a property.
     * This property can and is being used as one-off trigger for events that wait until the game has started.
     *
     * @param wrapper {@link GameStartedWrapper}
     */
    public void handleGameStarted(GameStartedWrapper wrapper) {
        database.setGameBoard(wrapper.gameMap);
    }
}
