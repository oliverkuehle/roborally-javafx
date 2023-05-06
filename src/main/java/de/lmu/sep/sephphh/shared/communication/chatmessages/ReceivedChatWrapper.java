package de.lmu.sep.sephphh.shared.communication.chatmessages;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class ReceivedChatWrapper implements SuperWrapper {
    String message;
    int from;
    boolean isPrivate;

    public ReceivedChatWrapper(String message, int from, boolean isPrivate) {
        this.message = message;
        this.from = from;
        this.isPrivate = isPrivate;
    }

    public static JsonAdapter<ReceivedChatWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(ReceivedChatWrapper.class);
    }

    public static ReceivedChatWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<ReceivedChatWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<ReceivedChatWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public String getMessage() {
        return message;
    }

    public int getFrom() {
        return from;
    }

    public boolean isPrivate() {
        return isPrivate;
    }
}
