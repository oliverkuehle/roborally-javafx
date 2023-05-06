package de.lmu.sep.sephphh.shared.communication.turn.upgradephase;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class BuyUpgradeWrapper implements SuperWrapper {
    boolean isBuying;
    Card card;

    public BuyUpgradeWrapper(boolean isBuying, Card card) {
        this.isBuying = isBuying;
        this.card = card;
    }

    public static JsonAdapter<BuyUpgradeWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(BuyUpgradeWrapper.class);
    }

    public static BuyUpgradeWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<BuyUpgradeWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<BuyUpgradeWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public boolean isBuying() {
        return isBuying;
    }

    public Card getCard() {
        return card;
    }
}
