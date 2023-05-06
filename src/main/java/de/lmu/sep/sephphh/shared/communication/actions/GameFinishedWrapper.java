package de.lmu.sep.sephphh.shared.communication.actions;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class GameFinishedWrapper implements SuperWrapper {
    int clientID;

    public GameFinishedWrapper(int clientID) {
        this.clientID = clientID;
    }

    public static JsonAdapter<GameFinishedWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(GameFinishedWrapper.class);
    }

    public static GameFinishedWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<GameFinishedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<GameFinishedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getClientID() {
        return clientID;
    }
}
