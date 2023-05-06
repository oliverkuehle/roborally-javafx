package de.lmu.sep.sephphh.shared.communication.turn.activationphase;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class ReplaceCardWrapper implements SuperWrapper {
    int register;
    Card newCard;
    int clientID;

    public ReplaceCardWrapper(int register, Card newCard, int clientID) {
        this.register = register;
        this.newCard = newCard;
        this.clientID = clientID;
    }

    public static JsonAdapter<ReplaceCardWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(ReplaceCardWrapper.class);
    }

    public static ReplaceCardWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<ReplaceCardWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<ReplaceCardWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getRegister() {
        return register;
    }

    public Card getNewCard() {
        return newCard;
    }

    public int getClientID() {
        return clientID;
    }
}
