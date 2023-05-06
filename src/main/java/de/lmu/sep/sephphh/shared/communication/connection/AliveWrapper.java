package de.lmu.sep.sephphh.shared.communication.connection;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class AliveWrapper implements SuperWrapper {

    public AliveWrapper() {
    }

    public static JsonAdapter<AliveWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(AliveWrapper.class);
    }

    public static AliveWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<AliveWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<AliveWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }
}
