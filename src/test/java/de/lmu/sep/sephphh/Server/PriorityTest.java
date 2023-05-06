package de.lmu.sep.sephphh.Server;

import de.lmu.sep.sephphh.server.gamelogic.gamecourse.activationPhase.Priority;
import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.Orientation;

import java.lang.reflect.Method;
import java.util.Arrays;

public class PriorityTest {

    public static void main(String[] args) throws Exception {
        priorityTest();
    }

    private static void priorityTest() throws Exception {
        int length = 9;
        Coordinates antennaPosition = new Coordinates(length / 2,length / 2);
        Priority priority = new Priority(antennaPosition, Orientation.top);
        //reflection
        Class<Priority> clazz = Priority.class;
        Method m = clazz.getDeclaredMethod("getValue", Coordinates.class);
        m.setAccessible(true);
        //matrix
        String[][] matrix = new String[length][length];
        for (int y = 0; y < length; y++){
            for (int x = 0; x < length; x++){
                Coordinates coordinates = new Coordinates(x ,y);
                matrix[y][x] = "X:" + x + " Y" + y + " V:" + m.invoke(priority, coordinates);
            }
        }
        for (int y = 0; y < length; y++){
            System.out.println(Arrays.toString(matrix[y]));
        }

        int[][] matrix2 = new int[length][length];
        for (int y = 0; y < length; y++){
            for (int x = 0; x < length; x++){
                Coordinates coordinates = new Coordinates(x ,y);
                matrix2[y][x] = (int) m.invoke(priority, coordinates);
            }
        }
        for (int y = 0; y < length; y++){
            System.out.println(Arrays.toString(matrix2[y]));
        }
    }
}
