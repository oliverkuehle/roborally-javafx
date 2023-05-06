package de.lmu.sep.sephphh.shared.communication.actions;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;

public class RegisterChosenWrapper implements SuperWrapper {
    int clientID;
    int register;

    public RegisterChosenWrapper(int clientID, int register) {
        this.clientID = clientID;
        this.register = register;
    }

    public static JsonAdapter<RegisterChosenWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(RegisterChosenWrapper.class);
    }

    public static RegisterChosenWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<RegisterChosenWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<RegisterChosenWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public int getClientID() {
        return clientID;
    }

    public int getRegister() {
        return register;
    }
}
