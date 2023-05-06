package de.lmu.sep.sephphh.client.viewModel.mainStage.phone.notifcations;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.shared.communication.actions.CheckpointReachedWrapper;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;

import java.util.Objects;

/**
 * ViewModel for checkpoint notifications
 *
 * @author Oliver Kühle
 */
public class CheckpointNotification {
    @FXML
    private GridPane checkpointNotification;
    @FXML
    private ImageView checkpointImage;
    @FXML
    private Label message;
    private final Database database = Database.getInstance();
    private CheckpointReachedWrapper checkpointWrapper;
    private GridPane phoneDisplay;
    private final Duration SLIDE_IN_AND_OUT_DURATION = Duration.millis(500);
    private final Duration DISPLAY_DURATION = Duration.seconds(3);
    private final Duration DELAY_BEFORE_REMOVAL_BY_MOUSE_CLICK = Duration.millis(500);


    public void displayNotification(CheckpointReachedWrapper checkpointWrapper, GridPane phoneDisplay) {
        this.checkpointWrapper = checkpointWrapper;
        this.phoneDisplay = phoneDisplay;
        addMessageContent();
        checkpointNotification.setViewOrder((NotificationsViewOrder.CHECKPOINT.ordinal() * -1) - 10);
        playAnimation();
    }

    private void addMessageContent() {
        checkpointImage.setImage(new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/boards/singleTiles/Checkpoint"+ checkpointWrapper.getNumber() +"Done.png")).toString()));
        message.setText(database.getPlayerById(checkpointWrapper.getClientID()).getName() + " has reached the checkpoint-#" + checkpointWrapper.getNumber());
    }

    private void playAnimation() {
        Timeline slideOutAnimation = new Timeline(
                new KeyFrame(SLIDE_IN_AND_OUT_DURATION,
                        new KeyValue(checkpointNotification.translateYProperty(), -1 * (checkpointNotification.getPrefHeight() + phoneDisplay.getRowConstraints().get(0).getPrefHeight()), Interpolator.EASE_BOTH)
                )
        );
        slideOutAnimation.setOnFinished(event -> phoneDisplay.getChildren().remove(checkpointNotification));

        PauseTransition displayTime = new PauseTransition(DISPLAY_DURATION);
        displayTime.setOnFinished(event ->slideOutAnimation.play());

        Timeline slideInAnimation = new Timeline(
                new KeyFrame(SLIDE_IN_AND_OUT_DURATION,
                        new KeyValue(checkpointNotification.translateYProperty(), 0, Interpolator.EASE_BOTH)
                )
        );
        slideInAnimation.setOnFinished(actionEvent -> displayTime.play());

        phoneDisplay.add(checkpointNotification, 0, 1, 4, 1);
        checkpointNotification.setTranslateY(-1 * (checkpointNotification.getPrefHeight() + phoneDisplay.getRowConstraints().get(0).getPrefHeight()));
        slideInAnimation.play();

        checkpointNotification.setOnMouseClicked(event -> {
            if (displayTime.getStatus().equals(Animation.Status.RUNNING)) {
                displayTime.stop();
                displayTime.setDuration(DELAY_BEFORE_REMOVAL_BY_MOUSE_CLICK);
                displayTime.play();
            }
        });
    }
}
