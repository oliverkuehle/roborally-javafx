package de.lmu.sep.sephphh.shared.communication.turn;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class CurrentPlayerWrapper implements SuperWrapper {
    int clientID;

    public CurrentPlayerWrapper(int clientID) {
        this.clientID = clientID;
    }

    public static JsonAdapter<CurrentPlayerWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(CurrentPlayerWrapper.class);
    }

    public static CurrentPlayerWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<CurrentPlayerWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<CurrentPlayerWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getClientID() {
        return clientID;
    }
}
