package de.lmu.sep.sephphh.shared.communication.actions;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class CheckpointReachedWrapper implements SuperWrapper {
    int clientID;
    int number;

    public CheckpointReachedWrapper(int clientID, int number) {
        this.clientID = clientID;
        this.number = number;
    }

    public static JsonAdapter<CheckpointReachedWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(CheckpointReachedWrapper.class);
    }

    public static CheckpointReachedWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<CheckpointReachedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<CheckpointReachedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getClientID() {
        return clientID;
    }

    public int getNumber() {
        return number;
    }
}
