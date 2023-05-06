package de.lmu.sep.sephphh.shared.communication.turn.programmingphase;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class TimerStartedWrapper implements SuperWrapper {

    public TimerStartedWrapper() {
    }

    public static JsonAdapter<TimerStartedWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(TimerStartedWrapper.class);
    }

    public static TimerStartedWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<TimerStartedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<TimerStartedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }
}
