package de.lmu.sep.sephphh.shared.communication.turn.programmingphase;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class CardSelectedWrapper implements SuperWrapper {
    int clientID;
    int register;
    boolean filled;

    public CardSelectedWrapper(int clientID, int register, boolean filled) {
        this.clientID = clientID;
        this.register = register;
        this.filled = filled;
    }

    public static JsonAdapter<CardSelectedWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(CardSelectedWrapper.class);
    }

    public static CardSelectedWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<CardSelectedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<CardSelectedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getClientID() {
        return clientID;
    }

    public int getRegister() {
        return register;
    }

    public boolean isFilled() {
        return filled;
    }
}
