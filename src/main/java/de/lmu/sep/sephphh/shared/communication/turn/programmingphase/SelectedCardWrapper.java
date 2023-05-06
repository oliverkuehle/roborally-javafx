package de.lmu.sep.sephphh.shared.communication.turn.programmingphase;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class SelectedCardWrapper implements SuperWrapper {
    Card card;
    int register;

    public SelectedCardWrapper(Card card, int register) {
        this.card = card;
        this.register = register;
    }

    public static JsonAdapter<SelectedCardWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(SelectedCardWrapper.class);
    }

    public static SelectedCardWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<SelectedCardWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<SelectedCardWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public Card getCard() {
        return card;
    }

    public int getRegister() {
        return register;
    }
}
