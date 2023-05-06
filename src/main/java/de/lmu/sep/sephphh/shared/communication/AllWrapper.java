package de.lmu.sep.sephphh.shared.communication;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.communication.actions.*;
import de.lmu.sep.sephphh.shared.communication.chatmessages.*;
import de.lmu.sep.sephphh.shared.communication.connection.*;
import de.lmu.sep.sephphh.shared.communication.gamecards.*;
import de.lmu.sep.sephphh.shared.communication.lobby.*;
import de.lmu.sep.sephphh.shared.communication.specialmessages.*;
import de.lmu.sep.sephphh.shared.communication.turn.*;
import de.lmu.sep.sephphh.shared.communication.turn.activationphase.*;
import de.lmu.sep.sephphh.shared.communication.turn.programmingphase.*;
import de.lmu.sep.sephphh.shared.communication.turn.setupphase.*;
import de.lmu.sep.sephphh.shared.communication.turn.upgradephase.BuyUpgradeWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.upgradephase.ExchangeShopWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.upgradephase.RefillShopWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.upgradephase.UpgradeBoughtWrapper;

import java.io.IOException;

/**
 * This class wraps all other Wrappers in another one for determining which wrapper is sent between Client and Server
 * @author Mario Sögtrop
 */
public class AllWrapper {
    public MessageType messageType;
    public SuperWrapper messageBody;

    public AllWrapper(MessageType messageType, SuperWrapper messageBody) {
        this.messageType = messageType;
        this.messageBody = messageBody;
    }

    /**
     * Creates a JsonAdapterInstance. Labels in the PolymorphicJsonAdapterFactory have to be the same as all possible contents in messageType
     * @author Mario Sögtrop
     */
    public static JsonAdapter<AllWrapper> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder()
            .add(PolymorphicJsonAdapterFactory.of(SuperWrapper.class, "messageType")
                // 2. Verbindungsaufbau
                .withSubtype(HelloClientWrapper.class, "HelloClient")
                .withSubtype(AliveWrapper.class, "Alive")
                .withSubtype(HelloServerWrapper.class, "HelloServer")
                .withSubtype(WelcomeWrapper.class, "Welcome")
                // 3. Lobby
                .withSubtype(PlayerValuesWrapper.class, "PlayerValues")
                .withSubtype(PlayerAddedWrapper.class, "PlayerAdded")
                .withSubtype(SetStatusWrapper.class, "SetStatus")
                .withSubtype(PlayerStatusWrapper.class, "PlayerStatus")
                .withSubtype(SelectMapWrapper.class, "SelectMap")
                .withSubtype(MapSelectedWrapper.class, "MapSelected")
                .withSubtype(GameStartedWrapper.class, "GameStarted")
                // 4. Chatnachrichten
                .withSubtype(SendChatWrapper.class, "SendChat")
                .withSubtype(ReceivedChatWrapper.class, "ReceivedChat")
                // 5. Besondere Nachrichten
                .withSubtype(ErrorWrapper.class, "Error")
                .withSubtype(ConnectionUpdateWrapper.class, "ConnectionUpdate")
                // 6. Spielkarten
                .withSubtype(PlayCardWrapper.class, "PlayCard")
                .withSubtype(CardPlayedWrapper.class, "CardPlayed")
                // 7. Spielzug abhandeln
                .withSubtype(CurrentPlayerWrapper.class, "CurrentPlayer")
                .withSubtype(ActivePhaseWrapper.class, "ActivePhase")
                // 7.1 Aufbauphase
                .withSubtype(SetStartingPointWrapper.class, "SetStartingPoint")
                .withSubtype(StartingPointTakenWrapper.class, "StartingPointTaken")
                // 7.2 Upgradephase
                .withSubtype(BuyUpgradeWrapper.class, "BuyUpgrade")
                .withSubtype(ExchangeShopWrapper.class, "ExchangeShop")
                .withSubtype(RefillShopWrapper.class, "RefillShop")
                .withSubtype(UpgradeBoughtWrapper.class, "UpgradeBought")
                // 7.3 Programmierphase
                .withSubtype(YourCardsWrapper.class, "YourCards")
                .withSubtype(NotYourCardsWrapper.class, "NotYourCards")
                .withSubtype(ShuffleCodingWrapper.class, "ShuffleCoding")
                .withSubtype(SelectedCardWrapper.class, "SelectedCard")
                .withSubtype(CardSelectedWrapper.class, "CardSelected")
                .withSubtype(SelectionFinishedWrapper.class, "SelectionFinished")
                .withSubtype(TimerStartedWrapper.class, "TimerStarted")
                .withSubtype(TimerEndedWrapper.class, "TimerEnded")
                .withSubtype(CardsYouGotNowWrapper.class, "CardsYouGotNow")
                // 7.4 Aktivierungsphase
                .withSubtype(CurrentCardsWrapper.class, "CurrentCards")
                .withSubtype(ReplaceCardWrapper.class, "ReplaceCard")
                // 8. Aktionen, Ereignisse und Effekte
                .withSubtype(MovementWrapper.class, "Movement")
                .withSubtype(PlayerTurningWrapper.class, "PlayerTurning")
                .withSubtype(DrawDamageWrapper.class, "DrawDamage")
                .withSubtype(PickDamageWrapper.class, "PickDamage")
                .withSubtype(SelectedDamageWrapper.class, "SelectedDamage")
                .withSubtype(AnimationWrapper.class, "Animation")
                .withSubtype(RebootWrapper.class, "Reboot")
                .withSubtype(RebootDirectionWrapper.class, "RebootDirection")
                .withSubtype(EnergyWrapper.class, "Energy")
                .withSubtype(CheckpointReachedWrapper.class, "CheckpointReached")
                .withSubtype(GameFinishedWrapper.class, "GameFinished")
                .withSubtype(BoinkWrapper.class, "Boink")
                .withSubtype(CheckpointMovedWrapper.class, "CheckpointMoved")
                .withSubtype(ChooseRegisterWrapper.class, "ChooseRegister")
                .withSubtype(DiscardSomeWrapper.class, "DiscardSome")
                .withSubtype(RegisterChosenWrapper.class, "RegisterChosen")
                .withSubtype(ReturnCardsWrapper.class, "ReturnCards")
            )
            .build();
        return moshi.adapter(AllWrapper.class);
    }

    /**
     * @param jsonString String in JSON-Format
     * @return AllWrapper created from the JSON-String
     * @throws IOException necessary for all unwrapping-Processes
     * @author Mario Sögtrop
     */
    public static AllWrapper unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<AllWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    /**
     * Wraps an AllWrapper in a JSON-String
     * @return String in JSON-Format
     * @author Mario Sögtrop
     */
    public String wrapInJson() {
        JsonAdapter<AllWrapper> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    // GETTER AND SETTER
    public MessageType getMessageType() {
        return messageType;
    }

    public SuperWrapper getMessageBody() {
        return messageBody;
    }

    /**
     * Enum for all types of messages. <p>
     * Updated to network protocol 2.0
     */
    public enum MessageType {

        // 2. Verbindungsaufbau
        HelloClient,
        Alive,
        HelloServer,
        Welcome,

        // 3. Lobby
        PlayerValues,
        PlayerAdded,
        SetStatus,
        PlayerStatus,
        SelectMap,
        MapSelected,
        GameStarted,

        // 4. Chatnachrichten
        SendChat,
        ReceivedChat,

        // 5. Besondere Nachrichten
        Error,
        ConnectionUpdate,

        // 6. Spielkarten
        PlayCard,
        CardPlayed,

        // 7. Spielzug abhandeln
        CurrentPlayer,
        ActivePhase,

        // 7.1 Aufbauphase
        SetStartingPoint,
        StartingPointTaken,

        // 7.2 Upgradephase
        RefillShop,
        ExchangeShop,
        BuyUpgrade,
        UpgradeBought,

        // 7.3 Programmierphase
        YourCards,
        NotYourCards,
        ShuffleCoding,
        SelectedCard,
        CardSelected,
        SelectionFinished,
        TimerStarted,
        TimerEnded,
        CardsYouGotNow,

        // 7.4 Aktivierungsphase
        CurrentCards,
        ReplaceCard,

        // 8. Aktionen, Ereignisse und Effekte
        Movement,
        PlayerTurning,
        DrawDamage,
        PickDamage,
        SelectedDamage,
        Animation,
        Reboot,
        RebootDirection,
        Energy,
        CheckpointReached,
        GameFinished,
        DiscardSome,
        Boink,
        CheckpointMoved,
        ChooseRegister,
        RegisterChosen,
        ReturnCards
    }
}
