package de.lmu.sep.sephphh.shared.communication.turn.programmingphase;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;
import java.util.List;

public class YourCardsWrapper implements SuperWrapper {

    List<Card> cardsInHand;

    public YourCardsWrapper(List<Card> cardsInHand) {
        this.cardsInHand = cardsInHand;
    }

    public static JsonAdapter<YourCardsWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(YourCardsWrapper.class);
    }

    public static YourCardsWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<YourCardsWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<YourCardsWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public List<Card> getCardsInHand() {
        return cardsInHand;
    }
}
