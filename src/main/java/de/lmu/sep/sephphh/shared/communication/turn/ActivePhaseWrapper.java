package de.lmu.sep.sephphh.shared.communication.turn;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class ActivePhaseWrapper implements SuperWrapper {
    int phase;

    public ActivePhaseWrapper(int phase) {
        this.phase = phase;
    }

    public static JsonAdapter<ActivePhaseWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(ActivePhaseWrapper.class);
    }

    public static ActivePhaseWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<ActivePhaseWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<ActivePhaseWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getPhase() {
        return phase;
    }
}
