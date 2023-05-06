package de.lmu.sep.sephphh.shared.map;

import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.Orientation;
import de.lmu.sep.sephphh.shared.boardelements.*;
import de.lmu.sep.sephphh.shared.map.mapCreators.Board;
import de.lmu.sep.sephphh.shared.map.wrapper.MapWrapper;
import de.lmu.sep.sephphh.shared.map.wrapper.Field;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Creates JSON-files from the different {@link de.lmu.sep.sephphh.shared.map.mapCreators.Board}s.
 */
public class BoardJSONCreator {
    List<List<List<Field>>> xList;
    MapType mapType;
    String mapName;
    Map<Coordinates, Antenna> antennaMap;
    Map<Coordinates, ConveyorBelt> conveyorBeltMap;
    Map<Coordinates, EnergySpace> energySpaceMap;
    Map<Coordinates, Gear> gearMap;
    Map<Coordinates, Laser> laserMap;
    Map<Coordinates, Pit> pitMap;
    Map<Coordinates, PushPanel> pushPanelMap;
    Map<Coordinates, StartingPoint> startingPointMap;
    Map<Coordinates, Wall> wallMap;

    public BoardJSONCreator(Board board) {
        this.mapType = board.getMapType();
        this.mapName = board.getName();
        this.antennaMap = board.getAntennaMap();
        this.conveyorBeltMap = board.getConveyorBeltMap();
        this.energySpaceMap = board.getEnergySpaceMap();
        this.gearMap = board.getGearMap();
        this.laserMap = board.getLaserMap();
        this.pitMap = board.getPitMap();
        this.pushPanelMap = board.getPushPanelMap();
        this.startingPointMap = board.getStartingPointMap();
        this.wallMap = board.getWallMap();
        xList = new ArrayList<>();
    }

    /**
     * Takes every given map (each containing (Coordinates, BoardElement) and creates a List containing all elements.
     * @return List containing the created board from the map object
     * @author Mario Sögtrop
     */
    public List<List<List<Field>>> createMapList() {
        initiateXList();
        //Antenna
        for (Map.Entry<Coordinates, Antenna> entry : antennaMap.entrySet()) {
            Field field;
            Coordinates coordinates = entry.getKey();
            List<Orientation> orientations = new ArrayList<>();
            orientations.add(entry.getValue().getOrientation());
            field = new Field(FieldType.Antenna, mapName, null, orientations, null, null);
            xList.get(coordinates.getXAxis()).get(coordinates.getYAxis()).add(field);
        }

        //ConveyorBelt
        for (Map.Entry<Coordinates, ConveyorBelt> entry : conveyorBeltMap.entrySet()) {
            Field field;
            Coordinates coordinates = entry.getKey();
            List<Orientation> orientations = entry.getValue().getOrientations();
            int speed = entry.getValue().getSpeed();
            field = new Field(FieldType.ConveyorBelt, mapName, speed, orientations, null, null);
            xList.get(coordinates.getXAxis()).get(coordinates.getYAxis()).add(field);
        }

        //EnergySPace
        for (Map.Entry<Coordinates, EnergySpace> entry : energySpaceMap.entrySet()) {
            Field field;
            Coordinates coordinates = entry.getKey();
            int count = entry.getValue().getCount();
            field = new Field(FieldType.EnergySpace, mapName, null, null, null, count);
            xList.get(coordinates.getXAxis()).get(coordinates.getYAxis()).add(field);
        }

        //Gear
        for (Map.Entry<Coordinates, Gear> entry : gearMap.entrySet()) {
            Field field;
            Coordinates coordinates = entry.getKey();
            boolean clockwise = entry.getValue().isClockWise();
            List<Orientation> orientations = new ArrayList<>();
            if (clockwise) {
                orientations.add(Orientation.clockwise);
            }
            else {
                orientations.add(Orientation.counterclockwise);
            }
            field = new Field(FieldType.Gear, mapName, null, orientations, null, null);
            xList.get(coordinates.getXAxis()).get(coordinates.getYAxis()).add(field);
        }

        //Wall
        for (Map.Entry<Coordinates, Wall> entry : wallMap.entrySet()) {
            Field field;
            Coordinates coordinates = entry.getKey();
            List<Orientation> orientations = entry.getValue().getOrientations();
            field = new Field(FieldType.Wall, mapName, null, orientations, null, null);
            xList.get(coordinates.getXAxis()).get(coordinates.getYAxis()).add(field);
        }

        //Laser
        for (Map.Entry<Coordinates, Laser> entry : laserMap.entrySet()) {
            Field field;
            Coordinates coordinates = entry.getKey();
            int count = entry.getValue().getDamage();
            List<Orientation> orientations = new ArrayList<>();
            orientations.add(entry.getValue().getDirectionFacing());
            field = new Field(FieldType.Laser, mapName, null, orientations, null, count);
            xList.get(coordinates.getXAxis()).get(coordinates.getYAxis()).add(field);
        }

        //Pit
        for (Map.Entry<Coordinates, Pit> entry : pitMap.entrySet()) {
            Field field;
            Coordinates coordinates = entry.getKey();
            field = new Field(FieldType.Pit, mapName, null, null, null, null);
            xList.get(coordinates.getXAxis()).get(coordinates.getYAxis()).add(field);
        }

        //PushPanel
        for (Map.Entry<Coordinates, PushPanel> entry : pushPanelMap.entrySet()) {
            Field field;
            Coordinates coordinates = entry.getKey();
            List<Integer> registers = entry.getValue().getRegisters();
            List<Orientation> orientations = new ArrayList<>();
            orientations.add(entry.getValue().getOrientation());
            field = new Field(FieldType.PushPanel, mapName, null, orientations, registers, null);
            xList.get(coordinates.getXAxis()).get(coordinates.getYAxis()).add(field);
        }

        //StartingPoint
        for (Map.Entry<Coordinates, StartingPoint> entry : startingPointMap.entrySet()) {
            Field field;
            Coordinates coordinates = entry.getKey();
            field = new Field(FieldType.StartPoint, mapName, null, null, null, null);
            xList.get(coordinates.getXAxis()).get(coordinates.getYAxis()).add(field);
        }

        fillRestWithEmptySpace();
        return xList;
    }
    
    public void initiateXList() {
        int xLength = 10;
        int yLength;
        if (mapType == MapType.StartBoard) {
            yLength = 3;
        }
        else {
            yLength = 10;
        }
        for (int i = 0; i < xLength; i++) {
            List<List<Field>> yList = new ArrayList<>();
            for (int j = 0; j < yLength; j++) {
                List<Field> tileList = new ArrayList<>();
                yList.add(tileList);
            }
            xList.add(yList);
        }
    }

    /**
     * Fills the completed xList with empty space (aka floor tiles)
     * @author Mario Sögtrop
     */
    private void fillRestWithEmptySpace() {
        for (List<List<Field>> yList : xList) {
            for (List<Field> tileList : yList) {
                if (tileList.isEmpty()) {
                    Field wrapper = new Field(FieldType.Empty, mapName, null, null, null, null);
                    tileList.add(wrapper);
                }
            }
        }
    }

    /**
     * Creates a Json file containing the created map and saves it in resources
     * @throws IOException for the wrapper
     * @author Mario Sögtrop
     */
    public void createJSONFile() throws IOException {
        createMapList();
        MapWrapper wrapper = new MapWrapper(xList);
        FileWriter file = new FileWriter("src\\main\\resources\\de\\lmu\\sep\\sephphh\\shared\\communication\\lobby\\jsons\\singleboards\\" + mapName + ".json");
        file.write(wrapper.wrapInJson());
        file.close();
    }
    
    public enum MapType {
        StartBoard,
        GameBoard
    }
}
