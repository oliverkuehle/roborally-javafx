package de.lmu.sep.sephphh.shared.communication.lobby;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class PlayerValuesWrapper implements SuperWrapper {
    String name;
    int figure;

    public PlayerValuesWrapper(String name, int figure) {
        this.name = name;
        this.figure = figure;
    }

    public static JsonAdapter<PlayerValuesWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(PlayerValuesWrapper.class);
    }

    public static PlayerValuesWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<PlayerValuesWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<PlayerValuesWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public String getName() {
        return name;
    }

    public int getFigure() {
        return figure;
    }
}
