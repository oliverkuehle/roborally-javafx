package de.lmu.sep.sephphh.shared.communication.connection;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.AllWrapper;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class HelloClientWrapper implements SuperWrapper {
    String protocol;

    public HelloClientWrapper(String protocol) {
        this.protocol = protocol;
    }

    public static JsonAdapter<HelloClientWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(HelloClientWrapper.class);
    }

    public static HelloClientWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<HelloClientWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<HelloClientWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public String getProtocol() {
        return protocol;
    }
}
