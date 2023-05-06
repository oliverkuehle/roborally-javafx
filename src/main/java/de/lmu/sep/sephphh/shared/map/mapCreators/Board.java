package de.lmu.sep.sephphh.shared.map.mapCreators;

import de.lmu.sep.sephphh.shared.Boards;
import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.boardelements.*;
import de.lmu.sep.sephphh.shared.map.BoardJSONCreator;

import java.util.HashMap;
import java.util.Map;

/**
 * Abstract class for all 12 different boards and the two startboards. All maps are created by adding each BoardElement with the corresponding coordinate to the correct list.
 * @author Mario Sögtrop
 */
public abstract class Board {
    BoardJSONCreator.MapType mapType;
    String name;
    Boards board = Boards.START_A;
    Map<Coordinates, Antenna> antennaMap = new HashMap<>();
    Map<Coordinates, ConveyorBelt> conveyorBeltMap = new HashMap<>();
    Map<Coordinates, EnergySpace> energySpaceMap = new HashMap<>();
    Map<Coordinates, Gear> gearMap = new HashMap<>();
    Map<Coordinates, Laser> laserMap = new HashMap<>();
    Map<Coordinates, Pit> pitMap = new HashMap<>();
    Map<Coordinates, PushPanel> pushPanelMap = new HashMap<>();
    Map<Coordinates, StartingPoint> startingPointMap = new HashMap<>();
    Map<Coordinates, Wall> wallMap = new HashMap<>();


    public Boards getBoard() {
        return board;
    }

    public Map<Coordinates, Antenna> getAntennaMap() {
        return antennaMap;
    }

    public Map<Coordinates, ConveyorBelt> getConveyorBeltMap() {
        return conveyorBeltMap;
    }

    public Map<Coordinates, EnergySpace> getEnergySpaceMap() {
        return energySpaceMap;
    }

    public Map<Coordinates, Gear> getGearMap() {
        return gearMap;
    }

    public Map<Coordinates, Laser> getLaserMap() {
        return laserMap;
    }

    public Map<Coordinates, Pit> getPitMap() {
        return pitMap;
    }

    public Map<Coordinates, PushPanel> getPushPanelMap() {
        return pushPanelMap;
    }

    public Map<Coordinates, StartingPoint> getStartingPointMap() {
        return startingPointMap;
    }

    public Map<Coordinates, Wall> getWallMap() {
        return wallMap;
    }

    public BoardJSONCreator.MapType getMapType() {
        return mapType;
    }

    public String getName() {
        return name;
    }
}
