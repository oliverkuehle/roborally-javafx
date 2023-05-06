package de.lmu.sep.sephphh.server.gamelogic.gamecourse.programmingPhase;

import de.lmu.sep.sephphh.server.AI;
import de.lmu.sep.sephphh.server.gamelogic.gamecourse.upgradeCards.HandleTemporaryCards;
import de.lmu.sep.sephphh.server.gamelogic.player.Player;
import de.lmu.sep.sephphh.server.gamelogic.player.PlayerManager;
import de.lmu.sep.sephphh.server.gamelogic.player.Register;
import de.lmu.sep.sephphh.server.handlers.GameMessageHandler;
import de.lmu.sep.sephphh.server.serverGUI.DataModel;
import de.lmu.sep.sephphh.server.serverLogic.Constants;
import de.lmu.sep.sephphh.server.socket.Sender;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import static de.lmu.sep.sephphh.server.handlers.ProgrammingPhaseMessageHandler.CardPlayed;

/**
 * Players draw 9 Cards and can choose five to place in their Register and when he finished with his five Registers he cant change it anymore and a Timer starts for all
 *
 * @author Tobias
 */
public class ProgrammingPhase {
    private final PlayerManager playerManager;
    private final GameMessageHandler gameMessageHandler;
    private boolean timerFinished;
    private final Map<Player, HandCards> handCardsMap;
    private boolean isProgrammingPhaseActive;

    public ProgrammingPhase(PlayerManager playerManager, GameMessageHandler gameMessageHandler) {
        this.playerManager = playerManager;
        this.gameMessageHandler = gameMessageHandler;

        //initialize  handCardsMap
        handCardsMap = new HashMap<>();
        for (Player player : playerManager.getPlayer()) {
            handCardsMap.put(player, new HandCards(player));
        }

        HandleTemporaryCards.getInstance().setHandCardsMap(handCardsMap);
        DataModel.getInstance().setHandCardsMap(handCardsMap);

        gameMessageHandler.getProgrammingPhaseMessageHandler().setProgrammingPhase(this);
    }

    /**
     * plays the programming phase
     */
    public void playProgrammingPhase() {
        isProgrammingPhaseActive = true;
        //Let all Players draw 9 Cards
        for (HandCards handCards : handCardsMap.values()) {
            handCards.drawCards();
        }

        programRegister();

        isProgrammingPhaseActive = false;
        //discard all remaining Cards
        for (HandCards handCards : handCardsMap.values()) {
            handCards.clearHandCards();
        }
    }

    private void programRegister() {
        timerFinished = false;
        Timer timer = new Timer();
        gameMessageHandler.getProgrammingPhaseMessageHandler().resetTimer();
        //let  AI  pick cards
        for (Player player : playerManager.getPlayer()) {
            if (player.isAi()) {
                List<Card> cardList = AI.chooseRegisters(handCardsMap.get(player));
                handCardsMap.get(player).removeAll(cardList);
                for (int i = 0; i < 5; i++) {
                    player.getRegister(i).setCard(cardList.get(i));
                    Sender.send(AllWrapperCreator.createCardSelected(player.getID(), i + 1, true));
                }
                Sender.send(AllWrapperCreator.createSelectionFinished(player.getID()));
            }
        }

        while (true) {
            //gets Played Card
            CardPlayed cardPlayed = gameMessageHandler.getProgrammingPhaseMessageHandler().getSelectedCard();

            //Checks if Timer is finished
            if (timerFinished) {
                handleTimerFinished();
                break;
            }

            //Check if move is legal
            if (!isAllowed(cardPlayed)) {
                continue;
            }

            Player player = cardPlayed.client().getPlayer();
            HandCards handCards = handCardsMap.get(player);
            Register register = player.getRegister(cardPlayed.register() - 1);

            //register
            Card cardInRegister = register.getCard();
            register.setCard(cardPlayed.card());

            //hand cards
            handCards.remove(cardPlayed.card());
            if (cardInRegister != null) {
                handCards.add(cardInRegister);
            }

            Sender.send(AllWrapperCreator.createCardSelected(player.getID(), cardPlayed.register(), cardPlayed.card() != null));

            //If a Player finished his selection
            if (handCards.isFinished()) {
                Sender.send(AllWrapperCreator.createSelectionFinished(player.getID()));
                //if all Players are finished
                if (hasEveryoneFinished()) {
                    if (!timer.getState().equals(Thread.State.NEW)) {
                        timer.interrupt();
                    }
                    break;
                }
                //starts Timer
                if (timer.getState().equals(Thread.State.NEW) && !player.getClientHandler().getInfo().isAI()) {
                    timer.start();
                    Sender.send(AllWrapperCreator.createTimerStarted());
                }
            }
        }
    }

    private boolean isAllowed(CardPlayed cardPlayed) {
        //Check if register is correct
        if (cardPlayed.register() > 5 || 1 > cardPlayed.register()) {
            Sender.sendToOne(AllWrapperCreator.createError("Register must be between 1 - 5"), cardPlayed.client());
            return false;
        }
        //Checks if the player already has programmed 5 Cards and can't change it anymore
        Player player = cardPlayed.client().getPlayer();
        HandCards handCards = handCardsMap.get(player);
        if (handCards.isFinished()) {
            Sender.sendToOne(AllWrapperCreator.createError("You already finished programming your Register"), cardPlayed.client());
            return false;
        }
        //check again card in first register
        if (cardPlayed.register() == 1 && cardPlayed.card() == Card.Again) {
            Sender.sendToOne(AllWrapperCreator.createError("You can't play again in first Register"), cardPlayed.client());
            return false;
        }
        //check  if player has card in hand
        if (cardPlayed.card() != null && !handCards.contains(cardPlayed.card())) {
            //doesn't have Card in Hand
            Sender.sendToOne(AllWrapperCreator.createError("Doesn't have Card in Hand"), cardPlayed.client());
            return false;
        }
        return true;
    }

    private void handleTimerFinished() {
        List<Integer> clientIDListOfUnfinishedPlayers = new LinkedList<>();
        for (Player player : playerManager.getPlayer()) {
            if (!handCardsMap.get(player).isFinished()) {
                clientIDListOfUnfinishedPlayers.add(player.getID());
            }
        }
        Sender.send(AllWrapperCreator.createTimerEnded(clientIDListOfUnfinishedPlayers));
        fillUpRegisters();
    }

    private boolean hasEveryoneFinished() {
        for (HandCards handCards : handCardsMap.values()) {
            if (!handCards.isFinished()) {
                return false;
            }
        }
        return true;
    }

    private void fillUpRegisters() {
        for (Player player : playerManager.getPlayer()) {
            List<Card> cardGotten = new LinkedList<>();
            for (int i = 0; i < 5; i++) {
                Register register = player.getRegister(i);
                if (register.isEmpty()) {
                    Card drawnCard = player.getDeck().drawCard(player.getID());
                    register.setCard(drawnCard);
                    cardGotten.add(drawnCard);
                }
            }
            if (!cardGotten.isEmpty()) {
                Sender.sendToOne(AllWrapperCreator.createCardsYouGotNow(cardGotten), player.getClientHandler());
            }
        }
    }

    /**
     * updates a Player has left and if necessary fills his remaining registers
     */
    public void updatePlayerLeft(Player player) {
        HandCards handCards = handCardsMap.get(player);
        if (isProgrammingPhaseActive && !handCards.isFinished()) {
            //fill register
            List<Card> cardList = handCards.getHandCards();
            for (int i = 0; i < 5; i++) {
                Register register = player.getRegister(i);
                if (register.isEmpty()) {
                    Card cardDrawn = cardList.get(0);
                    register.setCard(cardDrawn);
                    handCards.remove(cardDrawn);
                    Sender.send(AllWrapperCreator.createCardSelected(player.getID(), i + 1, true));
                }
            }
            Sender.send(AllWrapperCreator.createSelectionFinished(player.getID()));
        }
    }


    private class Timer extends Thread {
        @Override
        public void run() {
            time();
        }

        /**
         * wait 30 seconds for timer
         */
        public synchronized void time() {
            try {
                wait(Constants.TIMER_IN_MILLISECONDS);
            } catch (InterruptedException e) {
                return;
            }
            timerFinished = true;
            gameMessageHandler.getProgrammingPhaseMessageHandler().finishTimer();
        }
    }
}
