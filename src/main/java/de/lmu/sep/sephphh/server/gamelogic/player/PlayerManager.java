package de.lmu.sep.sephphh.server.gamelogic.player;

import de.lmu.sep.sephphh.server.socket.ClientHandler;
import de.lmu.sep.sephphh.shared.Coordinates;

import java.util.LinkedList;
import java.util.List;

/**
 * manages all Players
 */
public class PlayerManager {
    private final List<Player> playerList;

    public PlayerManager() {
        this.playerList = new LinkedList<>();
    }

    /**
     * add a player to the list
     */
    public void addPlayer(Player player) {
        playerList.add(player);
    }

    /**
     * Get list of all players
     */
    public List<Player> getPlayer() {
        return new LinkedList<>(playerList);
    }

    /**
     * Get player who is on this position
     */
    public Player getPlayer(Coordinates position) {
        for (Player player : playerList) {
            if (player.getRobot().getPosition().equals(position)) {
                return player;
            }
        }
        return null;
    }

    /**
     * Get List of all clientHandlers
     */
    public List<ClientHandler> getClientHandler() {
        List<ClientHandler> result = new LinkedList<>();
        for (Player player : playerList) {
            result.add(player.getClientHandler());
        }
        return result;
    }

    /**
     *
     * @return the amount of players in game
     */
    public int getAmountPlayers() {
        return playerList.size();
    }
}
