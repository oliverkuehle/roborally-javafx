package de.lmu.sep.sephphh.client.communication;


import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.model.GlobalOptions;
import de.lmu.sep.sephphh.client.model.Player;
import de.lmu.sep.sephphh.client.viewModel.mainStage.phone.history.HistoryEvent;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.communication.AnimationType;
import de.lmu.sep.sephphh.shared.communication.actions.*;
import de.lmu.sep.sephphh.shared.communication.gamecards.CardPlayedWrapper;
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

import java.util.List;

import static de.lmu.sep.sephphh.client.model.Database.GamePhase.*;

/**
 * Handles all game related wrapper types.
 *
 * @author Oliver Kühle, Katharina Urban, Tatevik Gevorgyan, Mario Sögtrop
 */
public class GameMessageHandler {

    private static final Logger LOGGER = LogManager.getLogger(GameMessageHandler.class);
    private final Database database = Database.getInstance();

    /**
     * Contains a History Event consisting out of a String, a player id and the time of occurrence.
     */
    private final ObjectProperty<HistoryEvent> historyEvent = new SimpleObjectProperty<>();

    public ObjectProperty<HistoryEvent> historyEventProperty() {
        return historyEvent;
    }

    /**
     * Contains the least recently reached checkpoint by any player.
     */
    private final ObjectProperty<CheckpointReachedWrapper> checkpointReachedWrapper = new SimpleObjectProperty<>();

    public ObjectProperty<CheckpointReachedWrapper> checkpointReachedWrapperProperty() {
        return checkpointReachedWrapper;
    }

    /**
     * Contains the current Timer state.
     */
    private final ObjectProperty<TimerState> timerState = new SimpleObjectProperty<>(TimerState.NONE);

    public ObjectProperty<TimerState> timerStateProperty() {
        return timerState;
    }

    public enum TimerState{
        STARTED,
        ENDED,
        NONE
    }


    private boolean isUpgradeCard(Card card) {
        return card.equals(Card.MemorySwap) || card.equals(Card.SpamBlocker) || card.equals(Card.AdminPrivilege) || card.equals(Card.RearLaser);
    }

    private boolean isTemporaryUpgradeCard(Card card) {
        return card.equals(Card.MemorySwap) || card.equals(Card.SpamBlocker);
    }

    /**
     * Adds the played card to the phone's history.
     * If the card is a programming card, it will be added to the players card of this round, so that it can be displayed.
     * If it is an upgrade card, it will be removed from the players upgrade cards, because it has been played.
     *
     * @param wrapper {@link CardPlayedWrapper}
     */
    public void handleCardPlayed(CardPlayedWrapper wrapper) {
        Card playedCard = wrapper.getCard();
        Player cardsPlayer = database.getPlayerById(wrapper.getClientID());

        HistoryEvent event = new HistoryEvent(wrapper.getClientID(), "");
        event.move = switch (playedCard) {
            case MemorySwap -> "Played MemorySwap Card.";
            case SpamBlocker -> "Played SpamBlocker Card.";
            case AdminPrivilege -> "Played AdminPrivilege Card.";
            case RearLaser -> "Played RearLaser Card.";
            case MoveI -> "Robot moved one step forward.";
            case MoveII -> "Robot moved two steps forward.";
            case MoveIII -> "Robot moved three steps forward.";
            case TurnLeft -> "Robot turned left.";
            case TurnRight -> "Robot turned right.";
            case UTurn -> "Robot made an U-Turn.";
            case Again -> "Robot repeated last move.";
            case BackUp -> "Robot moved one step backwards.";
            case PowerUp -> "Robot used a PowerUp-Card and got an energy cube.";
            default -> null;
        };
        if (event.move != null) historyEvent.set(event);


        if (isUpgradeCard(playedCard)) {
            if (isTemporaryUpgradeCard(playedCard)) cardsPlayer.getUpgradeSticks().remove(playedCard);
        } else {
            cardsPlayer.getInsertedProgrammingSticks().add(playedCard);
        }
    }

    /**
     * Sets multiple properties, that indicate who has to perform an action, depending on whose turn it is.
     *
     * @param wrapper {@link CurrentPlayerWrapper}
     */
    public void handleCurrentPlayer(CurrentPlayerWrapper wrapper) {
        database.getPlayerList().forEach(player -> player.setIsMyTurn(false)); // otherwise action listeners might not trigger (e.g. when a player reboots)
        database.getPlayerById(wrapper.getClientID()).setIsMyTurn(true);
        database.setPlayerWhoseTurnItIs(database.getPlayerById(wrapper.getClientID()));
        if (database.getMyId() == wrapper.getClientID() && database.getGamePhase() != ProgrammingPhase) {
            LOGGER.debug("Setting TurnActive to true...");
            database.setTurnActive(true);
        }
    }

    /**
     * Sets the gamePhase property to the according integer.
     * If it is the activation phase, the current register counters will be reset.
     * If it is the upgrade phase all players registers will be emptied to remove residue (and set isRebooting to false).
     *
     * @param wrapper {@link ActivePhaseWrapper}
     */
    public void handleActivePhase(ActivePhaseWrapper wrapper) {
        database.setGamePhase(
                switch (wrapper.getPhase()) {
                    case 0 -> SetupPhase;
                    case 1 -> UpgradePhase;
                    case 2 -> ProgrammingPhase;
                    case 3 -> ActivationPhase;
                    default -> throw new IllegalArgumentException("Unexpected value: " + wrapper.getPhase());
                });

        if (wrapper.getPhase() == 3) {
            database.getPlayerList().forEach(player -> player.getFilledRegisterNumbers().addAll(List.of(1, 2, 3, 4, 5))); // ensures that the players overview will be filled with 5 usb stick placeholders
            database.setCurrentTurn(0);
            database.setCurrentRegister(0);
        } else if (wrapper.getPhase() == 1) {
            database.getPlayerList().forEach(player -> {
                player.getInsertedProgrammingSticks().clear();
                player.getFilledRegisterNumbers().clear();
                player.setIsRebooting(false);
            });
        }
    }

    /**
     * Confirms the players starting point selection by setting the received coordinates as the robot's position.
     *
     * @param wrapper {@link StartingPointTakenWrapper}
     */
    public void handleStartingPointTaken(StartingPointTakenWrapper wrapper) {
        database.getPlayerById(wrapper.getClientID()).setRobotCoordinates(new Coordinates(wrapper.getX(), wrapper.getY()));
    }

    /**
     * Adds the received hand cards to the property holding them.
     * Notice: This method does add the cards and does not set them. Important for it the deck must be shuffled while dealing.
     *
     * @param wrapper {@link YourCardsWrapper}
     */
    public void handleYourCards(YourCardsWrapper wrapper) {
        database.getProgrammingCardsInHand().addAll(wrapper.getCardsInHand());
    }

    public void handleCardSelected(CardSelectedWrapper wrapper) {
        if (wrapper.isFilled())
            database.getPlayerById(wrapper.getClientID()).getFilledRegisterNumbers().add(wrapper.getRegister());
        else database.getPlayerById(wrapper.getClientID()).getFilledRegisterNumbers().remove(wrapper.getRegister());
    }

    /**
     * Clears the client's hand cards.
     * Ensures that the players overview will be filled with 5 usb stick placeholders.
     *
     * @param wrapper {@link SelectionFinishedWrapper}
     */
    public void handleSelectionFinished(SelectionFinishedWrapper wrapper) {
        timerState.set(TimerState.NONE);
        if (wrapper.getClientID() == database.getMyId()) database.getProgrammingCardsInHand().clear();
        database.getPlayerById(wrapper.getClientID()).getFilledRegisterNumbers().addAll(List.of(1, 2, 3, 4, 5));
    }

    /**
     * Sets the TimerState Property to STARTED.
     *
     */
    public void handleTimerStarted() {
        timerState.set(TimerState.STARTED);
    }

    /**
     * Clears the client's hand cards.
     * Sets the TimerState Property to ENDED.
     *
     */
    public void handleTimerEnded() {
        timerState.set(TimerState.ENDED);
        database.getProgrammingCardsInHand().clear();
    }

    /**
     * Traverses the registers and fills the registers, that are null/empty, with the received cards.
     *
     * @param wrapper {@link CardsYouGotNowWrapper}
     */
    public void handleCardsYouGotNow(CardsYouGotNowWrapper wrapper) {
        Card[] registerCards = database.getSelectedCards();

        for (int i = 0; i < wrapper.getCards().size(); i++) {
            for (int j = 0; j < 5; j++) {
                if (registerCards[j] == null) {
                    registerCards[j] = wrapper.getCards().get(i);
                    break;
                }
            }
        }
    }

    /**
     * Increases the current register/turn counter by 1.
     *
     */
    public void handleCurrentCards() {
        database.setCurrentTurn(database.getCurrentTurn() + 1);
        database.setCurrentRegister(database.getCurrentRegister() + 1);
    }

    /**
     * Sets the player's robot coordinates.
     *
     * @param wrapper {@link MovementWrapper}
     */
    public void handleMovement(MovementWrapper wrapper) {
        LOGGER.debug("Moving robot " + wrapper.getClientID() + " to coordinates (" + wrapper.getX() + ", " + wrapper.getY() + ").");
        Player playerToBeMoved = database.getPlayerById(wrapper.getClientID());
        playerToBeMoved.setRobotCoordinates(new Coordinates(wrapper.getX(), wrapper.getY()));
    }

    /**
     * Sets the player's robot Orientation.
     *
     * @param wrapper {@link PlayerTurningWrapper}
     */
    public void handlePlayerTurning(PlayerTurningWrapper wrapper) {
        Player playerToBeTurned = database.getPlayerById(wrapper.getClientID());
        playerToBeTurned.rotate(wrapper.getRotation());
    }

    /**
     * Updates the player's energy amount to the new value.
     *
     * @param wrapper {@link EnergyWrapper}
     */
    public void handleEnergy(EnergyWrapper wrapper) {
        historyEvent.set( new HistoryEvent(wrapper.getClientID(), String.format("Energy level changed to: %d", wrapper.getCount()).concat(" (" + wrapper.getSource() + ")")));
        database.getPlayerById(wrapper.getClientID()).setEnergyAmount(wrapper.getCount());
        if (wrapper.getClientID() == database.getMyId()) database.setMyEnergy(wrapper.getCount());
    }

    /**
     * Sets the player's counter of currently already reached checkpoints to the new value.
     * Also sets the checkpointReachedWrapper property, in order to display phone notification.
     *
     * @param wrapper {@link CheckpointReachedWrapper}
     */
    public void handleCheckpointReached(CheckpointReachedWrapper wrapper) {
        historyEvent.set(new HistoryEvent(wrapper.getClientID(), "Robot reached Checkpoint."));
        database.getPlayerById(wrapper.getClientID()).setReachedCheckpoints(wrapper.getNumber());
        if (wrapper.getClientID() == database.getMyId()) database.setCurrentCheckpoint(wrapper.getNumber() + 1);
        checkpointReachedWrapper.set(wrapper);
    }

    /**
     * Sets the historyEvent property, in order to display the drawn damage in the phone's history.
     *
     * @param wrapper {@link DrawDamageWrapper}
     */
    public void handleDrawDamage(DrawDamageWrapper wrapper) {
        historyEvent.set(new HistoryEvent(wrapper.getClientID(), "Robot drew Damage."));
    }

    /**
     * Sets the property containing the available damage cards.
     * Sets the integer containing the amount of damage cards to be selected.
     *
     * @param wrapper {@link PickDamageWrapper}
     */
    public void handlePickDamage(PickDamageWrapper wrapper) {
        LOGGER.info("Turn " + database.getCurrentTurn() + ", SPAM Cards empty. Player " + database.getMyPlayer().getId() + " is choosing " + wrapper.getCount() + " damage card(s).");
        database.setDamageCardAmountToChoose(wrapper.getCount());
        database.getAvailableDamageCards().clear();
        database.getAvailableDamageCards().addAll(wrapper.getAvailablePiles());
    }

    /**
     * Sets the historyEvent property, in order to display that the player's deck has been shuffled.
     *
     * @param wrapper {@link ShuffleCodingWrapper}
     */
    public void handleShuffleCoding(ShuffleCodingWrapper wrapper) {
        historyEvent.set(new HistoryEvent(wrapper.getClientID(), "Player's deck has been shuffled."));
    }

    /**
     * Replaces a player's inserted (spam) card, at the received index, with the new received card.
     *
     * @param wrapper {@link ReplaceCardWrapper}
     */
    public void handleReplaceCard(ReplaceCardWrapper wrapper) {
        LOGGER.info("Client " + wrapper.getClientID() + ": Replacing damage card with " + wrapper.getNewCard() + " on register " + wrapper.getRegister());
        try { database.getPlayerById(wrapper.getClientID()).getInsertedProgrammingSticks().set(wrapper.getRegister() - 1, wrapper.getNewCard()); }
        catch (IndexOutOfBoundsException e) {}
    }

    /**
     * Sets the currentAnimation property, allowing the board tiles to play their animation.
     *
     * @param wrapper {@link AnimationWrapper}
     */
    public void handleAnimation(AnimationWrapper wrapper) {
        AnimationType type = wrapper.getType();
        database.setCurrentAnimation(null);
        database.setCurrentAnimation(type);
    }

    /**
     * Removes all the remaining inserted register cards and sets the isRebooting property to true.
     *
     * @param wrapper {@link RebootWrapper}
     */
    public void handleReboot(RebootWrapper wrapper) {
        historyEvent.set(new HistoryEvent(wrapper.getClientID(), "Robot reboot."));
        Player rebootingPlayer = database.getPlayerById(wrapper.getClientID());
        rebootingPlayer.setIsRebooting(true);
        rebootingPlayer.filledRegisterNumbersProperty().removeIf(value -> value > rebootingPlayer.insertedProgrammingSticksProperty().size());
    }

    /**
     * Sets the playerWhoWon property, to trigger the game finished events.
     * Sets the historyEvent property.
     *
     * @param wrapper {@link GameFinishedWrapper}
     */
    public void handleGameFinished(GameFinishedWrapper wrapper) {
        historyEvent.set(new HistoryEvent(wrapper.getClientID(), "Winner!"));
        database.setPlayerWhoWon(wrapper.getClientID());
    }

    /**
     * Clears the upgradeShopContent property and sets it with the newly received stock.
     *
     * @param wrapper {@link ExchangeShopWrapper}
     */
    public void handleExchangeShop(ExchangeShopWrapper wrapper) {
        database.getUpgradeShopContent().clear();
        database.getUpgradeShopContent().addAll(wrapper.getCards());
    }

    /**
     * Removes the received card from the upgradeShops content and add it to the buyer's owned upgrade sticks.
     * Sets the historyEvent property.
     *
     * @param wrapper {@link UpgradeBoughtWrapper}
     */
    public void handleUpgradeBought(UpgradeBoughtWrapper wrapper) {
        historyEvent.set(new HistoryEvent(wrapper.getClientID(), "Robot bought Upgrade-Card."));
        database.getUpgradeShopContent().remove(wrapper.getCard());
        database.getPlayerById(wrapper.getClientID()).ownedUpgradeSticksProperty().add(wrapper.getCard());
    }

    /**
     * Adds all received cards to the upgrade shop's content (property).
     *
     * @param wrapper {@link RefillShopWrapper}
     */
    public void handleRefillShop(RefillShopWrapper wrapper) {
        database.getUpgradeShopContent().addAll(wrapper.getCards());
    }

    /**
     * Sets the historyEvent property, in order to display which register was selected by the AdminPrivilege upgrade.
     *
     * @param wrapper {@link RegisterChosenWrapper}
     */
    public void handleRegisterChosen(RegisterChosenWrapper wrapper) {
        historyEvent.set(new HistoryEvent(wrapper.getClientID(), "AdminPrivilege was used for register: " + wrapper.getRegister()));
    }

    /**
     * Sets the checkpoint's new coordinates.
     *
     * @param wrapper {@link CheckpointMovedWrapper}
     */
    public void handleCheckpointMoved(CheckpointMovedWrapper wrapper) {
        if (GlobalOptions.getInstance().isAi())
            database.getCheckpointsAI().stream().filter(checkpoint -> checkpoint.getCount() == wrapper.getCheckpointID()).findFirst().ifPresent(checkpoint -> checkpoint.setCoordinates(new Coordinates(wrapper.getX(), wrapper.getY())));
        else
            database.getCheckpoints().stream().filter(checkpoint -> checkpoint.getCount() == wrapper.getCheckpointID()).findFirst().ifPresent(checkpoint -> checkpoint.setCoordinates(new Coordinates(wrapper.getX(), wrapper.getY())));
    }
}
