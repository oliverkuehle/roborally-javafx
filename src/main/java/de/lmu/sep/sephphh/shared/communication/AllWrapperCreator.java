package de.lmu.sep.sephphh.shared.communication;

import de.lmu.sep.sephphh.shared.*;
import de.lmu.sep.sephphh.shared.communication.actions.*;
import de.lmu.sep.sephphh.shared.communication.chatmessages.ReceivedChatWrapper;
import de.lmu.sep.sephphh.shared.communication.chatmessages.SendChatWrapper;
import de.lmu.sep.sephphh.shared.communication.connection.AliveWrapper;
import de.lmu.sep.sephphh.shared.communication.connection.HelloClientWrapper;
import de.lmu.sep.sephphh.shared.communication.connection.HelloServerWrapper;
import de.lmu.sep.sephphh.shared.communication.connection.WelcomeWrapper;
import de.lmu.sep.sephphh.shared.communication.gamecards.CardPlayedWrapper;
import de.lmu.sep.sephphh.shared.communication.gamecards.PlayCardWrapper;
import de.lmu.sep.sephphh.shared.communication.lobby.*;
import de.lmu.sep.sephphh.shared.communication.specialmessages.ConnectionUpdateWrapper;
import de.lmu.sep.sephphh.shared.communication.specialmessages.ErrorWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.ActivePhaseWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.CurrentPlayerWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.activationphase.CurrentCardsWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.activationphase.ReplaceCardWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.programmingphase.*;
import de.lmu.sep.sephphh.shared.communication.turn.setupphase.SetStartingPointWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.setupphase.StartingPointTakenWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.upgradephase.BuyUpgradeWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.upgradephase.ExchangeShopWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.upgradephase.RefillShopWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.upgradephase.UpgradeBoughtWrapper;

import java.util.List;
import java.util.Map;

import static de.lmu.sep.sephphh.shared.communication.AllWrapper.MessageType.Error;
import static de.lmu.sep.sephphh.shared.communication.AllWrapper.MessageType.*;

/**
 * Creates AllWrappers from each minor wrapper
 *
 * @author Mario Sögtrop
 */
public class AllWrapperCreator {

    // 2. Creators for connection package
    public static AllWrapper createHelloClient(String protocol) {
        HelloClientWrapper wrapper = new HelloClientWrapper(protocol);
        return new AllWrapper(HelloClient, wrapper);
    }

    public static AllWrapper createAlive() {
        AliveWrapper wrapper = new AliveWrapper();
        return new AllWrapper(Alive, wrapper);
    }

    public static AllWrapper createHelloServer(String group, boolean isAI, String protocol) {
        HelloServerWrapper wrapper = new HelloServerWrapper(group, isAI, protocol);
        return new AllWrapper(HelloServer, wrapper);
    }

    public static AllWrapper createWelcome(int clientID) {
        WelcomeWrapper wrapper = new WelcomeWrapper(clientID);
        return new AllWrapper(Welcome, wrapper);
    }

    // 3. Creators for lobby package
    public static AllWrapper createPlayerValues(String name, int figure) {
        PlayerValuesWrapper wrapper = new PlayerValuesWrapper(name, figure);
        return new AllWrapper(PlayerValues, wrapper);
    }

    public static AllWrapper createPlayerAdded(int clientID, String name, int figure) {
        PlayerAddedWrapper wrapper = new PlayerAddedWrapper(clientID, name, figure);
        return new AllWrapper(PlayerAdded, wrapper);
    }

    public static AllWrapper createSetStatus(boolean ready) {
        SetStatusWrapper wrapper = new SetStatusWrapper(ready);
        return new AllWrapper(SetStatus, wrapper);
    }

    public static AllWrapper createPlayerStatus(int clientID, boolean ready) {
        PlayerStatusWrapper wrapper = new PlayerStatusWrapper(clientID, ready);
        return new AllWrapper(PlayerStatus, wrapper);
    }

    public static AllWrapper createSelectMap(List<BoardName> availableMapsList) {
        SelectMapWrapper wrapper = new SelectMapWrapper(availableMapsList);
        return new AllWrapper(SelectMap, wrapper);
    }

    public static AllWrapper createMapSelected(BoardName map) {
        MapSelectedWrapper wrapper = new MapSelectedWrapper(map);
        return new AllWrapper(MapSelected, wrapper);
    }

    public static AllWrapper createGameStarted(BoardName mapName) throws Exception {
        GameStartedWrapper wrapper = new GameStartedWrapper(mapName);
        return new AllWrapper(GameStarted, wrapper);
    }

    // 4. Creators for chat package
    public static AllWrapper createSendChat(String message, int to) {
        SendChatWrapper wrapper = new SendChatWrapper(message, to);
        return new AllWrapper(SendChat, wrapper);
    }

    public static AllWrapper createReceivedChat(String message, int from, boolean isPrivate) {
        ReceivedChatWrapper wrapper = new ReceivedChatWrapper(message, from, isPrivate);
        return new AllWrapper(ReceivedChat, wrapper);
    }

    //5. Special messages package

    public static AllWrapper createError(String error) {
        ErrorWrapper wrapper = new ErrorWrapper(error);
        return new AllWrapper(Error, wrapper);
    }

    public static AllWrapper createConnectionUpdate(int clientID, boolean isConnected, String action) {
        ConnectionUpdateWrapper wrapper = new ConnectionUpdateWrapper(clientID, isConnected, action);
        return new AllWrapper(ConnectionUpdate, wrapper);
    }

    //6. PlayCards
    public static AllWrapper createPlayCard(Card card) {
        PlayCardWrapper wrapper = new PlayCardWrapper(card);
        return new AllWrapper(PlayCard, wrapper);
    }

    public static AllWrapper createCardPlayed(int clientID, Card card) {
        CardPlayedWrapper wrapper = new CardPlayedWrapper(clientID, card);
        return new AllWrapper(CardPlayed, wrapper);
    }

    //7. Turn

    public static AllWrapper createCurrentPlayer(int clientID) {
        CurrentPlayerWrapper wrapper = new CurrentPlayerWrapper(clientID);
        return new AllWrapper(CurrentPlayer, wrapper);
    }

    public static AllWrapper createActivePhase(int phase) {
        ActivePhaseWrapper wrapper = new ActivePhaseWrapper(phase);
        return new AllWrapper(ActivePhase, wrapper);
    }

    // 7.1 Setup phase

    public static AllWrapper createSetStartingPoint(int x, int y) {
        SetStartingPointWrapper wrapper = new SetStartingPointWrapper(x, y);
        return new AllWrapper(SetStartingPoint, wrapper);
    }

    public static AllWrapper createStartingPointTaken(Coordinates position, int clientID) {
        StartingPointTakenWrapper wrapper = new StartingPointTakenWrapper(position.getXAxis(), position.getYAxis(), clientID);
        return new AllWrapper(StartingPointTaken, wrapper);
    }

    // 7.2 Upgrade phase

    public static AllWrapper createRefillShop(List<Card> cards) {
        RefillShopWrapper wrapper = new RefillShopWrapper(cards);
        return new AllWrapper(RefillShop, wrapper);
    }

    public static AllWrapper createExchangeShop(List<Card> cards) {
        ExchangeShopWrapper wrapper = new ExchangeShopWrapper(cards);
        return new AllWrapper(ExchangeShop, wrapper);
    }

    public static AllWrapper createBuyUpgrade(boolean isBuying, Card card) {
        BuyUpgradeWrapper wrapper = new BuyUpgradeWrapper(isBuying, card);
        return new AllWrapper(BuyUpgrade, wrapper);
    }

    public static AllWrapper createUpgradeBought(int clientID, Card card) {
        UpgradeBoughtWrapper wrapper = new UpgradeBoughtWrapper(clientID, card);
        return new AllWrapper(UpgradeBought, wrapper);
    }

    // 7.3 Programming phase

    public static AllWrapper createYourCards(List<Card> cardsInHand) {
        YourCardsWrapper wrapper = new YourCardsWrapper(cardsInHand);
        return new AllWrapper(YourCards, wrapper);
    }

    public static AllWrapper createNotYourCards(int clientID, int cardsInHand) {
        NotYourCardsWrapper wrapper = new NotYourCardsWrapper(clientID, cardsInHand);
        return new AllWrapper(NotYourCards, wrapper);
    }

    public static AllWrapper createShuffleCoding(int clientID) {
        ShuffleCodingWrapper wrapper = new ShuffleCodingWrapper(clientID);
        return new AllWrapper(ShuffleCoding, wrapper);
    }

    public static AllWrapper createSelectedCard(Card card, int register) {
        SelectedCardWrapper wrapper = new SelectedCardWrapper(card, register);
        return new AllWrapper(SelectedCard, wrapper);
    }

    public static AllWrapper createCardSelected(int clientID, int register, boolean filled) {
        CardSelectedWrapper wrapper = new CardSelectedWrapper(clientID, register, filled);
        return new AllWrapper(CardSelected, wrapper);
    }

    public static AllWrapper createSelectionFinished(int clientID) {
        SelectionFinishedWrapper wrapper = new SelectionFinishedWrapper(clientID);
        return new AllWrapper(SelectionFinished, wrapper);
    }

    public static AllWrapper createTimerStarted() {
        TimerStartedWrapper wrapper = new TimerStartedWrapper();
        return new AllWrapper(TimerStarted, wrapper);
    }

    public static AllWrapper createTimerEnded(List<Integer> clientIDs) {
        TimerEndedWrapper wrapper = new TimerEndedWrapper(clientIDs);
        return new AllWrapper(TimerEnded, wrapper);
    }

    public static AllWrapper createCardsYouGotNow(List<Card> cards) {
        CardsYouGotNowWrapper wrapper = new CardsYouGotNowWrapper(cards);
        return new AllWrapper(CardsYouGotNow, wrapper);
    }

    // 7.4 Activation phase

    public static AllWrapper createCurrentCards(Map<Integer, Card> currentCardsMap) {
        CurrentCardsWrapper wrapper = new CurrentCardsWrapper(currentCardsMap);
        return new AllWrapper(CurrentCards, wrapper);
    }

    public static AllWrapper createReplaceCard(int register, Card newCard, int clientID) {
        ReplaceCardWrapper wrapper = new ReplaceCardWrapper(register, newCard, clientID);
        return new AllWrapper(ReplaceCard, wrapper);
    }

    // 8. actions

    public static AllWrapper createMovement(int clientID, Coordinates position) {
        MovementWrapper wrapper = new MovementWrapper(clientID, position.getXAxis(), position.getYAxis());
        return new AllWrapper(Movement, wrapper);
    }

    public static AllWrapper createPlayerTurning(int clientID, Rotation rotation) {
        PlayerTurningWrapper wrapper = new PlayerTurningWrapper(clientID, rotation);
        return new AllWrapper(PlayerTurning, wrapper);
    }

    public static AllWrapper createDrawDamage(int clientID, List<Card> cards) {
        DrawDamageWrapper wrapper = new DrawDamageWrapper(clientID, cards);
        return new AllWrapper(DrawDamage, wrapper);
    }

    public static AllWrapper createPickDamage(int count, List<Card> availablePiles) {
        PickDamageWrapper wrapper = new PickDamageWrapper(count, availablePiles);
        return new AllWrapper(PickDamage, wrapper);
    }

    public static AllWrapper createSelectedDamage(List<Card> cards) {
        SelectedDamageWrapper wrapper = new SelectedDamageWrapper(cards);
        return new AllWrapper(SelectedDamage, wrapper);
    }

    public static AllWrapper createAnimation(AnimationType type) {
        AnimationWrapper wrapper = new AnimationWrapper(type);
        return new AllWrapper(Animation, wrapper);
    }

    public static AllWrapper createReboot(int clientID) {
        RebootWrapper wrapper = new RebootWrapper(clientID);
        return new AllWrapper(Reboot, wrapper);
    }

    public static AllWrapper createRebootDirection(Orientation direction) {
        RebootDirectionWrapper wrapper = new RebootDirectionWrapper(direction);
        return new AllWrapper(RebootDirection, wrapper);
    }

    public static AllWrapper createEnergy(int clientID, int count, EnergySource source) {
        EnergyWrapper wrapper = new EnergyWrapper(clientID, count, source);
        return new AllWrapper(Energy, wrapper);
    }

    public static AllWrapper createCheckPointReached(int clientID, int number) {
        CheckpointReachedWrapper wrapper = new CheckpointReachedWrapper(clientID, number);
        return new AllWrapper(CheckpointReached, wrapper);
    }

    public static AllWrapper createGameFinished(int clientID) {
        GameFinishedWrapper wrapper = new GameFinishedWrapper(clientID);
        return new AllWrapper(GameFinished, wrapper);
    }


    public static AllWrapper createCheckpointMoved(int checkpointID, Coordinates coordinates) {
        CheckpointMovedWrapper wrapper = new CheckpointMovedWrapper(checkpointID, coordinates.getXAxis(), coordinates.getYAxis());
        return new AllWrapper(CheckpointMoved, wrapper);
    }

    public static AllWrapper createChooseRegister(int register) {
        ChooseRegisterWrapper wrapper = new ChooseRegisterWrapper(register);
        return new AllWrapper(ChooseRegister, wrapper);
    }

    public static AllWrapper createRegisterChosen(int clientID, int register) {
        RegisterChosenWrapper wrapper = new RegisterChosenWrapper(clientID, register);
        return new AllWrapper(RegisterChosen, wrapper);
    }

    public static AllWrapper createReturnCards(List<Card> cards) {
        ReturnCardsWrapper wrapper = new ReturnCardsWrapper(cards);
        return new AllWrapper(ReturnCards, wrapper);
    }
}
