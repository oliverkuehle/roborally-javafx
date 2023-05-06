package de.lmu.sep.sephphh.shared.communication.turn.setupphase;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class StartingPointTakenWrapper implements SuperWrapper {
    int x;
    int y;
    int clientID;

    public StartingPointTakenWrapper(int x, int y, int clientID) {
        this.x = x;
        this.y = y;
        this.clientID = clientID;
    }

    public static JsonAdapter<StartingPointTakenWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(StartingPointTakenWrapper.class);
    }

    public static StartingPointTakenWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<StartingPointTakenWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<StartingPointTakenWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getClientID() {
        return clientID;
    }
}
