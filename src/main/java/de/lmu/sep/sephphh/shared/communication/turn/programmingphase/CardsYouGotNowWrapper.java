package de.lmu.sep.sephphh.shared.communication.turn.programmingphase;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;
import java.util.List;

public class CardsYouGotNowWrapper implements SuperWrapper {
    List<Card> cards;

    public CardsYouGotNowWrapper(List<Card> cards) {
        this.cards = cards;
    }

    public static JsonAdapter<CardsYouGotNowWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(CardsYouGotNowWrapper.class);
    }

    public static CardsYouGotNowWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<CardsYouGotNowWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<CardsYouGotNowWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public List<Card> getCards() {
        return cards;
    }
}
