package de.lmu.sep.sephphh.client.viewModel.mainStage.board;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.model.GlobalOptions;
import de.lmu.sep.sephphh.client.model.Player;
import de.lmu.sep.sephphh.client.viewModel.SoundFactory;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.Orientation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.CacheHint;
import javafx.scene.Group;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;
import javafx.util.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URL;
import java.util.*;


/**
 * ViewModel for the Board View
 *
 * @author Oliver Kühle, Mario Sögtrop
 */
public class BoardController implements Initializable {

    @FXML
    private Group boardContainer;
    @FXML
    private GridPane boardBase;
    private final Database database = Database.getInstance();
    private BoardRenderer boardRenderer;
    private TileFactory tileFactory;
    private int explosionCounter;
    private LinkedList<ImageView> explosionList;
    private final Map<Integer, ImageView> robots = new HashMap<>();
    private static final Logger LOGGER = LogManager.getLogger(BoardController.class);


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        addListeners();
        explosionList = new LinkedList<>();
    }

    private void addListeners() {
        // Once the client receives the list of all board fields, it gets rendered and displayed.
        database.gameBoardProperty().addListener((observableValue, old, gameBoard) -> {
            boardRenderer = new BoardRenderer(boardBase, gameBoard);
            tileFactory = boardRenderer.getTileFactory();
            tileFactory.explosionCoordinatesProperty().addListener(((observable, oldValue, currentExplosionCoordinate) -> {
                if (currentExplosionCoordinate != null) renderExplosion(currentExplosionCoordinate);
            }));
            addListenersThatReactToPlayerMovement();
        });

        database.currentAnimationProperty().addListener((observable, oldValue, currentAnimation) -> boardRenderer.playAnimations(currentAnimation, database.getCurrentTurn()));

        // Spawns checkpoints and adds listener that moves them each time their coordinates property gets set
        database.checkpointsProperty().addListener((ListChangeListener<TileFactory.Checkpoint>) change -> {
            while (change.next()) {
                if (change.wasAdded()) change.getAddedSubList().forEach(checkpoint -> {
                    boardContainer.getChildren().add(checkpoint);
                    checkpoint.setX(boardBase.getPadding().getLeft());
                    checkpoint.setY(boardBase.getPadding().getTop());

                    checkpoint.coordinates.addListener((observable, oldValue, newPosition) -> {
                        if (newPosition == null) return;
                        Timeline checkPointMovement = new Timeline();
                        KeyValue keyValueX = new KeyValue(checkpoint.xProperty(), newPosition.getXAxis() * 49 + boardBase.getPadding().getLeft(), Interpolator.EASE_BOTH);
                        KeyValue keyValueY = new KeyValue(checkpoint.yProperty(), newPosition.getYAxis() * 49 + boardBase.getPadding().getTop(), Interpolator.EASE_BOTH);
                        KeyFrame keyFrameX = new KeyFrame(Duration.seconds(0.75), keyValueX);
                        KeyFrame keyFrameY = new KeyFrame(Duration.seconds(0.75), keyValueY);
                        checkPointMovement.getKeyFrames().addAll(keyFrameX, keyFrameY);
                        checkPointMovement.play();
                    });

                    Timeline addCheckpointToBoardMovement = new Timeline();
                    KeyValue keyValueX = new KeyValue(checkpoint.xProperty(), checkpoint.coordinates.get().getXAxis() * 49 + boardBase.getPadding().getLeft(), Interpolator.EASE_BOTH);
                    KeyValue keyValueY = new KeyValue(checkpoint.yProperty(), checkpoint.coordinates.get().getYAxis() * 49 + boardBase.getPadding().getTop(), Interpolator.EASE_BOTH);
                    KeyFrame keyFrameX = new KeyFrame(Duration.seconds(1), keyValueX);
                    KeyFrame keyFrameY = new KeyFrame(Duration.seconds(1), keyValueY);
                    addCheckpointToBoardMovement.getKeyFrames().addAll(keyFrameX, keyFrameY);
                    addCheckpointToBoardMovement.play();


                });
            }
        });

        database.availableDamageCardsProperty().addListener(((observable, oldValue, availableDamageCards) -> {
            StringBuilder availableCards = new StringBuilder();
            for (Card card : availableDamageCards) {
                availableCards.append(card.name()).append(", ");
            }
            LOGGER.debug(availableCards);
            if (!availableDamageCards.isEmpty()) {
                createPickDamagePopOver(availableDamageCards);
            }
        }));
    }

    private void createPickDamagePopOver(ObservableList<Card> availableDamageCards) {
        PickDamagePopOver damageSelection = new PickDamagePopOver(availableDamageCards, database.getDamageCardAmountToChoose());
        double xCoordinatePopOver = database.getMyPlayer().getRobotCoordinates().getXAxis() * 49 + boardBase.getPadding().getLeft() - 25;
        double yCoordinatePopOver = database.getMyPlayer().getRobotCoordinates().getYAxis() * 49 + boardBase.getPadding().getTop() - 25;
        LOGGER.debug("Setting PickDamage-PopOver on (" + xCoordinatePopOver + ", " + yCoordinatePopOver + ")");
        damageSelection.show(boardContainer.getParent().getParent().lookup("#phoneBody"));
    }

    /**
     * Reacts on received 'Movement' and 'PlayerTurning' messages and moves the robot image accordingly.
     * Also plays sound on certain events
     */
    private void addListenersThatReactToPlayerMovement() {
        database.getPlayerList().forEach(player -> {
            player.robotCoordinatesProperty().addListener((robotCoords, oldPosition, newPosition) -> movePlayer(player.getId(), newPosition));

            player.robotOrientationProperty().addListener((robotOrientation, oldOrientation, newOrientation) -> {
                if (oldOrientation == null) robots.get(player.getId()).setRotate(newOrientation.ordinal() * 90);
                else rotatePlayer(player.getId(), newOrientation);
            });

            player.reachedCheckpointsProperty().addListener((observable, oldValue, newValue) -> SoundFactory.playAudio("checkpoint"));

            player.energyAmountProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue.intValue() > oldValue.intValue()) SoundFactory.playAudio("energy_cube");
            });

            player.isRebootingProperty().addListener((observable, oldValue, isRebooting) -> {
                if (isRebooting) SoundFactory.playAudio("restart");
            });
        });
    }

    /**
     * Creates a imageView of the player's robot and adds it to the boardContainer(=Group).
     *
     * @param clientId id of player whose roboter should spawn
     */
    private void spawnPlayer(int clientId) {
        Player player = database.getPlayerById(clientId);
        ImageView robotFigureImage = new ImageView(new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/robots/robot" + player.getRobotFigure() + ".png")).toString()));
        robotFigureImage.setCache(true);
        robotFigureImage.setCacheHint(CacheHint.ROTATE);
        robotFigureImage.setPreserveRatio(true);
        robotFigureImage.setFitWidth(98);
        robotFigureImage.setEffect(new DropShadow());
        robotFigureImage.scaleYProperty().bind(robotFigureImage.scaleXProperty());
        robotFigureImage.setPickOnBounds(false);

        Tooltip tooltip = new Tooltip();
        if (player.equals(database.getMyPlayer())) tooltip.setText(GlobalOptions.getInstance().isAi() ? "You (AI)" : "You");
        else tooltip.textProperty().bind(player.nameProperty());
        tooltip.setFont(new Font(14));
        tooltip.setShowDelay(Duration.millis(120));
        Tooltip.install(robotFigureImage, tooltip);

        robots.put(clientId, robotFigureImage);
        player.setRobotOrientation(boardRenderer.getAntennaOrientation());

        SoundFactory.playAudio("choose_startpoint");
        boardContainer.getChildren().add(robotFigureImage);
        robotFigureImage.setX(boardBase.getPadding().getLeft() - 25);
        robotFigureImage.setY(boardBase.getPadding().getTop() - 25);
        TileFactory.startingPoints.stream().filter(startingPoint -> (new Coordinates(startingPoint.getCoordinates().getXAxis(), startingPoint.getCoordinates().getYAxis()).equals(player.getRobotCoordinates()))).findFirst().ifPresent(TileFactory.StartingPoint::disableStartingPoint);
    }

    /**
     * Places players robot on the destination coordinates.
     * If the robot does not yet exist, it first ist created and then moved.
     *
     * @param clientId    id of player whose robot should move
     * @param coordinates new position on game board
     */
    private void movePlayer(int clientId, Coordinates coordinates) {
        if (coordinates == null) {
            return;
        }

        Duration timelineDuration = Duration.seconds(0.75);

        if (robots.get(clientId) == null) {
            spawnPlayer(clientId);
            timelineDuration = Duration.seconds(1);

        }
        ImageView robot = robots.get(clientId);

        double newX = coordinates.getXAxis() * 49 + boardBase.getPadding().getLeft() - 25;
        double newY = coordinates.getYAxis() * 49 + boardBase.getPadding().getTop() - 25;

        Timeline robotMovement = new Timeline();
        KeyValue keyValueX = new KeyValue(robot.xProperty(), newX, Interpolator.EASE_BOTH);
        KeyValue keyValueY = new KeyValue(robot.yProperty(), newY, Interpolator.EASE_BOTH);
        KeyFrame keyFrameX = new KeyFrame(timelineDuration, keyValueX);
        KeyFrame keyFrameY = new KeyFrame(timelineDuration, keyValueY);
        robotMovement.getKeyFrames().addAll(keyFrameX, keyFrameY);
        SoundFactory.playAudio("robot_moving_v2");
        robotMovement.play();
    }

    /**
     * Rotates the robot on the game board.
     *
     * @param clientId       id of player whose robot should rotate
     * @param newOrientation new orientation
     */
    private void rotatePlayer(int clientId, Orientation newOrientation) {
        if (newOrientation == null) return;
        ImageView robot = robots.get(clientId);

        Orientation currentOrientation = Orientation.values()[Math.floorMod((int) (robot.getRotate() / 90), 4)];
        double endValue = 0;
        if (Orientation.getRight(currentOrientation) == newOrientation) endValue = 90;
        else if (Orientation.getLeft(currentOrientation) == newOrientation) endValue = -90;
        else if (Orientation.getOpposite(currentOrientation) == newOrientation) endValue = 180;

        Timeline robotRotation = new Timeline();
        KeyValue keyValue = new KeyValue(robot.rotateProperty(), robot.getRotate() + endValue, Interpolator.EASE_BOTH);
        KeyFrame keyFrame = new KeyFrame(Duration.seconds(0.75), keyValue);
        robotRotation.getKeyFrames().add(keyFrame);
        robotRotation.setOnFinished(event -> robot.setRotate(newOrientation.ordinal() * 90));
        SoundFactory.playAudio("robot_turning_v2");
        robotRotation.play();
    }

    /**
     * Renders an explosion over the robot image. Has an explosionCounter which clears the board of the remaining invisible explosions when reaching 10.
     *
     * @param explosionCoordinates Coordinates of the explosions on the board (not the absolute pixel coordinations)
     * @author Mario Sögtrop
     */
    private void renderExplosion(Coordinates explosionCoordinates) {
        if (explosionCounter >= 9) {
            boardContainer.getChildren().removeAll(explosionList);
            explosionList.clear();
            explosionCounter = 0;
            LOGGER.debug("Clearing explosionList...");
        }
        ImageView explosion = new ImageView(new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/boards/singleTileGifs/Explosion.gif")).toString()));
        explosion.setX(explosionCoordinates.getXAxis() * 49 + boardBase.getPadding().getLeft());
        explosion.setY(explosionCoordinates.getYAxis() * 49 + boardBase.getPadding().getTop());
        SoundFactory.playAudio("explosion");
        boardContainer.getChildren().add(explosion);
        explosionList.add(explosion);
        explosionCounter++;
    }

}
