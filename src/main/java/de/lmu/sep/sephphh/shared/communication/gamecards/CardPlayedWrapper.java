package de.lmu.sep.sephphh.shared.communication.gamecards;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class CardPlayedWrapper implements SuperWrapper {
    int clientID;
    Card card;

    public CardPlayedWrapper(int clientID, Card card) {
        this.clientID = clientID;
        this.card = card;
    }

    public static JsonAdapter<CardPlayedWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(CardPlayedWrapper.class);
    }

    public static CardPlayedWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<CardPlayedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<CardPlayedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getClientID() {
        return clientID;
    }

    public Card getCard() {
        return card;
    }
}
