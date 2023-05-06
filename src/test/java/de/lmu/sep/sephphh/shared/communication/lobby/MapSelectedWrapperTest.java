package de.lmu.sep.sephphh.shared.communication.lobby;

import de.lmu.sep.sephphh.shared.BoardName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapSelectedWrapperTest {

    @Test
    void testWrapper() {
        MapSelectedWrapper wrapper = new MapSelectedWrapper(BoardName.ExtraCrispy);
        System.out.println(wrapper.wrapInJson());
//        BoardName boardName = wrapper.getMap();
//        System.out.println(boardName);
    }
}