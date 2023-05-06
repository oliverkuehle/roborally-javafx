package de.lmu.sep.sephphh.server.handlers;

import de.lmu.sep.sephphh.server.gamelogic.gamecourse.activationPhase.ActivationPhase;
import de.lmu.sep.sephphh.server.gamelogic.player.Player;
import de.lmu.sep.sephphh.server.socket.ClientHandler;
import de.lmu.sep.sephphh.shared.Orientation;
import de.lmu.sep.sephphh.shared.communication.actions.RebootDirectionWrapper;

/**
 * handles handlers for the game
 *
 * @author Tobias
 */
public class GameMessageHandler{

    private static GameMessageHandler instance;
    private final SetupPhaseMessageHandler setupPhaseMessageHandler;
    private final ProgrammingPhaseMessageHandler programmingPhaseMessageHandler;
    private final ActivationPhaseMessageHandler activationPhaseMessageHandler;
    private final UpgradePhaseMessageHandler upgradePhaseMessageHandler;
    private ActivationPhase activationPhase;

    public static GameMessageHandler getInstance() {
        if(instance == null){
            instance = new GameMessageHandler();
        }
        return instance;
    }

    private GameMessageHandler() {
        setupPhaseMessageHandler = new SetupPhaseMessageHandler();
        programmingPhaseMessageHandler = new ProgrammingPhaseMessageHandler();
        activationPhaseMessageHandler = new ActivationPhaseMessageHandler();
        upgradePhaseMessageHandler = new UpgradePhaseMessageHandler();
    }

    /**
     * accepts Reboot direction messages from the Client
     */
    protected void handleRebootDirection(RebootDirectionWrapper wrapper, ClientHandler client){
        if(activationPhase != null) {
            Player player = client.getPlayer();
            Orientation direction = wrapper.getDirection();
            activationPhase.handleRebootDirection(player, direction);
        }
    }

    public SetupPhaseMessageHandler getSetupPhaseMessageHandler() {
        return setupPhaseMessageHandler;
    }

    public ProgrammingPhaseMessageHandler getProgrammingPhaseMessageHandler() {
        return programmingPhaseMessageHandler;
    }

    public ActivationPhaseMessageHandler getActivationPhaseMessageHandler() {
        return activationPhaseMessageHandler;
    }

    public UpgradePhaseMessageHandler getUpgradePhaseMessageHandler() {
        return upgradePhaseMessageHandler;
    }

    public void setActivationPhase(ActivationPhase activationPhase) {
        this.activationPhase = activationPhase;
    }
}
