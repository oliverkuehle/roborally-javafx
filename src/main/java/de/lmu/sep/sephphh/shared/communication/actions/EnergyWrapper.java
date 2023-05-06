package de.lmu.sep.sephphh.shared.communication.actions;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.EnergySource;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class EnergyWrapper implements SuperWrapper {
    int clientID;
    int count;
    EnergySource source;

    public EnergyWrapper(int clientID, int count, EnergySource source) {
        this.clientID = clientID;
        this.count = count;
        this.source = source;
    }

    public static JsonAdapter<EnergyWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(EnergyWrapper.class);
    }

    public static EnergyWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<EnergyWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<EnergyWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getClientID() {
        return clientID;
    }

    public int getCount() {
        return count;
    }

    public EnergySource getSource() {
        return source;
    }
}
