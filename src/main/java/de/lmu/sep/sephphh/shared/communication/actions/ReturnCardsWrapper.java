package de.lmu.sep.sephphh.shared.communication.actions;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;
import java.util.List;

public class ReturnCardsWrapper implements SuperWrapper {
    List<Card> cards;

    public ReturnCardsWrapper(List<Card> cards) {
        this.cards = cards;
    }

    public static JsonAdapter<ReturnCardsWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(ReturnCardsWrapper.class);
    }

    public static ReturnCardsWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<ReturnCardsWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<ReturnCardsWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public List<Card> getCards() {
        return cards;
    }
}
