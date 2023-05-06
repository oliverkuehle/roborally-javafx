package de.lmu.sep.sephphh.shared.communication.lobby;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.BoardName;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;
import java.util.List;

public class SelectMapWrapper implements SuperWrapper {
    List<BoardName> availableMapsList;

    public SelectMapWrapper(List<BoardName> availableMapsList) {
        this.availableMapsList = availableMapsList;
    }

    public static JsonAdapter<SelectMapWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(SelectMapWrapper.class);
    }

    public static SelectMapWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<SelectMapWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString.replaceAll(" ", ""));
    }

    public String wrapInJson() {
        JsonAdapter<SelectMapWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public List<BoardName> getAvailableMapsList() {
        return availableMapsList;
    }
}
