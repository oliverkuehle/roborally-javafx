package de.lmu.sep.sephphh.shared.communication.actions;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;
import java.util.List;

public class DiscardSomeWrapper implements SuperWrapper {
    List<Card> cards;

    public DiscardSomeWrapper(List<Card> cards) {
        this.cards = cards;
    }

    public static JsonAdapter<DiscardSomeWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(DiscardSomeWrapper.class);
    }

    public static DiscardSomeWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<DiscardSomeWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<DiscardSomeWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public List<Card> getCards() {
        return cards;
    }
}
