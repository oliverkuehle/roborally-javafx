package de.lmu.sep.sephphh.server.gamelogic.player;

import de.lmu.sep.sephphh.server.serverGUI.DataModel;
import de.lmu.sep.sephphh.server.socket.ClientHandler;

/**
 * manages a single player during the game
 *
 * @author Tobias
 */
public class Player {
    private Robot robot;
    private final Deck deck;
    private final Register[] register;
    private final Checkpoint checkpoint;
    private final ClientHandler clientHandler;
    private final Energy energy;
    private final UpgradeSlots upgradeSlots;

    /**
     * Constructor
     *
     * @param clientHandler the client handler associated with this player
     */
    public Player(ClientHandler clientHandler) {
        this.robot = null;
        this.clientHandler = clientHandler;
        this.deck = new Deck();
        this.checkpoint = new Checkpoint();
        this.energy = new Energy();
        this.register = new Register[5];
        for (int i = 0; i < register.length; i++) {
            register[i] = new Register();
        }
        this.upgradeSlots = new UpgradeSlots();
        DataModel.getInstance().setProgrammingDeck(deck.getProgrammingDeck(), this);
        DataModel.getInstance().setDiscardPile(deck.getDiscardPile(), this);
        DataModel.getInstance().setRegister(register, this);
        DataModel.getInstance().setUpgradeSlots(this, upgradeSlots);
    }

    public void setRobot(Robot robot) {
        this.robot = robot;
    }

    public Robot getRobot() {
        return robot;
    }

    public Deck getDeck() {
        return deck;
    }

    /**
     * Get a specific Register
     */
    public Register getRegister(int number) {
        return register[number];
    }

    public Checkpoint getCheckpoint() {
        return checkpoint;
    }

    public ClientHandler getClientHandler() {
        return clientHandler;
    }

    public Energy getEnergy() {
        return energy;
    }

    public UpgradeSlots getUpgradeSlots() {
        return upgradeSlots;
    }

    /**
     * @return player ID
     */
    public int getID() {
        return clientHandler.getInfo().getPlayerID();
    }

    /**
     * @return true if the player has left the game and is under Ai Control
     */
    public boolean isAi() {
        return clientHandler.getInfo().isAiControl();
    }

    @Override
    public String toString() {
        return clientHandler.getInfo().getUserName();
    }
}
