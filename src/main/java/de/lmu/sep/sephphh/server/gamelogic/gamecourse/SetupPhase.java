package de.lmu.sep.sephphh.server.gamelogic.gamecourse;

import de.lmu.sep.sephphh.server.AI;
import de.lmu.sep.sephphh.server.gamelogic.board.Board;
import de.lmu.sep.sephphh.server.gamelogic.gamecourse.upgradePhase.UpgradePhase;
import de.lmu.sep.sephphh.server.gamelogic.player.Player;
import de.lmu.sep.sephphh.server.gamelogic.player.PlayerManager;
import de.lmu.sep.sephphh.server.gamelogic.player.Robot;
import de.lmu.sep.sephphh.server.handlers.GameMessageHandler;
import de.lmu.sep.sephphh.server.socket.Sender;
import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.Orientation;
import de.lmu.sep.sephphh.shared.boardelements.Antenna;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;
import de.lmu.sep.sephphh.shared.communication.turn.setupphase.SetStartingPointWrapper;

import java.util.LinkedList;
import java.util.List;

/**
 * Players choose their Starting positions and the Robots are generated
 *
 * @author Tobias
 */
public class SetupPhase {
    private final PlayerManager playerManager;
    private final GameMessageHandler gameMessageHandler;
    private final List<Coordinates> startingFields;
    private final Orientation startFacing;
    private final UpgradePhase upgradePhase;
    private final List<Coordinates> startingFieldAlreadyTaken;

    public SetupPhase(PlayerManager playerManager, GameMessageHandler gameMessageHandler, Board board, UpgradePhase upgradePhase) {
        this.playerManager = playerManager;
        this.gameMessageHandler = gameMessageHandler;
        this.startingFields = board.getListStartingFields();
        this.upgradePhase = upgradePhase;
        Antenna antenna = (Antenna) board.getElement(board.getPriorityAntennaPosition()).get(0);
        this.startFacing = antenna.getOrientation();
        this.startingFieldAlreadyTaken = new LinkedList<>();
    }

    /**
     * Play Setup Phase, draw Upgrades  for Upgrade shop and  lets Player choose starting Positions
     */
    public void setup() {
        //fill up shop
        upgradePhase.setup();

        //Players choose starting Positions
        for (Player player : playerManager.getPlayer()) {
            chooseStartPoint(player);
        }
    }

    private void chooseStartPoint(Player player) {
        int playerID = player.getClientHandler().getInfo().getPlayerID();
        Sender.send(AllWrapperCreator.createCurrentPlayer(playerID));
        Coordinates startingPointChosen;
        do {
            if (player.isAi()) {
                startingPointChosen = AI.chooseStartingPoint(startingFields, startingFieldAlreadyTaken);
                break;
            }
            SetStartingPointWrapper setStartingPointWrapper = gameMessageHandler.getSetupPhaseMessageHandler().getSetStartingPointWrapper(player.getClientHandler());
            if (player.isAi()) {
                startingPointChosen = AI.chooseStartingPoint(startingFields, startingFieldAlreadyTaken);
                break;
            }
            startingPointChosen = setStartingPointWrapper.getPostion();
        } while (!isAllowed(startingPointChosen, player));

        startingFieldAlreadyTaken.add(startingPointChosen);

        player.setRobot(new Robot(
                startFacing,
                startingPointChosen,
                player.getClientHandler().getInfo().getPlayerID()));

        Sender.send(AllWrapperCreator.createStartingPointTaken(startingPointChosen, playerID));
    }

    private boolean isAllowed(Coordinates startingPointChosen, Player player) {
        if (!startingFields.contains(startingPointChosen)) {
            Sender.sendToOne(AllWrapperCreator.createError("Not a starting Field"), player.getClientHandler());
            return false;
        }
        if (startingFieldAlreadyTaken.contains(startingPointChosen)) {
            Sender.sendToOne(AllWrapperCreator.createError("Starting Field already chosen"), player.getClientHandler());
            return false;
        }
        return true;
    }
}
