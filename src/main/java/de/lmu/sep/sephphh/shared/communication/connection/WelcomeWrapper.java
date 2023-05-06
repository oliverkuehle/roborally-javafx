package de.lmu.sep.sephphh.shared.communication.connection;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class WelcomeWrapper implements SuperWrapper {
    int clientID;

    public WelcomeWrapper(int clientID) {
        this.clientID = clientID;
    }

    public static JsonAdapter<WelcomeWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(WelcomeWrapper.class);
    }

    public static WelcomeWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<WelcomeWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<WelcomeWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getClientID() {
        return clientID;
    }
}
