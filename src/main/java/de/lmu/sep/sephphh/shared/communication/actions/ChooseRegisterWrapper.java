package de.lmu.sep.sephphh.shared.communication.actions;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class ChooseRegisterWrapper implements SuperWrapper {
    int register;

    public ChooseRegisterWrapper(int register) {
        this.register = register;
    }

    public static JsonAdapter<ChooseRegisterWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(ChooseRegisterWrapper.class);
    }

    public static ChooseRegisterWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<ChooseRegisterWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<ChooseRegisterWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getRegister() {
        return register;
    }
}
