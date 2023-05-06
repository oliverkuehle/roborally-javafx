package de.lmu.sep.sephphh.shared.communication.lobby;

import de.lmu.sep.sephphh.shared.BoardName;
import de.lmu.sep.sephphh.shared.communication.AllWrapper;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameStartedWrapperTest {

    @Test
    void testWrapper() throws Exception {
        AllWrapper allWrapper = AllWrapperCreator.createGameStarted(BoardName.ExtraCrispy);
        System.out.println(allWrapper.wrapInJson());
//        BoardName boardName = wrapper.getMap();
//        System.out.println(boardName);
    }

}