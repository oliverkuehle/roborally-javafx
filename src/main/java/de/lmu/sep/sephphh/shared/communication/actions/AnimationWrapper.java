package de.lmu.sep.sephphh.shared.communication.actions;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.AnimationType;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class AnimationWrapper implements SuperWrapper {
    AnimationType type;

    public AnimationWrapper(AnimationType type) {
        this.type = type;
    }

    public static JsonAdapter<AnimationWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(AnimationWrapper.class);
    }

    public static AnimationWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<AnimationWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<AnimationWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public AnimationType getType() {
        return type;
    }
}
