package de.lmu.sep.sephphh.shared.communication.turn.upgradephase;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;
import java.util.List;

public class ExchangeShopWrapper implements SuperWrapper {
    List<Card> cards;

    public ExchangeShopWrapper(List<Card> cards) {
        this.cards = cards;
    }

    public static JsonAdapter<ExchangeShopWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(ExchangeShopWrapper.class);
    }

    public static ExchangeShopWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<ExchangeShopWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<ExchangeShopWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public List<Card> getCards() {
        return cards;
    }
}
