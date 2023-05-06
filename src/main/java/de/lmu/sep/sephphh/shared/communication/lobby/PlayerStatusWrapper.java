package de.lmu.sep.sephphh.shared.communication.lobby;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class PlayerStatusWrapper implements SuperWrapper {
    int clientID;
    boolean ready;

    public PlayerStatusWrapper(int clientID, boolean ready) {
        this.clientID = clientID;
        this.ready = ready;
    }

    public static JsonAdapter<PlayerStatusWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(PlayerStatusWrapper.class);
    }

    public static PlayerStatusWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<PlayerStatusWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<PlayerStatusWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getClientID() {
        return clientID;
    }

    public boolean isReady() {
        return ready;
    }
}
