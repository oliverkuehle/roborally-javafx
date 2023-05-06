package de.lmu.sep.sephphh.server.serverGUI;

import de.lmu.sep.sephphh.server.gamelogic.gamecourse.activationPhase.DamageCardLogic;
import de.lmu.sep.sephphh.server.gamelogic.gamecourse.programmingPhase.HandCards;
import de.lmu.sep.sephphh.server.gamelogic.player.Player;
import de.lmu.sep.sephphh.server.gamelogic.player.Register;
import de.lmu.sep.sephphh.server.gamelogic.player.Robot;
import de.lmu.sep.sephphh.server.gamelogic.player.UpgradeSlots;
import de.lmu.sep.sephphh.server.socket.ClientHandler;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.Coordinates;
import javafx.beans.property.SimpleMapProperty;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

/**
 * stores Information about players for the info button in the server GUI
 *
 * @author Tobias
 */
public class DataModel {
    private static DataModel instance;
    private Map<Player, HandCards> handCardsMap;
    private final Map<Player, Stack<Card>> discardPileMap;
    private final Map<Player, Stack<Card>> programmingDeckMap;
    private final Map<Player, Register[]> registerMap;
    private final Map<Player, UpgradeSlots> upgradeSlotsMap;
    private final DamageCardLogic damageCardLogic = DamageCardLogic.getInstance();
    private ViewModel controller;

    public static DataModel getInstance() {
        if (instance == null) {
            instance = new DataModel();
        }
        return instance;
    }

    private DataModel() {
        handCardsMap = new SimpleMapProperty<>();
        discardPileMap = new HashMap<>();
        programmingDeckMap = new HashMap<>();
        registerMap = new HashMap<>();
        upgradeSlotsMap = new HashMap<>();
    }

    public void setController(ViewModel controller) {
        this.controller = controller;
    }

    public synchronized void setHandCardsMap(Map<Player, HandCards> handCardsMap) {
        this.handCardsMap = handCardsMap;
        DataModel.getInstance().update();
    }

    public synchronized void setDiscardPile(Stack<Card> discardPile, Player player) {
        discardPileMap.put(player, discardPile);
    }

    public synchronized void setProgrammingDeck(Stack<Card> programmingDeck, Player player) {
        programmingDeckMap.put(player, programmingDeck);
    }

    public synchronized void setRegister(Register[] register, Player player) {
        registerMap.put(player, register);
    }

    public synchronized void setUpgradeSlots(Player player, UpgradeSlots upgradeSlots) {
        upgradeSlotsMap.put(player, upgradeSlots);
    }

    /**
     * reset stored information for new Game
     */
    public void resetNewGame() {
        handCardsMap.clear();
        discardPileMap.clear();
        programmingDeckMap.clear();
        registerMap.clear();
    }

    /**
     * update the text in popover
     */
    public void update() {
        if (controller != null) {
            controller.updatePopup();
        }
    }

    /**
     * return the String representation of the info stored
     */
    public synchronized String print() {
        StringBuilder str = new StringBuilder();
        //HandCards
        str.append("\nHandCards: \n");
        HashMap<Player, HandCards> playerHandCardsHashMap = new HashMap<>(handCardsMap);
        for (Map.Entry<Player, HandCards> entry : playerHandCardsHashMap.entrySet()) {
            str.append(entry.getKey().toString()).append(": \t").append(entry.getValue().getNewHandCards().toString()).append("\n");
        }
        //DiscardPile
        str.append("\nDiscard Piles: \n");
        for (Map.Entry<Player, Stack<Card>> entry : discardPileMap.entrySet()) {
            str.append(entry.getKey().toString()).append(": \t").append(entry.getValue().clone().toString()).append("\n");
        }
        //Programming Deck
        str.append("\nProgramming Decks: \n");
        for (Map.Entry<Player, Stack<Card>> entry : programmingDeckMap.entrySet()) {
            str.append(entry.getKey().toString()).append(": \t").append(entry.getValue().clone().toString()).append("\n");
        }
        //Registers
        str.append("\nRegister: \n");
        for (Map.Entry<Player, Register[]> entry : registerMap.entrySet()) {
            str.append(entry.getKey().toString()).append(": \t | ");
            for (Register register : entry.getValue()) {
                str.append(register.getCard()).append(" | ");
            }
            str.append("\n");
        }

        //Upgrade  Cards
        str.append("\nUpgradeCards:\n");
        for (Map.Entry<Player, UpgradeSlots> entry : upgradeSlotsMap.entrySet()) {
            str.append(entry.getKey().toString()).append(": \t");
            str.append("Temporary: \t").append(entry.getValue().getTemporaryUpgrades());
            str.append("\tPermanent: \t").append(entry.getValue().getPermanentUpgrades());
            str.append("\n");
        }

        //Damage Cards
        str.append("\nDamageCards:\n");
        for (Map.Entry<Card, DamageCardLogic.Pile> entry : damageCardLogic.getMap().entrySet()) {
            str.append(entry.getKey()).append(": ").append(entry.getValue().getAmount()).append("\t\t");
        }

        return str.toString();
    }

    /**
     * moves player to new position
     */
    public void activateCheat(String x_inputText, String y_inputText, ClientHandler clientHandler) {
        Player player = clientHandler.getPlayer();
        if(player == null){
            return;
        }
        Robot robot = player.getRobot();
        if(robot == null){
            return;
        }
        robot.setPosition(new Coordinates(
                Integer.parseInt(x_inputText)
                , Integer.parseInt(y_inputText)
        ));


    }
}
