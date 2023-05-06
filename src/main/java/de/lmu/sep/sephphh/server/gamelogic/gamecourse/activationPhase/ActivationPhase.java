package de.lmu.sep.sephphh.server.gamelogic.gamecourse.activationPhase;

import de.lmu.sep.sephphh.server.gamelogic.board.Board;
import de.lmu.sep.sephphh.server.gamelogic.gamecourse.upgradeCards.HandleAdminPrivilege;
import de.lmu.sep.sephphh.server.gamelogic.player.Player;
import de.lmu.sep.sephphh.server.gamelogic.player.PlayerManager;
import de.lmu.sep.sephphh.server.gamelogic.player.Register;
import de.lmu.sep.sephphh.server.gamelogic.player.Robot;
import de.lmu.sep.sephphh.server.handlers.GameMessageHandler;
import de.lmu.sep.sephphh.server.serverLogic.Constants;
import de.lmu.sep.sephphh.server.socket.Sender;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.Orientation;
import de.lmu.sep.sephphh.shared.communication.AllWrapper;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import static java.lang.Thread.sleep;

/**
 * plays the activation phase oh the game
 *
 * @author Tobias
 */
public class ActivationPhase {

    private final PlayerManager playerManager;

    private final Board board;
    private final ActivateCard activateCard;
    private final ActivateBoardElements activateBoardElements;
    private final Priority priority;
    private final GameMessageHandler gameMessageHandler;


    public ActivationPhase(PlayerManager playerManager, Board board, GameMessageHandler gameMessageHandler, Priority priority) {
        this.playerManager = playerManager;
        this.board = board;
        this.gameMessageHandler = gameMessageHandler;
        this.priority = priority;
        activateCard = new ActivateCard(playerManager, board);
        activateBoardElements = new ActivateBoardElements(playerManager, board);
        activateCard.setActivateBoardElements(activateBoardElements);
        activateBoardElements.setActivateCard(activateCard);
    }

    /**
     * plays the activation phase and sends winning messages in case the game ended
     * @return if the game is over
     */
    public boolean playActivationPhase() {
        // first card of one register is played
        for (int i = 0; i < 5; i++) {
            playAllRegister(i);
            try {
                sleep(Constants.TIME_BETWEEN_Action);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            activateBoardElements.activateBoardElements(i);
            if (isGameOver()) {
                return false;
            }
        }
        HandleAdminPrivilege.getInstance().resetForNewRound();

        emptyRegister();
        return true;
    }

    private void emptyRegister() {
        for (Player player : playerManager.getPlayer()) {
            for (int i = 0; i < 5; i++) {
                Register register = player.getRegister(i);
                if (!register.isEmpty()) {
                    Card card = register.getCard();
                    register.setCard(null);
                    player.getDeck().discardCard(card);
                }
            }
        }
    }

    private synchronized void playAllRegister(int register) {
        //send CurrentCardsWrapper
        Map<Integer, Card> currentCardsMap = new HashMap<>();
        for (Player player : playerManager.getPlayer()) {
            int clientID = player.getClientHandler().getInfo().getPlayerID();
            Card card = player.getRegister(register).getCard();
            currentCardsMap.put(clientID, card);
        }
        Sender.send(AllWrapperCreator.createCurrentCards(currentCardsMap), playerManager.getClientHandler());

        //determine Priority and play RegisterCards in Order
        List<Player> currentPlayers = new LinkedList<>(playerManager.getPlayer());
        while (!currentPlayers.isEmpty()) {
            Player player = getFirst(currentPlayers, register);
            //check if Player is Rebooting
            if (!player.getRobot().isRebooting()) {
                AllWrapper message = AllWrapperCreator.createCurrentPlayer(player.getID());
                Sender.send(message);
                //getCard
                if (player.isAi()) {
                    activateCard.playRegister(player, register);
                    Sender.send(AllWrapperCreator.createCardPlayed(player.getID(), player.getRegister(register).getCard()));
                } else {
                    Card cardPlayed = gameMessageHandler.getActivationPhaseMessageHandler().getPlayCard(player.getClientHandler());
                    if (player.isAi()) {
                        activateCard.playRegister(player, register);
                        Sender.send(AllWrapperCreator.createCardPlayed(player.getID(), player.getRegister(register).getCard()));
                    } else {
                        if (cardPlayed.equals(player.getRegister(register).getCard())) {
                            Sender.send(AllWrapperCreator.createCardPlayed(player.getID(), cardPlayed));
                            activateCard.playRegister(player, register);
                        } else {
                            Sender.send(AllWrapperCreator.createError("not the card in Register"));
                        }
                    }
                }
            }
            currentPlayers.remove(player);
            //wait
            try {
                wait(Constants.TIME_BETWEEN_Action);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private Player getFirst(List<Player> currentPlayers, int register) {
        //checkAdminPrivilege
        List<Player> priorityList = HandleAdminPrivilege.getInstance().getPriorityList(register + 1);
        for (Player player : priorityList) {
            if (currentPlayers.contains(player)) {
                return player;
            }
        }
        // Get Coordinates of all waiting Players
        List<Coordinates> checkFor = new LinkedList<>();
        for (Player player : currentPlayers) {
            checkFor.add(player.getRobot().getPosition());
        }

        Coordinates nextPlayer = priority.getFirst(checkFor);

        return playerManager.getPlayer(nextPlayer);
    }

    /**
     * also sends Winning message
     */
    private boolean isGameOver() {
        int finalCheckpoint = board.getListCheckPoints().size();
        for (Player player : playerManager.getPlayer()) {
            if (player.getCheckpoint().getCheckpointReached() == finalCheckpoint) {
                //Sends win message
                Sender.send(AllWrapperCreator.createGameFinished(player.getClientHandler().getInfo().getPlayerID()));
                return true;
            }
        }
        return false;
    }

    /**
     * handle reboot direction messages of players after rebooting
     */
    public void handleRebootDirection(Player player, Orientation direction) {
        Robot robot = player.getRobot();
        if (robot.isRebooting()) {
            robot.setDirectionFacing(direction);
        }
    }
}
