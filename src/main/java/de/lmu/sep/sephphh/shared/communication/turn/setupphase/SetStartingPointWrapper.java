package de.lmu.sep.sephphh.shared.communication.turn.setupphase;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class SetStartingPointWrapper implements SuperWrapper {
    int x;
    int y;

    public SetStartingPointWrapper(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public static JsonAdapter<SetStartingPointWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(SetStartingPointWrapper.class);
    }

    public static SetStartingPointWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<SetStartingPointWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<SetStartingPointWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Coordinates getPostion(){
        return new Coordinates(x, y);
    }
}
