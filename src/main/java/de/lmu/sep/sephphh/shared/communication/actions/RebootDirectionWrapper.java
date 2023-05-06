package de.lmu.sep.sephphh.shared.communication.actions;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.Orientation;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class RebootDirectionWrapper implements SuperWrapper {
    Orientation direction;

    public RebootDirectionWrapper(Orientation direction) {
        this.direction = direction;
    }

    public static JsonAdapter<RebootDirectionWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(RebootDirectionWrapper.class);
    }

    public static RebootDirectionWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<RebootDirectionWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<RebootDirectionWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public Orientation getDirection() {
        return direction;
    }
}
