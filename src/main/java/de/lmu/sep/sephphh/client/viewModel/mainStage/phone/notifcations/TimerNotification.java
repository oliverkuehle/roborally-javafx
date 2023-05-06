package de.lmu.sep.sephphh.client.viewModel.mainStage.phone.notifcations;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;

import java.util.Objects;

/**
 * ViewModel for timer notifications
 *
 * @author Oliver Kühle
 */
public class TimerNotification {

    @FXML
    private GridPane timerNotification;
    @FXML
    private Label message;
    @FXML
    private ImageView timeImage;
    private GridPane phoneDisplay;
    private final Duration SLIDE_IN_AND_OUT_DURATION = Duration.millis(500);
    private final Duration DISPLAY_DURATION = Duration.seconds(3);
    private final Duration DELAY_BEFORE_REMOVAL_BY_MOUSE_CLICK = Duration.millis(100);
    private Timeline slideInAnimation;
    private final PauseTransition displayTime = new PauseTransition(DISPLAY_DURATION);
    private Timeline slideOutAnimation;


    public void createNotification(GridPane phoneDisplay) {
        this.phoneDisplay = phoneDisplay;
        timerNotification.setViewOrder((NotificationsViewOrder.TIMER.ordinal() * -1) - 10);
        createAnimation();
    }

    private void createAnimation() {
        slideOutAnimation = new Timeline(
                new KeyFrame(SLIDE_IN_AND_OUT_DURATION,
                        new KeyValue(timerNotification.translateYProperty(), -1 * (timerNotification.getPrefHeight() + phoneDisplay.getRowConstraints().get(0).getPrefHeight()), Interpolator.EASE_BOTH)
                )
        );
        slideOutAnimation.setOnFinished(event -> phoneDisplay.getChildren().remove(timerNotification));

        displayTime.setOnFinished(event -> slideOutAnimation.play());

        slideInAnimation = new Timeline(
                new KeyFrame(SLIDE_IN_AND_OUT_DURATION,
                        new KeyValue(timerNotification.translateYProperty(), 0, Interpolator.EASE_BOTH)
                )
        );
        slideInAnimation.setOnFinished(actionEvent -> displayTime.play());

        timerNotification.setOnMouseClicked(event -> {
            if (displayTime.getStatus().equals(Animation.Status.RUNNING)) {
                displayTime.stop();
                displayTime.setDuration(DELAY_BEFORE_REMOVAL_BY_MOUSE_CLICK);
                displayTime.play();
                displayTime.setDuration(DISPLAY_DURATION);
            }
        });
    }

    public void displayNotification(String text, String image) {
        message.setText(text);
        timeImage.setImage(new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/timer/" + image)).toString()));
        timerNotification.setTranslateY(-1 * (timerNotification.getPrefHeight() + phoneDisplay.getRowConstraints().get(0).getPrefHeight()));
        Platform.runLater(() -> phoneDisplay.add(timerNotification, 0, 1, 4, 1));
        timerNotification.toFront();
        slideInAnimation.play();
    }
}
