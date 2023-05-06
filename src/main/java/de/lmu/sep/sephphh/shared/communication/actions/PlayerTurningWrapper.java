package de.lmu.sep.sephphh.shared.communication.actions;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.Rotation;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class PlayerTurningWrapper implements SuperWrapper {
    int clientID;
    Rotation rotation;

    public PlayerTurningWrapper(int clientID, Rotation rotation) {
        this.clientID = clientID;
        this.rotation = rotation;
    }

    public static JsonAdapter<PlayerTurningWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(PlayerTurningWrapper.class);
    }

    public static PlayerTurningWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<PlayerTurningWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<PlayerTurningWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getClientID() {
        return clientID;
    }

    public Rotation getRotation() {
        return rotation;
    }
}
