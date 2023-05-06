package de.lmu.sep.sephphh.shared.communication.actions;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class RebootWrapper implements SuperWrapper {
    int clientID;

    public RebootWrapper(int clientID) {
        this.clientID = clientID;
    }

    public static JsonAdapter<RebootWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(RebootWrapper.class);
    }

    public static RebootWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<RebootWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<RebootWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getClientID() {
        return clientID;
    }
}
