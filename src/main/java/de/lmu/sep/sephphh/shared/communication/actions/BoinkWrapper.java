package de.lmu.sep.sephphh.shared.communication.actions;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.Orientation;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class BoinkWrapper implements SuperWrapper {
    Orientation orientation;

    public BoinkWrapper(Orientation orientation) {
        this.orientation = orientation;
    }

    public static JsonAdapter<BoinkWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(BoinkWrapper.class);
    }

    public static BoinkWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<BoinkWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<BoinkWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }
}
