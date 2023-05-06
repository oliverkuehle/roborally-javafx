package de.lmu.sep.sephphh.shared.map;

import de.lmu.sep.sephphh.shared.BoardName;
import de.lmu.sep.sephphh.shared.Boards;
import de.lmu.sep.sephphh.shared.communication.lobby.GameStartedWrapper;
import de.lmu.sep.sephphh.shared.map.wrapper.MapWrapper;
import de.lmu.sep.sephphh.shared.map.wrapper.Field;
import org.junit.jupiter.api.Test;

import java.io.FileWriter;
import java.util.List;

class MapCreatorTest {

    @Test
    void createOneMap() throws Exception {
        MapCreator mapCreator = new MapCreator();
        BoardName boardName = BoardName.Undertow;
        List<List<List<Field>>> xList = mapCreator.createMap(boardName);
        MapWrapper wrapper = new MapWrapper(xList);
        FileWriter file = new FileWriter("C:\\SEPHPRepo\\src\\main\\resources\\de\\lmu\\sep\\sephphh\\shared\\communication\\lobby\\jsons\\" + boardName + ".json");
        file.write(wrapper.wrapInJson());
        file.close();
    }

    @Test
    void testGameStartedWrapper() throws Exception {
        GameStartedWrapper wrapper = new GameStartedWrapper(BoardName.HeavyMergeArea);
        List<List<List<Field>>> xList = wrapper.getGameMap();
        Field field = xList.get(0).get(0).get(0);
        System.out.println(field.wrapInJson());
        System.out.println(wrapper.wrapInJson());
    }
}