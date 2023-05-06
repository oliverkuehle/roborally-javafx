package de.lmu.sep.sephphh.shared.communication.lobby;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.BoardName;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;
import de.lmu.sep.sephphh.shared.map.wrapper.Field;
import de.lmu.sep.sephphh.shared.map.wrapper.MapWrapper;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

public class GameStartedWrapper implements SuperWrapper {
    public List<List<List<Field>>> gameMap;

    /**
     * @param mapName reads MapName and creates a gameMap from the corresponding json file
     * @throws Exception necessary for all moshi wrappers
     */
    public GameStartedWrapper(BoardName mapName) throws Exception {
        MapWrapper wrapper = MapWrapper.unwrapFromJson(readFileAsString(Objects.requireNonNull(this.getClass().getResourceAsStream("jsons/" + mapName + ".json"))));
        gameMap = wrapper.getGameMap();
    }

    public static JsonAdapter<GameStartedWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(GameStartedWrapper.class);
    }

    public static GameStartedWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<GameStartedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<GameStartedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.indent("  ").toJson(this);
    }

    public List<List<List<Field>>> getGameMap() {
        return gameMap;
    }

    private static String readFileAsString(InputStream inputStream) {
        Scanner s = new Scanner(inputStream).useDelimiter("\\A");
        return s.hasNext() ? s.next() : "";
    }
}