package de.lmu.sep.sephphh.shared.communication.turn.upgradephase;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class UpgradeBoughtWrapper implements SuperWrapper {
    int clientID;
    Card card;

    public UpgradeBoughtWrapper(int clientID, Card card) {
        this.clientID = clientID;
        this.card = card;
    }

    public static JsonAdapter<UpgradeBoughtWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(UpgradeBoughtWrapper.class);
    }

    public static UpgradeBoughtWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<UpgradeBoughtWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<UpgradeBoughtWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getClientID() {
        return clientID;
    }

    public Card getCard() {
        return card;
    }
}
