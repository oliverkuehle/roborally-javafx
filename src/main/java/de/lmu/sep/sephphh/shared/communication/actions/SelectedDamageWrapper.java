package de.lmu.sep.sephphh.shared.communication.actions;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;
import java.util.List;

public class SelectedDamageWrapper implements SuperWrapper {

    List<Card> cards;

    public SelectedDamageWrapper(List<Card> cards) {
        this.cards = cards;
    }

    public static JsonAdapter<SelectedDamageWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(SelectedDamageWrapper.class);
    }

    public static SelectedDamageWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<SelectedDamageWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<SelectedDamageWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public List<Card> getCards() {
        return cards;
    }
}