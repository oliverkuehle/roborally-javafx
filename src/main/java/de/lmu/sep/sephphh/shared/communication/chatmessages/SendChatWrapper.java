package de.lmu.sep.sephphh.shared.communication.chatmessages;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class SendChatWrapper implements SuperWrapper {
    String message;
    int to;

    public SendChatWrapper(String message, int to) {
        this.message = message;
        this.to = to;
    }

    public static JsonAdapter<SendChatWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(SendChatWrapper.class);
    }

    public static SendChatWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<SendChatWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<SendChatWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public String getMessage() {
        return message;
    }

    public int getTo() {
        return to;
    }
}
