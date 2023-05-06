package de.lmu.sep.sephphh.shared.map;

import de.lmu.sep.sephphh.shared.map.mapCreators.FiveB;
import de.lmu.sep.sephphh.shared.map.mapCreators.StartA;
import de.lmu.sep.sephphh.shared.map.wrapper.Field;
import de.lmu.sep.sephphh.shared.map.wrapper.MapWrapper;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

class BoardJSONCreatorTest {

    @Test
    public void testMapCreator() {
        FiveB fiveB = new FiveB();

        BoardJSONCreator boardJSONCreator = new BoardJSONCreator(fiveB);
        List<List<List<Field>>> xList = boardJSONCreator.createMapList();
//        for (List<List<Field>> yList : xList) {
//            System.out.println(yList);
//            System.out.println("---");
//        }
        MapWrapper wrapper = new MapWrapper(xList);
        System.out.println(wrapper.wrapInJson());
    }

    @Test
    public void testJsonCreator() throws IOException {
        StartA startA = new StartA();
        BoardJSONCreator boardJSONCreator = new BoardJSONCreator(startA);
        boardJSONCreator.createJSONFile();
    }
}