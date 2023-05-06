package de.lmu.sep.sephphh.shared.map;

import de.lmu.sep.sephphh.shared.BoardName;
import de.lmu.sep.sephphh.shared.map.wrapper.Field;
import de.lmu.sep.sephphh.shared.map.wrapper.MapWrapper;

import java.io.FileWriter;
import java.util.List;

/**
 * Creates all boards and saves them as JSON files in resources
 * @author Mario Sögtrop
 */
public class MapCreatorMain {
    public static void main(String[] args) throws Exception {
        MapCreator mapCreator = new MapCreator();

        for (BoardName boardName : BoardName.values()) {
            List<List<List<Field>>> xList = mapCreator.createMap(boardName);
            if (xList != null) {
                MapWrapper wrapper = new MapWrapper(xList);
                FileWriter file = new FileWriter("C:\\SEPHPRepo\\src\\main\\resources\\de\\lmu\\sep\\sephphh\\shared\\communication\\lobby\\jsons\\" + boardName + ".json");
                file.write(wrapper.wrapInJson());
                file.close();
            }
        }
    }
}
