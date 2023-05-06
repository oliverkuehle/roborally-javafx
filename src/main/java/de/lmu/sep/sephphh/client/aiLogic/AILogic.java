package de.lmu.sep.sephphh.client.aiLogic;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.model.Player;
import de.lmu.sep.sephphh.client.viewModel.mainStage.board.TileFactoryAI;
import de.lmu.sep.sephphh.shared.Coordinates;

/**
 * Generell AI Logic for the AIs
 * @author Sara Ruckstuhl, Luise Donat
 */

public class AILogic {
    /**
     * Chooses starting position for AI robot and checks if it is already taken.
     */
    public static Coordinates chooseStartingField() {
        for (Coordinates startingPoint : TileFactoryAI.getStartingPoints()) {
            if (!startPointIsTaken(startingPoint)) {
                return startingPoint;
            }
        }
        return null;
    }

    private static boolean startPointIsTaken(Coordinates startingPoint) {
        boolean isTaken = false;
        for (Player player : Database.getInstance().getPlayerList()) {
            if (player.getRobotCoordinates() != null) {
                isTaken = player.getRobotCoordinates().equals(startingPoint);
            }
        }
        return isTaken;
    }
}
