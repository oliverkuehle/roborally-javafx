package de.lmu.sep.sephphh.server.gamelogic.gamecourse.upgradeCards;

import de.lmu.sep.sephphh.server.gamelogic.player.Player;
import de.lmu.sep.sephphh.server.socket.Sender;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.AllWrapperCreator;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * logic for handling admin privilege upgrade card
 *
 * @author Tobias
 */
public class HandleAdminPrivilege {
    private static HandleAdminPrivilege instance;
    private final Map<Integer, List<Player>> trackPriority;


    public static HandleAdminPrivilege getInstance() {
        if(instance == null){
            instance = new HandleAdminPrivilege();
        }
        return instance;
    }

    private HandleAdminPrivilege() {
        trackPriority = new HashMap<>();
        int[] register = {1,2,3,4,5};
        for(int i: register){
            trackPriority.put(i, new LinkedList<>());
        }
    }

    /**
     * handle choose Register messages for admin privilege
     */
    public synchronized void chooseRegister(Player player, int register){
        List<Player> queue = trackPriority.get(register);
        if(isAllowed(player)){
            queue.add(0,player);
            Sender.send(AllWrapperCreator.createRegisterChosen(player.getID(), register));
        }
    }

    /**
     * get priority list
     */
    public synchronized List<Player> getPriorityList(int register){
        return trackPriority.get(register);
    }

    /**
     * reset all priority chosen
     */
    public synchronized void resetForNewRound(){
        for(List<Player> list: trackPriority.values()){
            list.clear();
        }
    }

    private boolean isAllowed(Player player) {
        int heUsed = getAmount(player);
        int heHas = player.getUpgradeSlots().getAmountOf(Card.AdminPrivilege);
        if(heHas <= heUsed){
            Sender.sendToOne(AllWrapperCreator.createError("no Privilege left"), player.getClientHandler());
            return false;
        }
        return true;
    }

    private int getAmount(Player playerToCheck){
        int result = 0;
        for(List<Player> playerList : trackPriority.values()){
            for(Player player:playerList){
                if(player.equals(playerToCheck)){
                    result++;
                }
            }
        }
        return result;
    }
}
