package de.lmu.sep.sephphh.shared.communication.connection;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class HelloServerWrapper implements SuperWrapper {
    String group;
    boolean isAI;
    String protocol;

    public HelloServerWrapper(String group, boolean isAI, String protocol) {
        this.group = group;
        this.isAI = isAI;
        this.protocol = protocol;
    }

    public static JsonAdapter<HelloServerWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(HelloServerWrapper.class);
    }

    public static HelloServerWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<HelloServerWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<HelloServerWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public String getGroup() {
        return group;
    }

    public boolean isAI() {
        return isAI;
    }

    public String getProtocol() {
        return protocol;
    }
}
