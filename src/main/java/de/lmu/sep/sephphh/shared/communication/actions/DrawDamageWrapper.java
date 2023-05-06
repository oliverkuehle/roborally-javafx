package de.lmu.sep.sephphh.shared.communication.actions;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;
import java.util.List;

public class DrawDamageWrapper implements SuperWrapper {
    int clientID;
    List<Card> cards;

    public DrawDamageWrapper(int clientID, List<Card> cards) {
        this.clientID = clientID;
        this.cards = cards;
    }

    public static JsonAdapter<DrawDamageWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(DrawDamageWrapper.class);
    }

    public static DrawDamageWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<DrawDamageWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<DrawDamageWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getClientID() {
        return clientID;
    }

    public List<Card> getCards() {
        return cards;
    }
}