package de.lmu.sep.sephphh.server.gamelogic.gamecourse.activationPhase;

import de.lmu.sep.sephphh.server.gamelogic.board.Board;
import de.lmu.sep.sephphh.server.gamelogic.player.Deck;
import de.lmu.sep.sephphh.server.gamelogic.player.Player;
import de.lmu.sep.sephphh.server.gamelogic.player.PlayerManager;
import de.lmu.sep.sephphh.server.gamelogic.player.Register;
import de.lmu.sep.sephphh.server.serverLogic.Constants;
import de.lmu.sep.sephphh.server.socket.Sender;
import de.lmu.sep.sephphh.shared.*;
import de.lmu.sep.sephphh.shared.communication.AllWrapper;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Class used to play a Card in a Register during activation phase
 *
 * @author Tobias Stoeckel, Katharina Urban
 */
public class ActivateCard {
    private ActivateBoardElements activateBoardElements;
    private final PlayerManager playerManager;
    private final Board board;
    private final DamageCardLogic damageCardLogic;
    //save in which Register damage Cards are
    private final Map<Player, boolean[]> damageRegister;


    public ActivateCard(PlayerManager playerManager, Board board) {
        this.playerManager = playerManager;
        this.board = board;
        this.damageCardLogic = DamageCardLogic.getInstance();

        damageRegister = new HashMap<>();
        for (Player player : playerManager.getPlayer()) {
            boolean[] booleans = new boolean[5];
            Arrays.fill(booleans, false);
            damageRegister.put(player, booleans);
        }
    }

    /**
     * setter
     */
    public void setActivateBoardElements(ActivateBoardElements activateBoardElements) {
        this.activateBoardElements = activateBoardElements;
    }

    /**
     * plays the card in the specified register of the specified player
     */
    public void playRegister(Player player, int register) {
        Card card = player.getRegister(register).getCard();

        if (Utility.isDamageCard(card)) {
            damageRegister.get(player)[register] = true;
        }

        switch (card) {
            case MoveI -> move(1, player);
            case MoveII -> move(2, player);
            case MoveIII -> move(3, player);
            case TurnLeft -> turnLeft(player);
            case TurnRight -> turnRight(player);
            case UTurn -> player.getRobot().turnAround();

            case BackUp -> move(-1, player);
            case PowerUp -> powerUp(player);
            case Again -> {
                if (register != 0) {
                    if (damageRegister.get(player)[register - 1]) {
                        player.getDeck().discardCard(card);
                        playTopCard(player, register);
                    }
                    playRegister(player, register - 1);
                }
            }
            case Spam -> playSpam(player, register);
            case Worm -> playWorm(player, register);
            case Virus -> playVirus(player, register);
            case Trojan -> playTrojanHorse(player, register);
        }
        if (register == 4) {
            Arrays.fill(damageRegister.get(player), false);
        }
    }

    private void powerUp(Player player) {
        player.getEnergy().addEnergy();
        int energyCount = player.getEnergy().getEnergyLevel();
        int playerID = player.getClientHandler().getInfo().getPlayerID();
        AllWrapper message = AllWrapperCreator.createEnergy(
                playerID,
                energyCount,
                EnergySource.PowerUpCard
        );
        Sender.send(message, playerManager.getClientHandler());
    }

    private synchronized void move(int number, Player player) {
        Orientation playerDirection = player.getRobot().getDirectionFacing();
        if (number == -1) {
            moveOneForward(player, Orientation.getOpposite(playerDirection));
        }
        for (int i = 0; i < number; i++) {
            if (i != 0) {
                try {
                    wait(Constants.TIME_BETWEEN_Action);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            moveOneForward(player, playerDirection);
            if (player.getRobot().isRebooting()) {
                break;
            }
        }
    }

    /**
     * trys to move the Roboter one square forward, also trys to push other robots who are in the way
     *
     * @param player          owner of the roboter
     * @param movingDirection direction to be moved
     */
    public void moveOneForward(Player player, Orientation movingDirection) {
        Coordinates playerPosition = player.getRobot().getPosition();
        if (activateBoardElements.wallIsBlocking(playerPosition, movingDirection)) {
            return;
        }
        if (activateBoardElements.isNextFieldOccupied(playerPosition, movingDirection)) {
            Player otherPlayer = playerManager.getPlayer(player.getRobot().getPosition().getNext(movingDirection));
            moveOneForward(otherPlayer, movingDirection);
        }
        if (!activateBoardElements.isNextFieldOccupied(playerPosition, movingDirection)) {
            player.getRobot().move(movingDirection);
            activateBoardElements.checkForPitOrEndOfBoard(player);
        }
    }

    private void playSpam(Player player, int register) {
        damageCardLogic.playCard(Card.Spam);
        playTopCard(player, register);
    }

    private void playTrojanHorse(Player player, int register) {
        damageCardLogic.playCard(Card.Trojan);
        discardSpam(player, 2);
        playTopCard(player, register);
    }

    private void playWorm(Player player, int registerIndex) {
        damageCardLogic.playCard(Card.Worm);
        Coordinates position = player.getRobot().getPosition();
        Boards boardName = board.getElement(position).get(0).getIsOnBoard();
        activateBoardElements.sendToRestartPoint(player, boardName);
        //remove worm card
        Register register = player.getRegister(registerIndex);
        register.setCard(null);
    }

    private void playVirus(Player player, int register) {
        damageCardLogic.playCard(Card.Virus);
        giveVirusToPlayersWithinRadius(player);
        playTopCard(player, register);
    }

    private void giveVirusToPlayersWithinRadius(Player player) {
        Coordinates playerPosition = player.getRobot().getPosition();
        // iterates through all player positions
        for (Player otherPlayer : playerManager.getPlayer()) {
            if (player.equals(otherPlayer)) {
                continue;
            }
            // checks if other players are within a 6-space radius of player who got a Virus card
            Coordinates otherPlayerPosition = otherPlayer.getRobot().getPosition();
            if (playerPosition.getDistance(otherPlayerPosition) <= 6) {
                // int this case a virus card is put on the discard deck of other player
                discardVirus(otherPlayer, 1);
            }
        }
    }

    private void playTopCard(Player player, int registerIndex) {
        Deck deck = player.getDeck();
        Register register = player.getRegister(registerIndex);
        Card cardDrawn = deck.drawCard(player.getID());
        register.setCard(cardDrawn);
        Sender.send(AllWrapperCreator.createReplaceCard(registerIndex + 1, cardDrawn, player.getID()));
        playRegister(player, registerIndex);
    }

    /**
     * turn the roboter right/ clockwise
     */
    public void turnRight(Player player) {
        player.getRobot().turnRight();
    }

    /**
     * turn the roboter left/ counterclockwise
     */
    public void turnLeft(Player player) {
        player.getRobot().turnLeft();
    }


    /**
     * Tries to add Spam Cards to player discard deck
     */
    public void discardSpam(Player player, int count) {
        damageCardLogic.discardCard(player, Card.Spam, count);
    }

    public void discardVirus(Player player, int count){
        damageCardLogic.discardCard(player, Card.Virus, count);
    }

}
