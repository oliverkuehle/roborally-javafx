package de.lmu.sep.sephphh.shared.communication.actions;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class CheckpointMovedWrapper implements SuperWrapper {
    int checkpointID;
    int x;
    int y;

    public CheckpointMovedWrapper(int checkpointID, int x, int y) {
        this.checkpointID = checkpointID;
        this.x = x;
        this.y = y;
    }

    public static JsonAdapter<CheckpointMovedWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(CheckpointMovedWrapper.class);
    }

    public static CheckpointMovedWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<CheckpointMovedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<CheckpointMovedWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getCheckpointID() {
        return checkpointID;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
