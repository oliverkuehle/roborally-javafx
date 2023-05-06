package de.lmu.sep.sephphh.server.gamelogic.gamecourse.activationPhase;

import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.Orientation;

import java.util.List;

/**
 * class used to determine Priority based on spatial correlation towards antenna
 *
 * @author Tobias
 */
public class Priority {
    private final Coordinates antennaPosition;
    private final int[] topUp;
    private List<Coordinates> checkFor;

    public Priority(Coordinates antennaPosition, Orientation direction) {
        this.antennaPosition = antennaPosition;

        topUp = new int[4];
        int rotation = direction.ordinal();
        for (int i = 0; i < 4; i++) {
            int index = (rotation + i) % 4;
            topUp[index] = (i + 1) * 100;
        }
    }

    /**
     * used to determine priority
     *
     * @param checkFor all coordinates to check for
     * @return the coordinates with the highest Priority
     */
    public Coordinates getFirst(List<Coordinates> checkFor) {
        this.checkFor = checkFor;
        eliminateDistance();
        if (checkFor.size() == 1) {
            return checkFor.get(0);
        }
        return eliminateDirection();
    }

    /**
     * Determine which players are closest to the Priority Antenna and eliminates the rest
     */
    private void eliminateDistance() {
        int min = checkFor.stream()
                .mapToInt(antennaPosition::getDistance)
                .min()
                .orElse(0);

        checkFor = checkFor.stream()
                .filter(x -> antennaPosition.getDistance(x) == min)
                .toList();
    }

    private Coordinates eliminateDirection() {
        int minDistance = Integer.MAX_VALUE;
        Coordinates result = null;
        for (Coordinates coordinates : checkFor) {
            int distance = getValue(coordinates);
            if (distance < minDistance) {
                minDistance = distance;
                result = coordinates;
            }
        }
        return result;
    }

    private int getValue(Coordinates check) {

        int xCheck = check.getXAxis();
        int yCheck = check.getYAxis();
        int xAntenna = antennaPosition.getXAxis();
        int yAntenna = antennaPosition.getYAxis();


        boolean xSame = xCheck == xAntenna;
        boolean xLarger = xCheck > xAntenna;
        boolean xSmaller = xCheck < xAntenna;

        boolean yLarger = yCheck > yAntenna;
        boolean ySmaller = yCheck < yAntenna;

        if ((xLarger || xSame) && ySmaller) {
            // 1.Quadrant
            int result = xCheck - xAntenna;
            return result + topUp[0];
        }
        if (xLarger) {
            //2.Quadrant
            int result = yCheck - yAntenna;
            return result + topUp[1];
        }
        if (yLarger) {
            //3.Quadrant
            int result = xAntenna - xCheck;
            return result + topUp[2];
        }
        if (xSmaller) {
            //4.Quadrant
            int result = yAntenna - yCheck;
            return result + topUp[3];
        }
        return -10;
    }
}
