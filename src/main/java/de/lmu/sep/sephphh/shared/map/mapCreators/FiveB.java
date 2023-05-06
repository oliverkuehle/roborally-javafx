package de.lmu.sep.sephphh.shared.map.mapCreators;

import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.Orientation;
import de.lmu.sep.sephphh.shared.boardelements.ConveyorBelt;
import de.lmu.sep.sephphh.shared.boardelements.EnergySpace;
import de.lmu.sep.sephphh.shared.boardelements.Laser;
import de.lmu.sep.sephphh.shared.boardelements.Wall;
import de.lmu.sep.sephphh.shared.map.BoardJSONCreator;

import java.util.ArrayList;
import java.util.List;

/**
 * See {@link Board}
 */
public class FiveB extends Board{
    BoardJSONCreator.MapType mapType = BoardJSONCreator.MapType.GameBoard;
    String name = "5B";
    public FiveB() {
        //ConveyorBelt
        //Left to right, speed 2
        ConveyorBelt leftToRight = new ConveyorBelt(List.of(Orientation.right, Orientation.left),2, board);
        List<Coordinates> leftToRightCoordinates = new ArrayList<>(List.of(
                new Coordinates(0,7),
                new Coordinates(0,8),
                new Coordinates(2,8),
                new Coordinates(3,8),
                new Coordinates(4,8),
                new Coordinates(5,8),
                new Coordinates(6,8)
        ));
        for (Coordinates coordinates : leftToRightCoordinates) {
            conveyorBeltMap.put(coordinates, leftToRight);
        }
        //Right to left, speed 2
        ConveyorBelt rightToLeft = new ConveyorBelt(List.of(Orientation.left, Orientation.right),2, board);
        List<Coordinates> rightToLeftCoordinates = new ArrayList<>(List.of(
                new Coordinates(9,1),
                new Coordinates(9,2),
                new Coordinates(7,1),
                new Coordinates(6,1),
                new Coordinates(5,1),
                new Coordinates(4,1),
                new Coordinates(3,1)
        ));
        for (Coordinates coordinates : rightToLeftCoordinates) {
            conveyorBeltMap.put(coordinates, rightToLeft);
        }
        //Top to bottom, speed 2
        ConveyorBelt topToBottom = new ConveyorBelt(List.of(Orientation.bottom, Orientation.top),2,board);
        List<Coordinates> topToBottomCoordinates = new ArrayList<>(List.of(
                new Coordinates(1,0),
                new Coordinates(2,0),
                new Coordinates(1,2),
                new Coordinates(1,3),
                new Coordinates(1,4),
                new Coordinates(1,5),
                new Coordinates(1,6)
        ));
        for (Coordinates coordinates : topToBottomCoordinates) {
            conveyorBeltMap.put(coordinates, topToBottom);
        }
        //Bottom to top, speed 2
        ConveyorBelt bottomToTop = new ConveyorBelt(List.of(Orientation.top, Orientation.bottom),2,board);
        List<Coordinates> bottomToTopCoordinates = new ArrayList<>(List.of(
                new Coordinates(7,9),
                new Coordinates(8,9),
                new Coordinates(8,7),
                new Coordinates(8,6),
                new Coordinates(8,5),
                new Coordinates(8,4),
                new Coordinates(8,3)
        ));
        for (Coordinates coordinates : bottomToTopCoordinates) {
            conveyorBeltMap.put(coordinates, bottomToTop);
        }
        //Triples, speed 2
        conveyorBeltMap.put(new Coordinates(1,1), new ConveyorBelt(List.of(Orientation.bottom, Orientation.top, Orientation.right), 2, board));
        conveyorBeltMap.put(new Coordinates(2,1), new ConveyorBelt(List.of(Orientation.left, Orientation.right, Orientation.top), 2, board));
        conveyorBeltMap.put(new Coordinates(8,1), new ConveyorBelt(List.of(Orientation.left, Orientation.right, Orientation.bottom), 2, board));
        conveyorBeltMap.put(new Coordinates(8,2), new ConveyorBelt(List.of(Orientation.top, Orientation.bottom, Orientation.right), 2, board));
        conveyorBeltMap.put(new Coordinates(1,7), new ConveyorBelt(List.of(Orientation.bottom, Orientation.top, Orientation.left), 2, board));
        conveyorBeltMap.put(new Coordinates(1,8), new ConveyorBelt(List.of(Orientation.right, Orientation.left, Orientation.top), 2, board));
        conveyorBeltMap.put(new Coordinates(7,8), new ConveyorBelt(List.of(Orientation.right, Orientation.left, Orientation.bottom), 2, board));
        conveyorBeltMap.put(new Coordinates(8,8), new ConveyorBelt(List.of(Orientation.top, Orientation.bottom, Orientation.left), 2, board));

        //EnergySpaces
        List<Coordinates> energySpaces = new ArrayList<>(List.of(
                new Coordinates(9,0),
                new Coordinates(2,2),
                new Coordinates(5,4),
                new Coordinates(4,5),
                new Coordinates(7,7),
                new Coordinates(0,9)
        ));
        for (Coordinates coordinates : energySpaces) {
            energySpaceMap.put(coordinates, new EnergySpace(1, board));
        }

        //Walls
        wallMap.put(new Coordinates(3,3), new Wall(List.of(Orientation.top),board));
        wallMap.put(new Coordinates(5,3), new Wall(List.of(Orientation.left),board));
        wallMap.put(new Coordinates(6,3), new Wall(List.of(Orientation.right),board));
        wallMap.put(new Coordinates(3,4), new Wall(List.of(Orientation.bottom),board));
        wallMap.put(new Coordinates(6,5), new Wall(List.of(Orientation.top),board));
        wallMap.put(new Coordinates(3,6), new Wall(List.of(Orientation.left),board));
        wallMap.put(new Coordinates(4,6), new Wall(List.of(Orientation.right),board));
        wallMap.put(new Coordinates(6,6), new Wall(List.of(Orientation.bottom),board));

        //Lasers
        laserMap.put(new Coordinates(5,3), new Laser(1, Orientation.right, board));
        laserMap.put(new Coordinates(3,4), new Laser(1, Orientation.top, board));
        laserMap.put(new Coordinates(6,5), new Laser(1, Orientation.bottom, board));
        laserMap.put(new Coordinates(4,6), new Laser(1, Orientation.left, board));
    }

    public BoardJSONCreator.MapType getMapType() {
        return mapType;
    }

    public String getName() {
        return name;
    }
}
