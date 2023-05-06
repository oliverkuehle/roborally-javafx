package de.lmu.sep.sephphh.server.gamelogic;

import de.lmu.sep.sephphh.server.gamelogic.board.Board;
import de.lmu.sep.sephphh.server.gamelogic.gamecourse.Game;
import de.lmu.sep.sephphh.server.gamelogic.player.Player;
import de.lmu.sep.sephphh.server.gamelogic.player.PlayerManager;
import de.lmu.sep.sephphh.server.handlers.GameMessageHandler;
import de.lmu.sep.sephphh.server.socket.ClientHandler;
import de.lmu.sep.sephphh.server.socket.ClientList;
import de.lmu.sep.sephphh.shared.BoardName;

/**
 * manages the classes for gameLogic, board and all players
 *
 * @author Tobias
 */
public class Hub {
    private final Game game;

    public Hub(ClientList clientList, BoardName boardSelected, GameMessageHandler gameMessageHandler) {
        PlayerManager playerManager = new PlayerManager();
        //adds Players to game
        for (ClientHandler clientHandler : clientList.getClients()) {
            Player player = new Player(clientHandler);
            playerManager.addPlayer(player);
            clientHandler.setPlayer(player);
        }
        Board board = new Board(boardSelected);
        this.game = new Game(board, playerManager, gameMessageHandler);
    }

    /**
     * start the game
     */
    public void startGame() {
        game.playGame();
    }
}
