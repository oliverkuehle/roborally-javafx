package de.lmu.sep.sephphh.shared.communication.turn.activationphase;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CurrentCardsWrapper implements SuperWrapper {
    List<CurrentCardOnClient> activeCards;

    /**
     * {
     * "clientID": 1,
     * "card": "MoveI"
     * }
     * @param currentCardsMap
     */
    public CurrentCardsWrapper(Map<Integer, Card> currentCardsMap) {
        activeCards = new ArrayList<>();
        for (Map.Entry<Integer, Card> entry : currentCardsMap.entrySet()) {
            CurrentCardOnClient currentCardOnClient = new CurrentCardOnClient(entry.getKey(), entry.getValue());
            activeCards.add(currentCardOnClient);
        }
    }

    public static JsonAdapter<CurrentCardsWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(CurrentCardsWrapper.class);
    }

    public static CurrentCardsWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<CurrentCardsWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public Map<Integer, Card> getMapFromJson() {
        Map<Integer, Card> currentCardsMap = new HashMap<>();
        for (CurrentCardOnClient activeCard : getActiveCards()) {
            currentCardsMap.put(activeCard.getClientID(), activeCard.getCard());
        }
        return currentCardsMap;
    }

    public List<CurrentCardOnClient> getActiveCards() {
        return activeCards;
    }

    public String wrapInJson() {
        JsonAdapter<CurrentCardsWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    private static class CurrentCardOnClient {
        int clientID;
        Card card;

        public CurrentCardOnClient(int clientID, Card card) {
            this.clientID = clientID;
            this.card = card;
        }

        public static JsonAdapter<CurrentCardOnClient> createJsonAdapterInstance() {
            Moshi moshi = new Moshi.Builder().build();
            return moshi.adapter(CurrentCardOnClient.class);
        }

        public static CurrentCardOnClient unwrapFromJson(String jsonString) throws IOException {
            JsonAdapter<CurrentCardOnClient> jsonAdapter = createJsonAdapterInstance();
            return jsonAdapter.fromJson(jsonString);
        }

        public String wrapInJson() {
            JsonAdapter<CurrentCardOnClient> jsonAdapter = createJsonAdapterInstance();
            return jsonAdapter.toJson(this);
        }

        public int getClientID() {
            return clientID;
        }

        public Card getCard() {
            return card;
        }
    }
}
