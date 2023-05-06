package de.lmu.sep.sephphh.client.viewModel.mainStage.board;

import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.map.wrapper.Field;

import java.util.ArrayList;
import java.util.List;


/**
 * @author Sara Rucksuhl, Luise Donat
 */
public class BoardBuilderAI {

    private final TileFactoryAI tileFactory;
    static List<Coordinates> fieldsThatAreNull = new ArrayList<>();


    public BoardBuilderAI(List<List<List<Field>>> gameBoardList) {
        int tilesCountX = gameBoardList.size();
        int tilesCountY = gameBoardList.get(0).size();
        tileFactory = new TileFactoryAI(tilesCountX, tilesCountY);

        for (int x = 0; x < tilesCountX; x++) {
            List<List<Field>> column = gameBoardList.get(x);
            for (int y = 0; y < tilesCountY; y++) {
                List<Field> cell = column.get(y);
                addCellToBoard(cell, x, y);
            }
        }
    }

    private void addCellToBoard(List<Field> cell, int x, int y) {
        if (cell.get(0) == null) {
            fieldsThatAreNull.add(new Coordinates(x, y));
            return;
        }
        for (Field field : cell) {
            switch (field.getType()) {
                case StartPoint -> tileFactory.new StartingPoint(x, y);
                case ConveyorBelt -> tileFactory.new ConveyorBelt(field.getSpeed(), field.getOrientations(), x, y);
                case EnergySpace -> tileFactory.new EnergySpace(x, y);
                case Laser -> tileFactory.new StartLaser(field.getOrientations(), field.getCount(), x, y, true);
                case PushPanel -> tileFactory.new PushPanel((field.getRegisters()), field.getOrientations().get(0));
                case Gear -> tileFactory.new Gear(field.getOrientations().get(0), x, y);
                case Wall -> tileFactory.new Wall(field.getOrientations(), x, y);
                case Pit -> tileFactory.new Pit(x, y);
                case Antenna -> tileFactory.new Antenna(field.getOrientations().get(0), new Coordinates(x, y));
                case CheckPoint -> tileFactory.new Checkpoint(field.getCount(), x, y);
                case RestartPoint -> tileFactory.new RestartPoint(field.getOrientations().get(0));
                case Empty -> {
                }
            }
        }
    }

    public static List<Coordinates> getFieldsThatAreNull() {
        return fieldsThatAreNull;
    }
}

