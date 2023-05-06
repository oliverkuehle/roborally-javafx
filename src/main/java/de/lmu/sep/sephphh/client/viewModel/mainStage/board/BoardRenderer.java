package de.lmu.sep.sephphh.client.viewModel.mainStage.board;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.model.Player;
import de.lmu.sep.sephphh.client.viewModel.SoundFactory;
import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.Orientation;
import de.lmu.sep.sephphh.shared.communication.AnimationType;
import de.lmu.sep.sephphh.shared.map.wrapper.Field;
import javafx.collections.ObservableList;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;


/**
 * Analyses the received lists containing the board elements and add them to the GUI
 *
 * @author Mario Sögtrop, Oliver Kühle, Tobi Stöckel
 */
public class BoardRenderer {

    private final TileFactory tileFactory;
    private final GridPane board;
    private final int tilesCountX;
    private final int tilesCountY;
    private final LinkedList<TileFactory.ConveyorBelt> blueConveyorBeltList;
    private final LinkedList<TileFactory.ConveyorBelt> greenConveyorBeltList;
    private final LinkedList<TileFactory.Gear> gearList;
    private final LinkedList<TileFactory.PushPanel> oddPushPanelList;
    private final LinkedList<TileFactory.PushPanel> evenPushPanelList;
    private final LinkedList<TileFactory.StartLaser> startLaserList;
    private final LinkedList<TileFactory.EnergySpace> energyspaceList;
    private final LinkedList<TileFactory.StartLaser> playerLaserList;
    private final Database database = Database.getInstance();
    private static final Logger LOGGER = LogManager.getLogger(BoardRenderer.class);


    /**
     * Traverses the gameBoardList, creates each element and adds it to the GUI
     *
     * @param board the GUI GridPane that displays the board
     * @param gameBoardList the list containing all board elements
     */
    public BoardRenderer(GridPane board, List<List<List<Field>>> gameBoardList) {
        blueConveyorBeltList = new LinkedList<>();
        greenConveyorBeltList = new LinkedList<>();
        gearList = new LinkedList<>();
        oddPushPanelList = new LinkedList<>();
        evenPushPanelList = new LinkedList<>();
        startLaserList = new LinkedList<>();
        energyspaceList = new LinkedList<>();
        playerLaserList = new LinkedList<>();

        this.board = board;
        tilesCountX = gameBoardList.size();
        tilesCountY = gameBoardList.get(0).size();
        tileFactory = new TileFactory(tilesCountX, tilesCountY);

        for (int x = 0; x < tilesCountX; x++) {
            List<List<Field>> column = gameBoardList.get(x);
            for (int y = 0; y < tilesCountY; y++) {
                List<Field> cell = column.get(y);
                addCellToBoard(cell, x, y);
            }
        }

        expandStartLasers(tileFactory.getLasers());
        for (TileFactory.StartLaser startLaser : startLaserList) {
            startLaser.renderLasers(false);
        }
    }

    private void addCellToBoard(List<Field> cell, int x, int y) {
        if (cell.get(0) == null) return;
        board.add(tileFactory.new Floor(), x, y);
        for (Field field : cell) {
            ImageView image = null;
            switch (field.getType()) {
                case StartPoint -> image = tileFactory.new StartingPoint(x, y);
                case ConveyorBelt -> {
                    image = tileFactory.new ConveyorBelt(field.getSpeed(), field.getOrientations());
                    if (field.getSpeed() == 2) {
                        blueConveyorBeltList.add((TileFactory.ConveyorBelt) image);
                    } else if (field.getSpeed() == 1) {
                        greenConveyorBeltList.add((TileFactory.ConveyorBelt) image);
                    } else {
                        LOGGER.error("Tried to add a Conveyor Belt with a speed other than 1 or 2.");
                    }
                }
                case EnergySpace -> {
                    image = tileFactory.new EnergySpace(x, y);
                    energyspaceList.add((TileFactory.EnergySpace) image);
                }
                case Laser -> {
                    image = tileFactory.new StartLaser(field.getOrientations(), field.getCount(), x, y, true);
                    startLaserList.add((TileFactory.StartLaser) image);
                }
                case PushPanel -> {
                    image = tileFactory.new PushPanel((field.getRegisters()), field.getOrientations().get(0));
                    if (field.getRegisters().contains(1)) {
                        oddPushPanelList.add((TileFactory.PushPanel) image);
                    } else if (field.getRegisters().contains(2)) {
                        evenPushPanelList.add((TileFactory.PushPanel) image);
                    }
                }
                case Gear -> {
                    image = tileFactory.new Gear(field.getOrientations().get(0).toString());
                    gearList.add((TileFactory.Gear) image);
                }
                case Wall -> image = tileFactory.new Wall(field.getOrientations(), x, y);
                case Pit -> image = tileFactory.new Pit();
                case Antenna -> image = tileFactory.new Antenna(field.getOrientations().get(0), x, y);
                case CheckPoint -> {
                    database.getCheckpoints().add(tileFactory.new Checkpoint(field.getCount(), x, y));
                    database.setNeededCheckpointsToWin(database.getCheckpoints().size());
                }
                case RestartPoint -> image = tileFactory.new RestartPoint(field.getOrientations().get(0));
                //Includes Empty
                default -> image = null;
            }
            if (image != null) board.add(image, x, y);
        }
    }

    private void expandStartLasers(LinkedList<TileFactory.StartLaser> startLaserList) {
        ArrayList<Orientation>[][] blockingWalls = tileFactory.getBlockingWalls();
        for (TileFactory.StartLaser startLaser : startLaserList) {
            int laserXCoordinate = startLaser.getCoordinates().getXAxis();
            int laserYCoordinate = startLaser.getCoordinates().getYAxis();
            if (blockingWalls[laserXCoordinate][laserYCoordinate] != null && blockingWalls[laserXCoordinate][laserYCoordinate].contains(startLaser.direction)) {
                startLaser.makeStartLaserShort();
                continue;
            }
            switch (startLaser.direction) {
                case top -> {
                    for (int i = laserYCoordinate - 1; i >= 0; i--) {
                        if (addLaserToBoard(startLaser, blockingWalls[laserXCoordinate][i], laserXCoordinate, i)) break;
                    }
                }
                case right -> {
                    for (int i = laserXCoordinate + 1; i < tilesCountX; i++) {
                        if (addLaserToBoard(startLaser, blockingWalls[i][laserYCoordinate], i, laserYCoordinate)) break;
                    }
                }
                case bottom -> {
                    for (int i = laserYCoordinate + 1; i < tilesCountY; i++) {
                        if (addLaserToBoard(startLaser, blockingWalls[laserXCoordinate][i], laserXCoordinate, i)) break;
                    }
                }
                case left -> {
                    for (int i = laserXCoordinate - 1; i >= 0; i--) {
                        if (addLaserToBoard(startLaser, blockingWalls[i][laserYCoordinate], i, laserYCoordinate)) break;
                    }
                }
            }
        }
    }

    /**
     * Adds a MidLaser or EndLaser to the board and adds it to a list in the corresponding startLaser
     * @param startLaser the startLaser which the added laser belongs to
     * @param wall contains all walls on this cell
     * @param x x-coordinate of the cell
     * @param y y-coordinate of the cell
     * @return true if the laser is done, false if it still continues
     * @author Mario Sögtrop
     */
    public boolean addLaserToBoard(TileFactory.StartLaser startLaser, ArrayList<Orientation> wall, int x, int y) {
        boolean isEndLaser = wall != null && wall.contains(startLaser.direction);
        boolean isLaserStoppedFromOppositeWall = wall != null && wall.contains(Orientation.getOpposite(startLaser.direction));
        if (!isLaserStoppedFromOppositeWall) {
            ImageView image;
            if (isEndLaser) {
                image = tileFactory.new EndLaser(startLaser.direction, startLaser.count, x, y);
            } else {
                image = tileFactory.new MidLaser(startLaser.direction, startLaser.count, x, y);
            }
            board.add(image, x, y);
            startLaser.getLaserPathList().add((Laser) image);
            return isEndLaser;
        } else {
            return true;
        }
    }

    public Orientation getAntennaOrientation() {
        return tileFactory.getAntennaOrientation();
    }

    /**
     * @param type type of animation. See {@link de.lmu.sep.sephphh.shared.communication.AnimationType} for all possibilities
     * @param turnCount number of turn, necessary for the PushPanels since these are only activated on the specified turns
     * @author Mario Sögtrop
     */
    public void playAnimations(AnimationType type, int turnCount) {
        if (type == null) return;
        switch (type) {
            case BlueConveyorBelt -> {
                for (TileFactory.ConveyorBelt conveyorBelt : blueConveyorBeltList) {
                    conveyorBelt.renderConveyorBelt(true);
                }
                SoundFactory.playAudio("blue_conveyor_belt_short");
            }
            case GreenConveyorBelt -> {
                for (TileFactory.ConveyorBelt conveyorBelt : greenConveyorBeltList) {
                    conveyorBelt.renderConveyorBelt(true);
                }
                SoundFactory.playAudio("green_conveyor_belt_short");
            }
            case PushPanel -> {
                if (turnCount % 2 == 0) {
                    for (TileFactory.PushPanel pushPanel : evenPushPanelList) {
                        pushPanel.renderPushPanel(true);
                    }
                } else {
                    for (TileFactory.PushPanel pushPanel : oddPushPanelList) {
                        pushPanel.renderPushPanel(true);
                    }
                }
            }
            case Gear -> {
                for (TileFactory.Gear gear : gearList) {
                    gear.renderGears(true);
                }
                SoundFactory.playAudio("gear");
            }
            case CheckPoint -> {
                for (TileFactory.Checkpoint checkpoint : database.getCheckpoints()) {
                    Player myPlayer = database.getMyPlayer();
                    if (myPlayer.getReachedCheckpoints() == checkpoint.count && myPlayer.getRobotCoordinates().getXAxis() == checkpoint.coordinates.get().getXAxis() && myPlayer.getRobotCoordinates().getYAxis() == checkpoint.coordinates.get().getYAxis()) {
                        checkpoint.setCheckpointDone();
                    }
                }
            }
            case PlayerShooting -> {
                removeOldLasers();
                playerLaserList.clear();
                for (Player player : database.getPlayerList()) {
                    if (!player.isRebootingProperty().get()) {
                        renderPlayerLaser(player);
                    }
                }
                expandStartLasers(playerLaserList);
                for (TileFactory.StartLaser startLaser : playerLaserList) {
                    startLaser.renderLasers(true);
                }
                SoundFactory.playAudio("laser_robot");
            }
            case WallShooting -> {
                SoundFactory.playAudio("laser_wall");
                for (TileFactory.StartLaser startLaser : startLaserList) {
                    startLaser.renderLasers(true);
                }
            }
            case EnergySpace -> {
                ObservableList<Player> playerList = database.getPlayerList();
                for (TileFactory.EnergySpace energySpace : energyspaceList) {
                    if (energySpace.isActive()) {
                        for (Player player : playerList) {
                            Coordinates playerCoordinates = new Coordinates(player.getRobotCoordinates().getXAxis(), player.getRobotCoordinates().getYAxis());
                            LOGGER.debug("Checking if player " + player.getId() + " is on an EnergySpace. player " + player.getId() + ": (" + playerCoordinates.getXAxis() + ", " + playerCoordinates.getYAxis() +
                                    "). EnergySpace: (" + energySpace.getCoordinates().getXAxis() + ", " + energySpace.getCoordinates().getYAxis() + ").");
                            if (energySpace.getCoordinates().equals(playerCoordinates)) {
                                LOGGER.info("Setting EnergySpace on (" + energySpace.getCoordinates().getXAxis() + ", " + energySpace.getCoordinates().getYAxis() + ") inactive...");
                                energySpace.setActive(false);
                            }
                        }
                    }
                }
            }
            default -> {
            }
        }
    }

    private void renderPlayerLaser(Player player) {
        int xCoordinate = player.getRobotCoordinates().getXAxis();
        int yCoordinate = player.getRobotCoordinates().getYAxis();
        TileFactory.StartLaser laserImage = tileFactory.new StartLaser(Collections.singletonList(player.robotOrientationProperty().get()), 1, xCoordinate, yCoordinate, false);
        board.add(laserImage, xCoordinate, yCoordinate);
        playerLaserList.add(laserImage);
        if (player.isRearLaserActive()) {
            TileFactory.StartLaser rearLaserImage = tileFactory.new StartLaser(Collections.singletonList(Orientation.getOpposite(player.robotOrientationProperty().get())), 1, xCoordinate, yCoordinate, false);
            board.add(rearLaserImage, xCoordinate, yCoordinate);
            playerLaserList.add(rearLaserImage);
        }
    }

    private void removeOldLasers() {
        for (TileFactory.StartLaser playerLaser : playerLaserList) {
            board.getChildren().removeAll(playerLaser.getLaserPathList());
        }
    }

    public TileFactory getTileFactory() {
        return tileFactory;
    }
}
