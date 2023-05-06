package de.lmu.sep.sephphh.server.gamelogic.board;

import de.lmu.sep.sephphh.shared.Boards;
import de.lmu.sep.sephphh.shared.Orientation;
import de.lmu.sep.sephphh.shared.boardelements.*;
import de.lmu.sep.sephphh.shared.map.wrapper.Field;

public class TransformField {
    /**
     * convert a field into a BoardElement
     */
    protected static BoardElement transformField(Field field) {
        Boards boards = transform(field.getIsOnBoard());
        switch (field.getType()) {
            case Empty -> {
                return new Empty(
                        boards
                );
            }
            case StartPoint -> {
                return new StartingPoint(
                        boards
                );
            }
            case ConveyorBelt -> {
                return new ConveyorBelt(
                        field.getOrientations(),
                        field.getSpeed(),
                        boards
                );
            }
            case PushPanel -> {
                return new PushPanel(
                        field.getRegisters(),
                        field.getOrientations().get(0),
                        boards
                );
            }
            case Gear -> {
                return new Gear(
                        field.getOrientations().get(0).equals(Orientation.clockwise),
                        boards
                );
            }
            case Pit -> {
                return new Pit(
                        boards
                );
            }
            case EnergySpace -> {
                return new EnergySpace(
                        field.getCount(),
                        boards
                );
            }
            case Wall -> {
                return new Wall(
                        field.getOrientations(),
                        boards
                );
            }
            case Laser -> {
                return new Laser(
                        field.getCount(),
                        field.getOrientations().get(0),
                        boards
                );
            }
            case Antenna -> {
                return new Antenna(
                        field.getOrientations().get(0),
                        boards
                );
            }
            case CheckPoint -> {
                return new CheckPoint(
                        field.getCount(),
                        boards
                );
            }
            case RestartPoint -> {
                return new RestartPoint(
                        field.getOrientations().get(0),
                        boards
                );
            }
        }
        return null;
    }

    /**
     * Convert between BoardNames in json to enums
     */
    private static Boards transform(String isOnBoard) {
        if (isOnBoard.length() == 1) {
            return Boards.valueOf("START_" + isOnBoard);
        } else {
            int number = Character.getNumericValue((isOnBoard.toCharArray())[0]);
            char letter = (isOnBoard.toCharArray())[1];
            switch (number) {
                case 1 -> {
                    return Boards.valueOf("ONE_" + letter);
                }
                case 2 -> {
                    return Boards.valueOf("TWO_" + letter);
                }
                case 3 -> {
                    return Boards.valueOf("THREE_" + letter);
                }
                case 4 -> {
                    return Boards.valueOf("FOUR_" + letter);
                }
                case 5 -> {
                    return Boards.valueOf("FIVE_" + letter);
                }
                case 6 -> {
                    return Boards.valueOf("SIX_" + letter);
                }
            }
        }
        return null;
    }
}
