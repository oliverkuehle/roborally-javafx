package de.lmu.sep.sephphh.shared.communication.lobby;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class PlayerAddedWrapper implements SuperWrapper {
    int clientID;
    String name;
    int figure;

    public PlayerAddedWrapper(int clientID, String name, int figure) {
        this.clientID = clientID;
        this.name = name;
        this.figure = figure;
    }

    public static JsonAdapter<PlayerAddedWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(PlayerAddedWrapper.class);
    }

    public static PlayerAddedWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<PlayerAddedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<PlayerAddedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getClientID() {
        return clientID;
    }

    public String getName() {
        return name;
    }

    public int getFigure() {
        return figure;
    }
}
