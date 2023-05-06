package de.lmu.sep.sephphh.shared.map.mapCreators;

import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.Orientation;
import de.lmu.sep.sephphh.shared.boardelements.*;
import de.lmu.sep.sephphh.shared.map.BoardJSONCreator;

import java.util.ArrayList;
import java.util.List;

/**
 * See {@link Board}
 */
public class FourA extends Board {
    BoardJSONCreator.MapType mapType = BoardJSONCreator.MapType.GameBoard;
    String name = "4A";

    public FourA() {

        //ConveyorBelt

        //Straight, speed 2

        //Left to right, speed 2
        ConveyorBelt leftToRight = new ConveyorBelt(List.of(Orientation.right, Orientation.left), 2, board);
        List<Coordinates> leftToRightCoordinates = new ArrayList<>(List.of(
                new Coordinates(2,3),
                new Coordinates(2,6)
        ));
        for (Coordinates coordinates : leftToRightCoordinates) {
            conveyorBeltMap.put(coordinates, leftToRight);
        }

        //Right to left, speed 2
        ConveyorBelt rightToLeft = new ConveyorBelt(List.of(Orientation.left, Orientation.right), 2, board);
        List<Coordinates> rightToLeftCoordinates = new ArrayList<>(List.of(
                new Coordinates(7,3),
                new Coordinates(7,6)
        ));
        for (Coordinates coordinates : rightToLeftCoordinates) {
            conveyorBeltMap.put(coordinates, rightToLeft);
        }

        //Top to bottom, speed 2
        ConveyorBelt topToBottom = new ConveyorBelt(List.of(Orientation.bottom, Orientation.top), 2, board);
        List<Coordinates> topToBottomCoordinates = new ArrayList<>(List.of(
                new Coordinates(1,0),
                new Coordinates(1,1),
                new Coordinates(1,2),
                new Coordinates(8,1),
                new Coordinates(8,2)
        ));
        for (Coordinates coordinates : topToBottomCoordinates) {
            conveyorBeltMap.put(coordinates, topToBottom);
        }

        //Bottom to top, speed 2
        ConveyorBelt bottomToTop = new ConveyorBelt(List.of(Orientation.top, Orientation.bottom), 2, board);
        List<Coordinates> bottomToTopCoordinates = new ArrayList<>(List.of(
                new Coordinates(1,8),
                new Coordinates(1,7),
                new Coordinates(8,9),
                new Coordinates(8,8),
                new Coordinates(8,7)
        ));
        for (Coordinates coordinates : bottomToTopCoordinates) {
            conveyorBeltMap.put(coordinates, bottomToTop);
        }

        //Curves, Speed 2

        //Top to left, speed 2
        ConveyorBelt topToLeft = new ConveyorBelt(List.of(Orientation.left, Orientation.top), 2, board);
        List<Coordinates> topToLeftCoordinates = new ArrayList<>(List.of(
                new Coordinates(8,3)
        ));
        for (Coordinates coordinates : topToLeftCoordinates) {
            conveyorBeltMap.put(coordinates, topToLeft);
        }

        //Top to right, speed 2
        ConveyorBelt topToRight = new ConveyorBelt(List.of(Orientation.right, Orientation.top), 2, board);
        List<Coordinates> topToRightCoordinates = new ArrayList<>(List.of(
                new Coordinates(1,3)
        ));
        for (Coordinates coordinates : topToRightCoordinates) {
            conveyorBeltMap.put(coordinates, topToRight);
        }

        //Left to top, speed 2
        ConveyorBelt leftToTop = new ConveyorBelt(List.of(Orientation.top, Orientation.left), 2, board);
        List<Coordinates> leftToTopCoordinates = new ArrayList<>(List.of(
                //INPUT
        ));
        for (Coordinates coordinates : leftToTopCoordinates) {
            conveyorBeltMap.put(coordinates, leftToTop);
        }

        //Left to bottom, speed 2
        ConveyorBelt leftToBottom = new ConveyorBelt(List.of(Orientation.bottom, Orientation.left), 2, board);
        List<Coordinates> leftToBottomCoordinates = new ArrayList<>(List.of(
                //INPUT
        ));
        for (Coordinates coordinates : leftToBottomCoordinates) {
            conveyorBeltMap.put(coordinates, leftToBottom);
        }

        //Bottom to left, speed 2
        ConveyorBelt bottomToLeft = new ConveyorBelt(List.of(Orientation.left, Orientation.bottom), 2, board);
        List<Coordinates> bottomToLeftCoordinates = new ArrayList<>(List.of(
                new Coordinates(8,6)
        ));
        for (Coordinates coordinates : bottomToLeftCoordinates) {
            conveyorBeltMap.put(coordinates, bottomToLeft);
        }

        //Bottom to right, speed 2
        ConveyorBelt bottomToRight = new ConveyorBelt(List.of(Orientation.right, Orientation.bottom), 2, board);
        List<Coordinates> bottomToRightCoordinates = new ArrayList<>(List.of(
                new Coordinates(1,6)
        ));
        for (Coordinates coordinates : bottomToRightCoordinates) {
            conveyorBeltMap.put(coordinates, bottomToRight);
        }

        //Right to bottom, speed 2
        ConveyorBelt rightToBottom = new ConveyorBelt(List.of(Orientation.bottom, Orientation.right), 2, board);
        List<Coordinates> rightToBottomCoordinates = new ArrayList<>(List.of(
                //INPUT
        ));
        for (Coordinates coordinates : rightToBottomCoordinates) {
            conveyorBeltMap.put(coordinates, rightToBottom);
        }

        //Right to top, speed 2
        ConveyorBelt rightToTop = new ConveyorBelt(List.of(Orientation.top, Orientation.right), 2, board);
        List<Coordinates> rightToTopCoordinates = new ArrayList<>(List.of(
                //INPUT
        ));
        for (Coordinates coordinates : rightToTopCoordinates) {
            conveyorBeltMap.put(coordinates, rightToTop);
        }

        //Triples, speed 2

        //INPUT WITH LIVE TEMPLATE CBELT2

        //Straight, speed 1

        //Left to right, speed 1
        ConveyorBelt leftToRight1 = new ConveyorBelt(List.of(Orientation.right, Orientation.left), 1, board);
        List<Coordinates> leftToRight1Coordinates = new ArrayList<>(List.of(
                new Coordinates(5,8)
        ));
        for (Coordinates coordinates : leftToRight1Coordinates) {
            conveyorBeltMap.put(coordinates, leftToRight1);
        }

        //Right to left, speed 1
        ConveyorBelt rightToLeft1 = new ConveyorBelt(List.of(Orientation.left, Orientation.right), 1, board);
        List<Coordinates> rightToLeft1Coordinates = new ArrayList<>(List.of(
                new Coordinates(4,1)
        ));
        for (Coordinates coordinates : rightToLeft1Coordinates) {
            conveyorBeltMap.put(coordinates, rightToLeft1);
        }

        //Top to bottom, speed 1
        ConveyorBelt topToBottom1 = new ConveyorBelt(List.of(Orientation.bottom, Orientation.top), 1, board);
        List<Coordinates> topToBottom1Coordinates = new ArrayList<>(List.of(
                //INPUT
        ));
        for (Coordinates coordinates : topToBottom1Coordinates) {
            conveyorBeltMap.put(coordinates, topToBottom1);
        }

        //Bottom to top, speed 1
        ConveyorBelt bottomToTop1 = new ConveyorBelt(List.of(Orientation.top, Orientation.bottom), 1, board);
        List<Coordinates> bottomToTop1Coordinates = new ArrayList<>(List.of(
                //INPUT
        ));
        for (Coordinates coordinates : bottomToTop1Coordinates) {
            conveyorBeltMap.put(coordinates, bottomToTop1);
        }

        //Curves, Speed 1

        //Top to left, speed 1
        ConveyorBelt topToLeft1 = new ConveyorBelt(List.of(Orientation.left, Orientation.top), 1, board);
        List<Coordinates> topToLeft1Coordinates = new ArrayList<>(List.of(
                //INPUT
        ));
        for (Coordinates coordinates : topToLeft1Coordinates) {
            conveyorBeltMap.put(coordinates, topToLeft1);
        }

        //Top to right, speed 1
        ConveyorBelt topToRight1 = new ConveyorBelt(List.of(Orientation.right, Orientation.top), 1, board);
        List<Coordinates> topToRight1Coordinates = new ArrayList<>(List.of(
                //INPUT
        ));
        for (Coordinates coordinates : topToRight1Coordinates) {
            conveyorBeltMap.put(coordinates, topToRight1);
        }

        //Left to top, speed 1
        ConveyorBelt leftToTop1 = new ConveyorBelt(List.of(Orientation.top, Orientation.left), 1, board);
        List<Coordinates> leftToTop1Coordinates = new ArrayList<>(List.of(
                new Coordinates(6,8)
        ));
        for (Coordinates coordinates : leftToTop1Coordinates) {
            conveyorBeltMap.put(coordinates, leftToTop1);
        }

        //Left to bottom, speed 1
        ConveyorBelt leftToBottom1 = new ConveyorBelt(List.of(Orientation.bottom, Orientation.left), 1, board);
        List<Coordinates> leftToBottom1Coordinates = new ArrayList<>(List.of(
                //INPUT
        ));
        for (Coordinates coordinates : leftToBottom1Coordinates) {
            conveyorBeltMap.put(coordinates, leftToBottom1);
        }

        //Bottom to left, speed 1
        ConveyorBelt bottomToLeft1 = new ConveyorBelt(List.of(Orientation.left, Orientation.bottom), 1, board);
        List<Coordinates> bottomToLeft1Coordinates = new ArrayList<>(List.of(
                //INPUT
        ));
        for (Coordinates coordinates : bottomToLeft1Coordinates) {
            conveyorBeltMap.put(coordinates, bottomToLeft1);
        }

        //Bottom to right, speed 1
        ConveyorBelt bottomToRight1 = new ConveyorBelt(List.of(Orientation.right, Orientation.bottom), 1, board);
        List<Coordinates> bottomToRight1Coordinates = new ArrayList<>(List.of(
                //INPUT
        ));
        for (Coordinates coordinates : bottomToRight1Coordinates) {
            conveyorBeltMap.put(coordinates, bottomToRight1);
        }

        //Right to bottom, speed 1
        ConveyorBelt rightToBottom1 = new ConveyorBelt(List.of(Orientation.bottom, Orientation.right), 1, board);
        List<Coordinates> rightToBottom1Coordinates = new ArrayList<>(List.of(
                new Coordinates(3,1)
        ));
        for (Coordinates coordinates : rightToBottom1Coordinates) {
            conveyorBeltMap.put(coordinates, rightToBottom1);
        }

        //Right to top, speed 1
        ConveyorBelt rightToTop1 = new ConveyorBelt(List.of(Orientation.top, Orientation.right), 1, board);
        List<Coordinates> rightToTop1Coordinates = new ArrayList<>(List.of(
                //INPUT
        ));
        for (Coordinates coordinates : rightToTop1Coordinates) {
            conveyorBeltMap.put(coordinates, rightToTop1);
        }

        //Triples, speed 1

        //INPUT WITH LIVE TEMPLATE CBELT1

        //EnergySpaces
        List<Coordinates> energySpaces = new ArrayList<>(List.of(
                new Coordinates(9,0),
                new Coordinates(1,5),
                new Coordinates(5,4),
                new Coordinates(4,9),
                new Coordinates(9,5)
        ));
        for (Coordinates coordinates : energySpaces) {
            energySpaceMap.put(coordinates, new EnergySpace(1, board));
        }

        //Walls

        wallMap.put(new Coordinates(0,4), new Wall(new ArrayList<>(List.of(Orientation.top)), board));
        wallMap.put(new Coordinates(0,5), new Wall(new ArrayList<>(List.of(Orientation.bottom)), board));
        wallMap.put(new Coordinates(1,9), new Wall(new ArrayList<>(List.of(Orientation.left)), board));
        wallMap.put(new Coordinates(2,2), new Wall(new ArrayList<>(List.of(Orientation.top)), board));
        wallMap.put(new Coordinates(2,7), new Wall(new ArrayList<>(List.of(Orientation.bottom)), board));
        wallMap.put(new Coordinates(3,5), new Wall(new ArrayList<>(List.of(Orientation.left)), board));
        wallMap.put(new Coordinates(3,9), new Wall(new ArrayList<>(List.of(Orientation.right)), board));
        wallMap.put(new Coordinates(4,3), new Wall(new ArrayList<>(List.of(Orientation.left)), board));
        wallMap.put(new Coordinates(4,6), new Wall(new ArrayList<>(List.of(Orientation.left)), board));
        wallMap.put(new Coordinates(5,3), new Wall(new ArrayList<>(List.of(Orientation.right)), board));
        wallMap.put(new Coordinates(5,6), new Wall(new ArrayList<>(List.of(Orientation.right)), board));
        wallMap.put(new Coordinates(6,0), new Wall(new ArrayList<>(List.of(Orientation.left)), board));
        wallMap.put(new Coordinates(6,4), new Wall(new ArrayList<>(List.of(Orientation.right)), board));
        wallMap.put(new Coordinates(7,2), new Wall(new ArrayList<>(List.of(Orientation.top)), board));
        wallMap.put(new Coordinates(7,7), new Wall(new ArrayList<>(List.of(Orientation.bottom)), board));
        wallMap.put(new Coordinates(8,0), new Wall(new ArrayList<>(List.of(Orientation.right)), board));
        wallMap.put(new Coordinates(9,4), new Wall(new ArrayList<>(List.of(Orientation.top)), board));
        wallMap.put(new Coordinates(9,5), new Wall(new ArrayList<>(List.of(Orientation.bottom)), board));

        //Lasers
        laserMap.put(new Coordinates(2,2), new Laser(1, Orientation.bottom, board));
        laserMap.put(new Coordinates(1,9), new Laser(1, Orientation.right, board));
        laserMap.put(new Coordinates(4,3), new Laser(1, Orientation.right, board));
        laserMap.put(new Coordinates(5,6), new Laser(1, Orientation.left, board));
        laserMap.put(new Coordinates(8,0), new Laser(1, Orientation.left, board));
        laserMap.put(new Coordinates(7,7), new Laser(1, Orientation.top, board));

        //Gears
        gearMap.put(new Coordinates(3,4), new Gear(false, board));
        gearMap.put(new Coordinates(6,5), new Gear(true, board));

        //PushPanels

        //Pits
        pitMap.put(new Coordinates(3,2), new Pit(board));
        pitMap.put(new Coordinates(3,3), new Pit(board));
        pitMap.put(new Coordinates(3,6), new Pit(board));
        pitMap.put(new Coordinates(3,7), new Pit(board));
        pitMap.put(new Coordinates(6,2), new Pit(board));
        pitMap.put(new Coordinates(6,3), new Pit(board));
        pitMap.put(new Coordinates(6,6), new Pit(board));
        pitMap.put(new Coordinates(6,7), new Pit(board));
    }

    public BoardJSONCreator.MapType getMapType() {
        return mapType;
    }

    public String getName() {
        return name;
    }
}