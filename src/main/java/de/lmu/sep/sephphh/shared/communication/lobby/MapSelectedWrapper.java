package de.lmu.sep.sephphh.shared.communication.lobby;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.BoardName;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class MapSelectedWrapper implements SuperWrapper {
    BoardName map;

    public MapSelectedWrapper(BoardName map) {
        this.map = map;
    }

    public static JsonAdapter<MapSelectedWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(MapSelectedWrapper.class);
    }

    public static MapSelectedWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<MapSelectedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<MapSelectedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public BoardName getMap() {
        return map;
    }
}
