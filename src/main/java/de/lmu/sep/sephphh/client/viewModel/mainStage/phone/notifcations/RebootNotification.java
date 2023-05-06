package de.lmu.sep.sephphh.client.viewModel.mainStage.phone.notifcations;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.communication.MessageSender;
import de.lmu.sep.sephphh.shared.Orientation;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Cursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;

import java.net.URL;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;


/**
 * ViewModel for reboot notifications
 *
 * @author Oliver Kühle
 */
public class RebootNotification implements Initializable {

    @FXML private GridPane rebootNotification;
    @FXML private ImageView top;
    @FXML private ImageView right;
    @FXML private ImageView bottom;
    @FXML private ImageView left;
    private GridPane phoneDisplay;
    private final Database database = Database.getInstance();
    private final MessageSender messageSender = MessageSender.getInstance();
    private final Duration SLIDE_IN_AND_OUT_DURATION = Duration.millis(500);
    private final Duration DISPLAY_DURATION = Duration.INDEFINITE;
    private final Duration DELAY_BEFORE_REMOVAL_BY_MOUSE_CLICK = Duration.millis(400);
    private final Duration DELAY_BEFORE_REMOVAL_BECAUSE_TIME_UP = Duration.millis(1);
    private Timeline slideInAnimation;
    private final PauseTransition displayTime = new PauseTransition(DISPLAY_DURATION);
    private Timeline slideOutAnimation;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupRobotImages();
    }

    private void setupRobotImages() {
        final int robotFigure = database.getMyPlayer().getRobotFigure();
        final List<ImageView> images = List.of(top, right, bottom, left);
        images.forEach(imageView -> {
            imageView.setImage(new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/robots/robotImagesForReboot/robot" + robotFigure + ".png")).toString()));
            imageView.setOnMouseClicked(event -> messageSender.sendRebootDirection(Orientation.values()[images.indexOf(imageView)]));
            imageView.setCursor(Cursor.HAND);
            imageView.scaleYProperty().bind(imageView.scaleXProperty());
            imageView.hoverProperty().addListener((observable, oldValue, isHovering) -> imageView.setScaleX(isHovering ? 1.2 : 1));
        });
    }

    public void createNotification(GridPane phoneDisplay) {
        this.phoneDisplay = phoneDisplay;
        createAnimation();
        rebootNotification.setViewOrder((NotificationsViewOrder.REBOOT.ordinal() * -1) - 10);
    }

    private void createAnimation() {
        slideOutAnimation = new Timeline(
                new KeyFrame(SLIDE_IN_AND_OUT_DURATION,
                        new KeyValue(rebootNotification.translateYProperty(), -1 * (rebootNotification.getPrefHeight() + phoneDisplay.getRowConstraints().get(0).getPrefHeight()), Interpolator.EASE_BOTH)
                )
        );
        slideOutAnimation.setOnFinished(event -> phoneDisplay.getChildren().remove(rebootNotification));

        displayTime.setOnFinished(event -> slideOutAnimation.play());

        slideInAnimation = new Timeline(
                new KeyFrame(SLIDE_IN_AND_OUT_DURATION,
                        new KeyValue(rebootNotification.translateYProperty(), 0, Interpolator.EASE_BOTH)
                )
        );
        slideInAnimation.setOnFinished(actionEvent -> displayTime.play());

        rebootNotification.setOnMouseClicked(event -> {
            if (displayTime.getStatus().equals(Animation.Status.RUNNING)) {
                displayTime.stop();
                displayTime.setDuration(DELAY_BEFORE_REMOVAL_BY_MOUSE_CLICK);
                displayTime.play();
                displayTime.setDuration(DISPLAY_DURATION);
            }
        });

        database.gamePhaseProperty().addListener((observableValue, previous, gamePhase) -> {
            if (gamePhase.equals(Database.GamePhase.ProgrammingPhase) && displayTime.getStatus().equals(javafx.animation.Animation.Status.RUNNING)) {
                displayTime.stop();
                displayTime.setDuration(DELAY_BEFORE_REMOVAL_BECAUSE_TIME_UP);
                displayTime.play();
                displayTime.setDuration(DISPLAY_DURATION);
            }
        });
    }

    public void displayNotification() {
        phoneDisplay.add(rebootNotification, 0, 1, 4, 1);
        rebootNotification.setTranslateY(-1 * (rebootNotification.getPrefHeight() + phoneDisplay.getRowConstraints().get(0).getPrefHeight()));
        slideInAnimation.play();
    }

}
