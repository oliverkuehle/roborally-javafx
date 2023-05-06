package de.lmu.sep.sephphh.shared.communication.turn.programmingphase;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;
import java.util.List;

public class TimerEndedWrapper implements SuperWrapper {
    List<Integer> clientIDs;

    public TimerEndedWrapper(List<Integer> clientIDs) {
        this.clientIDs = clientIDs;
    }

    public static JsonAdapter<TimerEndedWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(TimerEndedWrapper.class);
    }

    public static TimerEndedWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<TimerEndedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<TimerEndedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public List<Integer> getClientIDs() {
        return clientIDs;
    }
}
