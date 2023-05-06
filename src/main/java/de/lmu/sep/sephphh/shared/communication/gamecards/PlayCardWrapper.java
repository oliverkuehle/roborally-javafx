package de.lmu.sep.sephphh.shared.communication.gamecards;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class PlayCardWrapper implements SuperWrapper {
    Card card;

    public PlayCardWrapper(Card card) {
        this.card = card;
    }

    public static JsonAdapter<PlayCardWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(PlayCardWrapper.class);
    }

    public static PlayCardWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<PlayCardWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<PlayCardWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public Card getCard() {
        return card;
    }
}
