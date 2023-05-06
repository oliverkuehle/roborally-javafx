package de.lmu.sep.sephphh.shared.communication.turn.programmingphase;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class SelectionFinishedWrapper implements SuperWrapper {
    int clientID;

    public SelectionFinishedWrapper(int clientID) {
        this.clientID = clientID;
    }

    public static JsonAdapter<SelectionFinishedWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(SelectionFinishedWrapper.class);
    }

    public static SelectionFinishedWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<SelectionFinishedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<SelectionFinishedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getClientID() {
        return clientID;
    }
}
