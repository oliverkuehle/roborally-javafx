package de.lmu.sep.sephphh.server.gamelogic.gamecourse;

import de.lmu.sep.sephphh.server.gamelogic.board.Board;
import de.lmu.sep.sephphh.server.gamelogic.gamecourse.activationPhase.ActivationPhase;
import de.lmu.sep.sephphh.server.gamelogic.gamecourse.activationPhase.Priority;
import de.lmu.sep.sephphh.server.gamelogic.gamecourse.programmingPhase.ProgrammingPhase;
import de.lmu.sep.sephphh.server.gamelogic.gamecourse.upgradePhase.UpgradePhase;
import de.lmu.sep.sephphh.server.gamelogic.player.PlayerManager;
import de.lmu.sep.sephphh.server.handlers.GameMessageHandler;
import de.lmu.sep.sephphh.server.socket.Sender;
import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.Orientation;
import de.lmu.sep.sephphh.shared.boardelements.Antenna;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;

/**
 * plays the game by activating the phases of the game
 */
public class Game {
    private final PlayerManager playerManager;
    private final SetupPhase setupPhase;
    private final UpgradePhase upgradePhase;
    private final ProgrammingPhase programmingPhase;
    private final ActivationPhase activationPhase;


    public Game(Board gameBoard, PlayerManager playerManager, GameMessageHandler gameMessageHandler) {
        Coordinates antennaPosition = gameBoard.getPriorityAntennaPosition();
        Antenna antenna = gameBoard.getPriorityAntenna();
        Orientation direction = antenna.getOrientation();
        Priority priority = new Priority(antennaPosition, direction);

        this.playerManager = playerManager;
        this.upgradePhase = new UpgradePhase(playerManager, priority, gameMessageHandler);
        this.setupPhase = new SetupPhase(playerManager, gameMessageHandler, gameBoard, upgradePhase);
        this.programmingPhase = new ProgrammingPhase(playerManager, gameMessageHandler);
        this.activationPhase = new ActivationPhase(playerManager, gameBoard,gameMessageHandler, priority);
        gameMessageHandler.setActivationPhase(activationPhase);
    }

    /**
     * plays the game
     */
    public void playGame() {
        Sender.send(AllWrapperCreator.createActivePhase(0), playerManager.getClientHandler());
        setupPhase.setup();
        do {
            Sender.send(AllWrapperCreator.createActivePhase(1), playerManager.getClientHandler());
            upgradePhase.playUpgradePhase();

            Sender.send(AllWrapperCreator.createActivePhase(2), playerManager.getClientHandler());
            programmingPhase.playProgrammingPhase();

            Sender.send(AllWrapperCreator.createActivePhase(3), playerManager.getClientHandler());
        } while (activationPhase.playActivationPhase());
    }
}
