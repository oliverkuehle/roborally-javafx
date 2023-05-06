package de.lmu.sep.sephphh.shared.map.wrapper;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;

import java.io.IOException;
import java.util.List;

/**
 * Creates a JSON containing a complete board
 * @author Mario Sögtrop
 */
public class MapWrapper {
    public List<List<List<Field>>> gameMap;

    public MapWrapper(List<List<List<Field>>> gameMap) {
        this.gameMap = gameMap;
    }

    public static JsonAdapter<MapWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().
                build();
        return moshi.adapter(MapWrapper.class);
    }

    public static MapWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<MapWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<MapWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.indent("  ").toJson(this);
    }

    public List<List<List<Field>>> getGameMap() {
        return gameMap;
    }
}