package de.lmu.sep.sephphh.client.communication;

import de.lmu.sep.sephphh.shared.communication.AllWrapper;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;
import de.lmu.sep.sephphh.shared.communication.actions.*;
import de.lmu.sep.sephphh.shared.communication.chatmessages.ReceivedChatWrapper;
import de.lmu.sep.sephphh.shared.communication.connection.HelloClientWrapper;
import de.lmu.sep.sephphh.shared.communication.connection.WelcomeWrapper;
import de.lmu.sep.sephphh.shared.communication.gamecards.CardPlayedWrapper;
import de.lmu.sep.sephphh.shared.communication.lobby.*;
import de.lmu.sep.sephphh.shared.communication.specialmessages.ConnectionUpdateWrapper;
import de.lmu.sep.sephphh.shared.communication.specialmessages.ErrorWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.ActivePhaseWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.CurrentPlayerWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.activationphase.ReplaceCardWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.programmingphase.*;
import de.lmu.sep.sephphh.shared.communication.turn.setupphase.StartingPointTakenWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.upgradephase.ExchangeShopWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.upgradephase.RefillShopWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.upgradephase.UpgradeBoughtWrapper;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.Socket;

/**
 * @author Oliver Kühle, Katharina Urban, Tatevik Gevorgyan, Mario Sögtrop
 */
public class ReceivedWrapperHandler {

    private static ReceivedWrapperHandler singleton = null;
    private WrapperListener incomingWrapperListener;
    private ConnectionMessageHandler connectionMessageHandler;
    private LobbyMessageHandler lobbyMessageHandler;
    private static final Logger LOGGER = LogManager.getLogger(ReceivedWrapperHandler.class);

    /**
     * Property that holds the least recently received chat message (wrapper).
     */
    private final ObjectProperty<ReceivedChatWrapper> receivedChat = new SimpleObjectProperty<>();

    /**
     * Returns the value of the receivedChat property
     *
     * @return the least recently received ReceivedChatWrapper
     */
    public ObjectProperty<ReceivedChatWrapper> receivedChatProperty() {
        return receivedChat;
    }

    /**
     * Property that holds the least recently received error message (wrapper).
     */
    private final ObjectProperty<ErrorWrapper> receivedError = new SimpleObjectProperty<>();

    /**
     * Returns the value of the receivedError property
     *
     * @return the least recently received ErrorWrapper
     */
    public ObjectProperty<ErrorWrapper> receivedErrorProperty() {
        return receivedError;
    }

    /**
     * Class that handles all incoming game related messages.
     */
    private GameMessageHandler gameMessageHandler;

    /**
     * Returns the GameMessageHandler class that handles all game related incoming messages.
     *
     * @return the GameMessageHandler instance.
     */
    public GameMessageHandler getGameMessageHandler() {
        return gameMessageHandler;
    }


    /**
     * Gets or generates a new singleton instance of ReceivedWrapperHandler
     *
     * @return Instance of ReceivedWrapperHandler
     */
    public static ReceivedWrapperHandler getInstance() {
        return singleton == null ? singleton = new ReceivedWrapperHandler() : singleton;
    }

    /**
     * Resets all singleton instances to initiate a restart.
     */
    public void resetInstance() {
        singleton = new ReceivedWrapperHandler();
    }

    /**
     * Creates the listener for incoming wrappers
     */
    public void connectToServer(Socket clientSocket) throws IOException {
        incomingWrapperListener = new WrapperListener(this);
        incomingWrapperListener.connect(clientSocket);

        connectionMessageHandler = new ConnectionMessageHandler();
        lobbyMessageHandler = new LobbyMessageHandler();
        gameMessageHandler = new GameMessageHandler();
    }

    /**
     * Checks the received wrapper type and forwards it to the intended handler class.
     *
     * @param receivedWrapper {@link AllWrapper} the outest wrapper containing message type and message body.
     * @throws IOException possible while unwrapping the wrapper
     */
    public void handleReceivedWrapper(AllWrapper receivedWrapper) throws IOException {
        if (receivedWrapper.getMessageType() != AllWrapper.MessageType.Alive) {
            LOGGER.trace(receivedWrapper.wrapInJson());
        }
        SuperWrapper json = receivedWrapper.getMessageBody();
        switch (receivedWrapper.getMessageType()) {
            // #2 Connection:
            case NotYourCards, RebootDirection -> {
            }
            case HelloClient -> connectionMessageHandler.handleHelloClient((HelloClientWrapper) json);
            case Alive -> connectionMessageHandler.handleAlive();
            case Welcome -> connectionMessageHandler.handleWelcome((WelcomeWrapper) json);
            // #3 Lobby:
            case PlayerAdded -> lobbyMessageHandler.handlePlayerAdded((PlayerAddedWrapper) json);
            case PlayerStatus -> lobbyMessageHandler.handlePlayerStatus((PlayerStatusWrapper) json);
            case SelectMap -> lobbyMessageHandler.handleSelectMap((SelectMapWrapper) json);
            case MapSelected -> lobbyMessageHandler.handleMapSelected((MapSelectedWrapper) json);
            case GameStarted -> lobbyMessageHandler.handleGameStarted((GameStartedWrapper) json);
            // #4 Chat:
            case ReceivedChat -> receivedChat.set((ReceivedChatWrapper) json);
            // #5 Special messages:
            case Error -> receivedError.set((ErrorWrapper) json);
            case ConnectionUpdate -> connectionMessageHandler.handleConnectionUpdate((ConnectionUpdateWrapper) json);
            // #6 Playing cards:
            case CardPlayed -> gameMessageHandler.handleCardPlayed((CardPlayedWrapper) json);
            // #7 Game cycle:
            case CurrentPlayer -> gameMessageHandler.handleCurrentPlayer((CurrentPlayerWrapper) json);
            case ActivePhase -> gameMessageHandler.handleActivePhase((ActivePhaseWrapper) json);
            // #7.1 Setup phase
            case StartingPointTaken -> gameMessageHandler.handleStartingPointTaken((StartingPointTakenWrapper) json);
            // #7.2 Upgrade phase
            case ExchangeShop -> gameMessageHandler.handleExchangeShop((ExchangeShopWrapper) json);
            case RefillShop -> gameMessageHandler.handleRefillShop((RefillShopWrapper) json);
            case UpgradeBought -> gameMessageHandler.handleUpgradeBought((UpgradeBoughtWrapper) json);
            // #7.3 Programming phase
            case YourCards -> gameMessageHandler.handleYourCards((YourCardsWrapper) json);
            case ShuffleCoding -> gameMessageHandler.handleShuffleCoding((ShuffleCodingWrapper) json);
            case CardSelected -> gameMessageHandler.handleCardSelected((CardSelectedWrapper) json);
            case SelectionFinished -> gameMessageHandler.handleSelectionFinished((SelectionFinishedWrapper) json);
            case TimerStarted -> gameMessageHandler.handleTimerStarted();
            case TimerEnded -> gameMessageHandler.handleTimerEnded();
            case CardsYouGotNow -> gameMessageHandler.handleCardsYouGotNow((CardsYouGotNowWrapper) json);
            // #7.4 Activation phase
            case CurrentCards -> gameMessageHandler.handleCurrentCards();
            case ReplaceCard -> gameMessageHandler.handleReplaceCard((ReplaceCardWrapper) json);
            // #8 Various Actions, Events and Effects:
            case Movement -> gameMessageHandler.handleMovement((MovementWrapper) json);
            case PlayerTurning -> gameMessageHandler.handlePlayerTurning((PlayerTurningWrapper) json);
            case DrawDamage -> gameMessageHandler.handleDrawDamage((DrawDamageWrapper) json);
            case PickDamage -> gameMessageHandler.handlePickDamage((PickDamageWrapper) json);
            case Animation -> gameMessageHandler.handleAnimation((AnimationWrapper) json);
            case Reboot -> gameMessageHandler.handleReboot((RebootWrapper) json);
            case Energy -> gameMessageHandler.handleEnergy((EnergyWrapper) json);
            case CheckpointReached -> gameMessageHandler.handleCheckpointReached((CheckpointReachedWrapper) json);
            case CheckpointMoved -> gameMessageHandler.handleCheckpointMoved((CheckpointMovedWrapper) json);
            case GameFinished -> gameMessageHandler.handleGameFinished((GameFinishedWrapper) json);
            case RegisterChosen -> gameMessageHandler.handleRegisterChosen((RegisterChosenWrapper) json);

            default -> throw new IllegalArgumentException("Unexpected value: " + receivedWrapper.getMessageType());
        }
    }

    /**
     * Close incoming wrapper listener
     */
    public void close() {
        if (incomingWrapperListener != null) incomingWrapperListener.close();
    }
}

