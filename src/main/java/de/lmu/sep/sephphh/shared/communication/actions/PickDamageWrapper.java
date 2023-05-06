package de.lmu.sep.sephphh.shared.communication.actions;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;
import java.util.List;

public class PickDamageWrapper implements SuperWrapper {

    int count;
    List<Card> availablePiles;

    public PickDamageWrapper(int count, List<Card> availablePiles) {
        this.count = count;
        this.availablePiles = availablePiles;
    }

    public static JsonAdapter<PickDamageWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(PickDamageWrapper.class);
    }

    public static PickDamageWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<PickDamageWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<PickDamageWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getCount() {
        return count;
    }

    public List<Card> getAvailablePiles() {
        return availablePiles;
    }
}