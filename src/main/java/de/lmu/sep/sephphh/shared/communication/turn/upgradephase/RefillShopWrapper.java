package de.lmu.sep.sephphh.shared.communication.turn.upgradephase;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;
import java.util.List;

public class RefillShopWrapper implements SuperWrapper {
    List<Card> cards;

    public RefillShopWrapper(List<Card> cards) {
        this.cards = cards;
    }

    public static JsonAdapter<RefillShopWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(RefillShopWrapper.class);
    }

    public static RefillShopWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<RefillShopWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<RefillShopWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public List<Card> getCards() {
        return cards;
    }
}
