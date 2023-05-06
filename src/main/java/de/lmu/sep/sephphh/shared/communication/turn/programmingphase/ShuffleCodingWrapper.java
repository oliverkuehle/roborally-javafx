package de.lmu.sep.sephphh.shared.communication.turn.programmingphase;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class ShuffleCodingWrapper implements SuperWrapper {
    int clientID;

    public ShuffleCodingWrapper(int clientID) {
        this.clientID = clientID;
    }

    public static JsonAdapter<ShuffleCodingWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(ShuffleCodingWrapper.class);
    }

    public static ShuffleCodingWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<ShuffleCodingWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<ShuffleCodingWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getClientID() {
        return clientID;
    }
}
