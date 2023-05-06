package de.lmu.sep.sephphh.server.handlers;

import de.lmu.sep.sephphh.server.gamelogic.gamecourse.upgradeCards.HandleAdminPrivilege;
import de.lmu.sep.sephphh.server.gamelogic.gamecourse.upgradeCards.HandleTemporaryCards;
import de.lmu.sep.sephphh.server.gamelogic.player.Player;
import de.lmu.sep.sephphh.server.socket.ClientHandler;
import de.lmu.sep.sephphh.shared.Utility;
import de.lmu.sep.sephphh.shared.communication.AllWrapper;
import de.lmu.sep.sephphh.shared.communication.SuperWrapper;
import de.lmu.sep.sephphh.shared.communication.actions.*;
import de.lmu.sep.sephphh.shared.communication.chatmessages.SendChatWrapper;
import de.lmu.sep.sephphh.shared.communication.connection.HelloServerWrapper;
import de.lmu.sep.sephphh.shared.communication.gamecards.PlayCardWrapper;
import de.lmu.sep.sephphh.shared.communication.lobby.MapSelectedWrapper;
import de.lmu.sep.sephphh.shared.communication.lobby.PlayerValuesWrapper;
import de.lmu.sep.sephphh.shared.communication.lobby.SetStatusWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.programmingphase.SelectedCardWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.setupphase.SetStartingPointWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.upgradephase.BuyUpgradeWrapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

/**
 * handle all incoming messages, unwrap them and redirect them to the appropriate handler
 *
 * @author Tobias
 */
public class MessageHandler {

    private final ServerMessageHandler serverMessageHandler;
    private final ChatMessageHandler chatMessageHandler;
    private final GameMessageHandler gameMessageHandler;
    private static final Logger LOGGER = LogManager.getLogger(MessageHandler.class);

    public MessageHandler(ServerMessageHandler serverMessageHandler, ChatMessageHandler chatMessageHandler, GameMessageHandler gameMessageHandler) {
        this.serverMessageHandler = serverMessageHandler;
        this.chatMessageHandler = chatMessageHandler;
        this.gameMessageHandler = gameMessageHandler;
    }

    /**
     * handles incoming Messages form the ClientHandler
     *
     * @param message a json String
     */
    public void handleMessage(String message, ClientHandler client) {
        try {
            //Get AllWrapper  Objekt
            AllWrapper incomingAllWrapper = AllWrapper.unwrapFromJson(message);
            if (incomingAllWrapper.getMessageType() != AllWrapper.MessageType.Alive) {
                LOGGER.trace(client.getInfo().getUserName() + ": " +message);
            }
            SuperWrapper json = incomingAllWrapper.getMessageBody();

            //Get the Flag
            switch (incomingAllWrapper.getMessageType()) {
                //Alive
                case Alive -> serverMessageHandler.handleAlive(client);
                //Connection
                case HelloServer -> serverMessageHandler.handleHelloServer((HelloServerWrapper) json, client);
                case PlayerValues -> serverMessageHandler.handlePlayerValues((PlayerValuesWrapper) json, client);
                //Lobby
                case SetStatus -> serverMessageHandler.handleSetStatus((SetStatusWrapper) json, client);
                case MapSelected -> serverMessageHandler.handleMapSelected((MapSelectedWrapper) json, client);
                //Chat
                case SendChat -> chatMessageHandler.handleSendChat((SendChatWrapper) json, client);
                //Game
                case SetStartingPoint -> gameMessageHandler.getSetupPhaseMessageHandler().handleSetStartingPoint((SetStartingPointWrapper) json, client);
                case SelectedCard -> gameMessageHandler.getProgrammingPhaseMessageHandler().handleSelectedCard((SelectedCardWrapper) json, client);
                case RebootDirection -> gameMessageHandler.handleRebootDirection((RebootDirectionWrapper) json, client);
                case SelectedDamage -> gameMessageHandler.getActivationPhaseMessageHandler().handleSelectedDamage((SelectedDamageWrapper) json, client);

                //PlayCard
                case PlayCard -> {
                    PlayCardWrapper wrapper = (PlayCardWrapper) json;
                    if(Utility.isTemporaryUpgrade(wrapper.getCard())){
                        HandleTemporaryCards.getInstance().handlePlayCard(wrapper, client);
                    } else {
                        gameMessageHandler.getActivationPhaseMessageHandler().handlePlayCard(wrapper, client);
                    }
                }

                //UpgradePhase
                case BuyUpgrade -> gameMessageHandler.getUpgradePhaseMessageHandler().handeUpgradeBought((BuyUpgradeWrapper) json, client);

                //UpgradeCards
                case ChooseRegister -> {
                    ChooseRegisterWrapper wrapper = (ChooseRegisterWrapper) json;
                    HandleAdminPrivilege.getInstance().chooseRegister(client.getPlayer(), wrapper.getRegister());
                }
                case ReturnCards -> HandleTemporaryCards.getInstance().handleReturnCards((ReturnCardsWrapper) json, client);
                case DiscardSome -> {
                    DiscardSomeWrapper wrapper = (DiscardSomeWrapper) json;
                    HandleTemporaryCards.getInstance().handleReturnCards(new ReturnCardsWrapper(wrapper.getCards()),client);
                }

                default -> throw new IllegalStateException("Unexpected value: " + incomingAllWrapper.getMessageType());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
