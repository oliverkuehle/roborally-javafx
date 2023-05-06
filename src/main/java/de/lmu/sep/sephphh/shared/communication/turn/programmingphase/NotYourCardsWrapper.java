package de.lmu.sep.sephphh.shared.communication.turn.programmingphase;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class NotYourCardsWrapper implements SuperWrapper {
    int clientID;
    int cardsInHand;

    public NotYourCardsWrapper(int clientID, int cardsInHand) {
        this.clientID = clientID;
        this.cardsInHand = cardsInHand;
    }

    public static JsonAdapter<NotYourCardsWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(NotYourCardsWrapper.class);
    }

    public static NotYourCardsWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<NotYourCardsWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<NotYourCardsWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getClientID() {
        return clientID;
    }

    public int getCardsInHand() {
        return cardsInHand;
    }
}
