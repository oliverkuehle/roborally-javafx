package de.lmu.sep.sephphh.client.communication;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.model.GlobalOptions;
import de.lmu.sep.sephphh.client.model.Player;
import de.lmu.sep.sephphh.shared.communication.connection.HelloClientWrapper;
import de.lmu.sep.sephphh.shared.communication.connection.WelcomeWrapper;
import de.lmu.sep.sephphh.shared.communication.specialmessages.ConnectionUpdateWrapper;

/**
 * Handles following wrapper types:
 * <ul>
 *     <li>HelloClient</li>
 *     <li>Alive</li>
 *     <li>Welcome</li>
 * </ul>
 *
 * @author Oliver Kühle
 */
public class ConnectionMessageHandler {

    private final Database database = Database.getInstance();
    private final MessageSender messageSender = MessageSender.getInstance();

    /**
     * Compares client's and server's protocol version.
     * Sends 'HelloServer' or 'Error' Message, depending on the result.
     * @param wrapper {@link HelloClientWrapper}
     */
    public void handleHelloClient(HelloClientWrapper wrapper) {
        String clientProtocol = GlobalOptions.PROTOCOL_VERSION;
        String serverProtocol = wrapper.getProtocol();
        if (clientProtocol.equals(serverProtocol)) messageSender.sendHelloServer(clientProtocol);
        else messageSender.sendError("Incompatible protocol version");
    }

    /**
     * Answers the server's Alive Message, confirming the stable connection.
     */
    public void handleAlive() {
        messageSender.sendAliveMessage();
    }

    /**
     * Saves the from server assigned id in the database as myID and sets ConnectionState to ReceivedId.
     * @param wrapper {@link WelcomeWrapper}
     */
    public void handleWelcome(WelcomeWrapper wrapper) {
        database.setMyId(wrapper.getClientID());
    }

    /**
     * Either removes, ignores or displays player who lost connection as AI.
     * @param wrapper {@link ConnectionUpdateWrapper}
     */
    public void handleConnectionUpdate(ConnectionUpdateWrapper wrapper) {
        int clientID = wrapper.getClientID();
        switch (wrapper.getAction()) {
            case "Remove" -> database.removePlayer(clientID);
            case "AIControl" -> {
                Player player = database.getPlayerById(clientID);
                String playerName = player.getName();
                if (!playerName.endsWith(" (AI)")) player.setName(playerName + " (AI)");
            }
            case "Ignore" -> {}
            default -> throw new IllegalArgumentException("Unexpected action: " + wrapper.getAction());
        }
    }
}
