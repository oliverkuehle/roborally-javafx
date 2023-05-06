package de.lmu.sep.sephphh.shared.communication.specialmessages;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class ConnectionUpdateWrapper implements SuperWrapper {
    int clientID;
    boolean isConnected;
    String action;

    public ConnectionUpdateWrapper(int clientID, boolean isConnected, String action) {
        this.clientID = clientID;
        this.isConnected = isConnected;
        this.action = action;
    }

    public static JsonAdapter<ConnectionUpdateWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(ConnectionUpdateWrapper.class);
    }

    public static ConnectionUpdateWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<ConnectionUpdateWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<ConnectionUpdateWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getClientID() {
        return clientID;
    }

    public boolean isConnected() {
        return isConnected;
    }

    public String getAction() {
        return action;
    }
}
