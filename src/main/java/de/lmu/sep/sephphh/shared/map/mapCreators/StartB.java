package de.lmu.sep.sephphh.shared.map.mapCreators;

import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.Orientation;
import de.lmu.sep.sephphh.shared.boardelements.Antenna;
import de.lmu.sep.sephphh.shared.boardelements.StartingPoint;
import de.lmu.sep.sephphh.shared.boardelements.Wall;
import de.lmu.sep.sephphh.shared.map.BoardJSONCreator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * See {@link Board}
 */
public class StartB extends Board {
    BoardJSONCreator.MapType mapType = BoardJSONCreator.MapType.StartBoard;
    String name = "B";

    public StartB() {
        //Antenna
        antennaMap.put(new Coordinates(4,2), new Antenna(Orientation.top, board));

        //Starting Points
        StartingPoint startingPoint = new StartingPoint(board);
        List<Coordinates> startingPointCoordinates = new ArrayList<>(Arrays.asList(
                new Coordinates(0,1),
                new Coordinates(2,2),
                new Coordinates(4,1),
                new Coordinates(5,1),
                new Coordinates(7,2),
                new Coordinates(9,1)
        ));
        for (Coordinates coordinates : startingPointCoordinates) {
            startingPointMap.put(coordinates, startingPoint);
        }

        //Walls
        wallMap.put(new Coordinates(0,0), new Wall(new ArrayList<>(List.of(Orientation.top)), board));
        wallMap.put(new Coordinates(1,1), new Wall(new ArrayList<>(List.of(Orientation.left)), board));
        wallMap.put(new Coordinates(2,0), new Wall(new ArrayList<>(List.of(Orientation.right, Orientation.top)), board));
        wallMap.put(new Coordinates(4,0), new Wall(new ArrayList<>(List.of(Orientation.top)), board));
        wallMap.put(new Coordinates(5,0), new Wall(new ArrayList<>(List.of(Orientation.top)), board));
        wallMap.put(new Coordinates(7,0), new Wall(new ArrayList<>(List.of(Orientation.top, Orientation.left)), board));
        wallMap.put(new Coordinates(8,1), new Wall(new ArrayList<>(List.of(Orientation.right)), board));
        wallMap.put(new Coordinates(9,0), new Wall(new ArrayList<>(List.of(Orientation.top)), board));
    }

    @Override
    public BoardJSONCreator.MapType getMapType() {
        return mapType;
    }

    @Override
    public String getName() {
        return name;
    }
}
