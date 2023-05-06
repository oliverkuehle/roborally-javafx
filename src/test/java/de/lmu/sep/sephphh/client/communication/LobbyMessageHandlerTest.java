package de.lmu.sep.sephphh.client.communication;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.shared.BoardName;
import de.lmu.sep.sephphh.shared.communication.lobby.GameStartedWrapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LobbyMessageHandlerTest {

    Database database = Database.getInstance();

    @Test
    void handleGameStarted() throws Exception {
        LobbyMessageHandler handler = new LobbyMessageHandler();
        GameStartedWrapper wrapper = new GameStartedWrapper(BoardName.CorridorBlitz);
        handler.handleGameStarted(wrapper);
        assertEquals(database.getGameBoard(), wrapper.getGameMap());
    }
}