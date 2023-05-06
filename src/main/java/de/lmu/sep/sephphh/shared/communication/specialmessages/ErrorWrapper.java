package de.lmu.sep.sephphh.shared.communication.specialmessages;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class ErrorWrapper implements SuperWrapper {
    String error;

    public ErrorWrapper(String error) {
        this.error = error;
    }

    public static JsonAdapter<ErrorWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(ErrorWrapper.class);
    }

    public static ErrorWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<ErrorWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<ErrorWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public String getError() {
        return error;
    }
}
