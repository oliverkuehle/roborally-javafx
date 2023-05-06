package de.lmu.sep.sephphh.client.viewModel.mainStage.board;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.model.GlobalOptions;
import de.lmu.sep.sephphh.client.communication.MessageSender;
import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.Orientation;
import javafx.animation.ScaleTransition;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.scene.Cursor;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

/**
 * Contains all different tiles to create for the board
 * @author Mario Sögtrop, Oliver Kühle
 */
public class TileFactoryAI {

    private final Database database = Database.getInstance();
    private final MessageSender messageSender = MessageSender.getInstance();
    private static ArrayList<Orientation>[][] blockingWalls = null; // 0 == no wall, 1 == horizontal wall, 2 = vertical wall, 3 = horizontal and vertical wall
    private final LinkedList<StartLaser> startLasers = new LinkedList<>();
    private final SimpleObjectProperty<Coordinates> explosionCoordinates;
    private static Orientation antennaOrientation;
    private Coordinates antennaCoordinates;
    private static Coordinates antennaPosition;
    public static final ArrayList<StartingPoint> startingPoints = new ArrayList<>();
    private static final ArrayList<checkpointCoordAndCount> checkpoints = new ArrayList<>();
    private static final ArrayList<Coordinates> pits = new ArrayList<>();
    private static final ArrayList<gearAndOrientation> gears = new ArrayList<>();
    private static final ArrayList<beltsCoordsSpeedOrientations> conveyorBelts = new ArrayList<>();

    public static class checkpointCoordAndCount {
        Coordinates position;
        int count;

        public checkpointCoordAndCount(Coordinates position, int count) {
            this.position = position;
            this.count = count;
        }

        public Coordinates getPosition() {
            return position;
        }

        public int getCount() {
            return count;
        }
    }

    public static class gearAndOrientation {
        Coordinates position;
        Orientation rotation;

        public gearAndOrientation(Coordinates position, Orientation rotation) {
            this.position = position;
            this.rotation = rotation;
        }

        public Coordinates getPosition() {
            return position;
        }

        public Orientation getRotation() {
            return rotation;
        }
    }

    public static class beltsCoordsSpeedOrientations {
        Coordinates position;
        List<Orientation> orientations;
        int speed;

        public beltsCoordsSpeedOrientations(Coordinates position, List<Orientation> orientations, int speed) {
            this.position = position;
            this.orientations = orientations;
            this.speed = speed;
        }

        public Coordinates getPosition() {
            return position;
        }

        public List<Orientation> getOrientations() {
            return orientations;
        }

        public int getSpeed() {
            return speed;
        }
    }

    public TileFactoryAI(int tilesCountX, int tilesCountY) {
        blockingWalls = new ArrayList[tilesCountX][tilesCountY];
        explosionCoordinates = new SimpleObjectProperty<>();
    }

    /**
     * Either loads an image or a gif if it exists. Frames are either 10x 75 ms or 5x 150 ms
     *
     * @param imageName Name of the loaded tile
     * @param isGif loads png if false, used when loading board
     * @return an Image object either containing a gif or png
     * @author Mario Sögtrop, Oliver Kühle
     */
    public Image loadImage(String imageName, boolean isGif) {
        String gifPath = "/de/lmu/sep/sephphh/client/assets/boards/singleTileGifs/";
        String imgPath = "/de/lmu/sep/sephphh/client/assets/boards/singleTiles/";
        URL gifURL = getClass().getResource(gifPath + imageName + ".gif");
        if (isGif && gifURL != null) {
            return new Image(Objects.requireNonNull(gifURL).toString());
        } else {
            return new Image(Objects.requireNonNull(getClass().getResource(imgPath + imageName + ".png")).toString());
        }
    }


    public class Floor extends ImageView {
        public Floor() {
            setImage(loadImage("Floor", false));
        }
    }

    /**
     * ImageView with a image of the starting point.
     * Has a pulse animation which plays when it's the client's turn and the client has not selected a starting point yet.
     * Animation gets removed once a staring point has been selecting by a valid mouse click.
     *
     * @author Oliver Kühle
     */
    public class StartingPoint extends ImageView {
        Coordinates coordinates;
        private final ChangeListener<Boolean> animationTrigger;
        private final ScaleTransition animation;

        public StartingPoint(int x, int y) {
            coordinates = new Coordinates(x, y);
            startingPoints.add(this);
            setImage(loadImage("StartingPoint", false));
            scaleYProperty().bind(scaleXProperty());

            database.getMyPlayer().robotCoordinatesProperty().addListener(this::listenForWhenStartingPointIsSelected);

            animationTrigger = (observableValue, wasMyTurn, isMyTurn) -> {
                if (isMyTurn) startAnimation();
                else stopAnimation();
            };
            database.getMyPlayer().isMyTurnProperty().addListener(animationTrigger);

            animation = new ScaleTransition(Duration.millis(800), this);
            animation.setFromX(1.0);
            animation.setToX(1.2);
            animation.setAutoReverse(true);
            animation.setCycleCount(2);
            animation.setOnFinished(actionEvent -> animation.play());
        }

        /**
         * Plays the pulsing animation if it is the player's turn to select where to set the robot
         */
        private void startAnimation() {
            setOnMouseClicked(mouseEvent -> messageSender.sendSetStartingPoint(coordinates.getXAxis(), coordinates.getYAxis()));
            setOnMouseEntered(mouseEvent -> setCursor(Cursor.HAND));
            setOnMouseExited(mouseEvent -> setCursor(Cursor.DEFAULT)
            );
            animation.play();
        }

        private void stopAnimation() {
            setCursor(null);
            setOnMouseClicked(null);
            setOnMouseEntered(null);
            setOnMouseExited(null);
            animation.setOnFinished(null);
        }

        /**
         * Once a starting point has been selected, all starting points are disabled (animation & mouse events removed)
         */
        public void disableStartingPoint() {
            stopAnimation();
            database.getMyPlayer().isMyTurnProperty().removeListener(animationTrigger);
            database.getMyPlayer().robotCoordinatesProperty().removeListener(this::listenForWhenStartingPointIsSelected);
        }

        private void listenForWhenStartingPointIsSelected(ObservableValue<? extends Coordinates> observableValue, Coordinates nothing, Coordinates startingPos) {
            disableStartingPoint();
        }

        public Coordinates getCoordinates() {
            return coordinates;
        }
    }

    public class Antenna extends ImageView {
        public Antenna(Orientation orientation, Coordinates coordinates) {
            antennaCoordinates = coordinates;
            setImage(loadImage("Antenna", false));
            setEffect(new DropShadow());
            setRotate(orientation.ordinal() * 90);

            antennaOrientation = orientation;
            antennaPosition = coordinates;
        }
    }

    public class Checkpoint extends ImageView {
        int count;
        ObjectProperty<Coordinates> coordinates = new SimpleObjectProperty<>();

        public Checkpoint(int count, int x, int y) {
            setImage(loadImage("Checkpoint" + count, false));
            opacityProperty().bind(GlobalOptions.getInstance().checkpointOpacityScaleProperty());
            checkpoints.add(new checkpointCoordAndCount(new Coordinates(x, y), count));
            this.count = count;
            coordinates.set(new Coordinates(x, y));
        }

        /**
         * Sets a new image for the checkpoint when the player has reached it
         * @author Mario Sögtrop
         */
        public void setCheckpointDone() {
            setImage(loadImage("Checkpoint" + count + "Done", false));
        }

        public void setCoordinates(Coordinates coordinates) {
            this.coordinates.set(coordinates);
        }

        public int getCount() {
            return count;
        }
    }

    public class ConveyorBelt extends ImageView {
        int speed;
        List<Orientation> orientations;

        public ConveyorBelt(int speed, List<Orientation> orientations, int x, int y) {
            this.speed = speed;
            this.orientations = orientations;
            conveyorBelts.add(new beltsCoordsSpeedOrientations(new Coordinates(x, y), orientations, speed));
            renderConveyorBelt(false);
        }

        /**
         * Sets the correct image and rotation of all ConveyorBelts
         * @param isGif loads a png if false, for the initial loading of the map
         * @author Oliver Kühle
         */
        public void renderConveyorBelt(boolean isGif) {
            String type;
            Orientation outputSide = orientations.get(0);
            Orientation firstInputSide = orientations.get(1);
            Orientation oppositeOfOutputSide = Orientation.getOpposite(outputSide);
            Orientation secondInputSide = orientations.size() == 3 ? orientations.get(2) : null;

            if (secondInputSide == null) type = oppositeOfOutputSide == firstInputSide ? "Straight" : "Curved";
            else
                type = oppositeOfOutputSide == firstInputSide || oppositeOfOutputSide == secondInputSide ? "TripleOutsideExit" : "TripleMidExit";

            if (firstInputSide.equals(Orientation.getRight(outputSide))
                    || secondInputSide != null && secondInputSide.equals(Orientation.getRight(outputSide))) {
                type += "Mirrored";
            }
            setImage(loadImage("ConveyorBelt" + speed + type, isGif));
            setRotate(outputSide.ordinal() * 90);
        }

        public int getSpeed() {
            return speed;
        }

        public List<Orientation> getOrientations() {
            return orientations;
        }
    }

    /**
     * All Lasers begin with a StartLaser
     * @author Mario Sögtrop
     */
    public class StartLaser extends ImageView implements Laser {

        Coordinates coordinates;
        int x;
        int y;
        int count;
        Orientation direction;
        boolean isWallLaser; //false if playerLaser
        private final LinkedList<Laser> laserPathList;

        /**
         * @param orientations always has only one element, the direction in which the laser is shooting
         * @param count strength of the laser (1,2 or 3)
         * @param x x-Coordinate
         * @param y y-Coordinate
         * @param isWallLaser true if mounted on wall, false if laser is shot by a robot
         */
        public StartLaser(List<Orientation> orientations, int count, int x, int y, boolean isWallLaser) {
            coordinates = new Coordinates(x, y);
            this.x = x;
            this.y = y;
            this.count = count;
            direction = orientations.get(0);
            startLasers.add(this);
            laserPathList = new LinkedList<>();
            laserPathList.add(this);
            this.isWallLaser = isWallLaser;
        }

        /**
         * checks the laser path and sets an explosion if a robot is targeted or interrupts when shooting against an antenna
         * @param isGif loads png if false, used for initial start of board
         * @author Mario Sögtrop
         */
        public void renderLasers(boolean isGif) {
            LinkedList<Coordinates> allTargetableRobotCoordinates = new LinkedList<>(database.getAllRobotCoordinates());
            //You cannot shoot yourself!
            if (!isWallLaser) {
                allTargetableRobotCoordinates.remove(coordinates);
            }
            for (Laser laser : laserPathList) {
                if (allTargetableRobotCoordinates.contains(laser.getCoordinates())) {
                    laser.renderExplosion();
                    break;
                } else if (laser.getCoordinates().equals(antennaCoordinates)) {
                    break;
                } else {
                    laser.renderLaser(isGif);
                }
            }
        }

        /**
         * Used when StartLaser is directly interrupted by a wall
         * @author Mario Sögtrop, Oliver Kühle
         */
        public void makeStartLaserShort() {
            setImage(loadImage(count + "LaserStartShort", false));
        }

        public LinkedList<Laser> getLaserPathList() {
            return laserPathList;
        }

        @Override
        public void renderLaser(boolean isGif) {
            setViewOrder(0);
            if (isWallLaser) {
                setImage(loadImage(count + "LaserStart", isGif));
            } else {
                setImage(loadImage("PlayerLaserStart", isGif));
            }
            setRotate(direction.ordinal() * 90);
        }

        @Override
        public void renderExplosion() {
            setExplosionCoordinates(coordinates.getCopy());
            setExplosionCoordinates(null);
        }

        @Override
        public Coordinates getCoordinates() {
            return coordinates;
        }
    }

    /**
     * Middle part of the laser
     * @author Mario Sögtrop
     */
    public class MidLaser extends ImageView implements Laser {
        Orientation orientation;
        int count;
        Coordinates coordinates;

        /**
         * @param orientation direction in which the laser shoots
         * @param count power of the laser (1,2,3)
         * @param x x-Coordinate
         * @param y y-Coordinate
         * @author Mario Sögtrop
         */
        public MidLaser(Orientation orientation, int count, int x, int y) {
            this.orientation = orientation;
            this.count = count;
            coordinates = new Coordinates(x, y);
        }

        @Override
        public void renderLaser(boolean isGif) {
            setImage(loadImage(count + "LaserMid", isGif));
            setRotate(orientation.ordinal() * 90);
        }

        @Override
        public Coordinates getCoordinates() {
            return coordinates;
        }

        @Override
        public void renderExplosion() {
            setExplosionCoordinates(coordinates.getCopy());
            setExplosionCoordinates(null);
        }
    }

    /**
     * End part of the laser, when it is blocked by a wall
     * @author Mario Sögtrop
     */
    public class EndLaser extends ImageView implements Laser {
        Orientation orientation;
        int count;
        Coordinates coordinates;

        /**
         * @param orientation direction in which the laser shoots
         * @param count power of the laser (1,2,3)
         * @param x x-Coordinate
         * @param y y-Coordinate
         * @author Mario Sögtrop
         */
        public EndLaser(Orientation orientation, int count, int x, int y) {
            this.orientation = orientation;
            this.count = count;
            coordinates = new Coordinates(x, y);
        }

        @Override
        public void renderLaser(boolean isGif) {
            setImage(loadImage(count + "LaserEnd", isGif));
            setRotate(orientation.ordinal() * 90);
        }

        @Override
        public Coordinates getCoordinates() {
            return coordinates;
        }

        @Override
        public void renderExplosion() {
            setExplosionCoordinates(coordinates.getCopy());
            setExplosionCoordinates(null);
        }
    }

    public class EnergySpace extends ImageView {
        Coordinates coordinates;
        boolean active = true;

        public EnergySpace(int x, int y) {
            setImage(loadImage("EnergySpaceGreen", false));
            coordinates = new Coordinates(x, y);
        }

        public boolean isActive() {
            return active;
        }

        /**
         * Sets the image corresponding to if there is still energy left on the space
         * @param active true if there is still energy on the field, false if the energy is already taken
         * @author Mario Sögtrop
         */
        public void setActive(boolean active) {
            this.active = active;
            if (active) {
                setImage(loadImage("EnergySpaceGreen", false));
            } else {
                setImage(loadImage("EnergySpaceRed", false));
            }
        }

        public Coordinates getCoordinates() {
            return coordinates;
        }
    }

    /**
     * Pushes the player in the direction specified
     */
    public class PushPanel extends ImageView {
        private final List<Integer> registers;
        private final Orientation orientation;

        /**
         * @param registers List of the turns in which the PushPanel is activated. Allowed are (2,4) and (1,3,5)
         * @param orientation direction in which the player gets pushed
         * @author Mario Sögtrop
         */
        public PushPanel(List<Integer> registers, Orientation orientation) {
            this.registers = registers;
            this.orientation = orientation;
            renderPushPanel(false);
        }

        public void renderPushPanel(boolean isGif) {
            StringBuilder imageSuffix = new StringBuilder();
            for (int register : registers) imageSuffix.append(register);
            setImage(loadImage("PushPanel" + imageSuffix, isGif));
            setRotate(orientation.ordinal() * 90);
        }
    }

    public class Pit extends ImageView {
        public Pit(int x, int y) {
            setImage(loadImage("Pit", false));
            pits.add(new Coordinates(x, y));
        }
    }

    /**
     * Turns the player clockwise or counterclockwise
     */
    public class Gear extends ImageView {
        private final String orientation;

        public Gear(Orientation orientation, int x, int y) {
            this.orientation = orientation.toString();
            gears.add(new gearAndOrientation(new Coordinates(x, y), orientation));
            renderGears(false);
        }

        public void renderGears(boolean isGif) {
            setImage(loadImage("Gear" + orientation, isGif));
        }
    }

    /**
     * Robots get set on this field when falling off the map or in a pit
     */
    public class RestartPoint extends ImageView {
        public RestartPoint(Orientation orientation) {
            setImage(loadImage("RestartPoint", false));
            setRotate(orientation.ordinal() * 90);
        }
    }

    public class Wall extends ImageView {
        public Wall(List<Orientation> orientation, int x, int y) {
            setImage(loadImage(orientation.size() == 1 ? "WallSingle" : "WallCorner", false));
            setRotate(orientation.get(0).ordinal() * 90);

            if (blockingWalls[x][y] == null) {
                blockingWalls[x][y] = new ArrayList<>(orientation);
            } else blockingWalls[x][y].addAll(orientation);
        }
    }


    // GETTER:
    public static ArrayList<Orientation>[][] getBlockingWalls() {
        return blockingWalls;
    }

    public LinkedList<StartLaser> getLasers() {
        return startLasers;
    }

    public static Orientation getAntennaOrientation() {
        return antennaOrientation;
    }

    public static Coordinates getAntennaPosition() {
        return antennaPosition;
    }

    public static ArrayList<Coordinates> getStartingPoints() {
        ArrayList<Coordinates> startingPointsAsCoordinates = new ArrayList<>();
        startingPoints.forEach(startingPoint -> startingPointsAsCoordinates.add(startingPoint.coordinates));
        return startingPointsAsCoordinates;
    }

    public static ArrayList<checkpointCoordAndCount> getCheckpoints() {
        return checkpoints;
    }

    public SimpleObjectProperty<Coordinates> explosionCoordinatesProperty() {
        return explosionCoordinates;
    }

    public static ArrayList<Coordinates> getPits() {
        return pits;
    }


    public void setExplosionCoordinates(Coordinates explosionCoordinates) {
        this.explosionCoordinates.set(explosionCoordinates);
    }

    public static ArrayList<gearAndOrientation> getGears() {
        return gears;
    }

    public static ArrayList<beltsCoordsSpeedOrientations> getConveyorBelts() {
        return conveyorBelts;
    }
}

