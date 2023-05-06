package de.lmu.sep.sephphh.shared.communication.lobby;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class SetStatusWrapper implements SuperWrapper {
    boolean ready;

    public SetStatusWrapper(boolean ready) {
        this.ready = ready;
    }

    public static JsonAdapter<SetStatusWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(SetStatusWrapper.class);
    }

    public static SetStatusWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<SetStatusWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<SetStatusWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public boolean isReady() {
        return ready;
    }
}
