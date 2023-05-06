package de.lmu.sep.sephphh.client.viewModel.mainStage.phone.notifcations;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.model.Player;
import de.lmu.sep.sephphh.shared.communication.chatmessages.ReceivedChatWrapper;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;

import java.util.Objects;

/**
 * ViewModel for chat notifications
 *
 * @author Oliver Kühle
 */
public class ChatNotification {

    @FXML
    private GridPane chatNotification;
    @FXML
    private ImageView robotFigure;
    @FXML
    private Label senderName;
    @FXML
    private Label chatMessage;
    private final Database database = Database.getInstance();
    private ReceivedChatWrapper messageWrapper;
    private GridPane phoneDisplay;
    private final Duration SLIDE_IN_AND_OUT_DURATION = Duration.millis(500);
    private final Duration DISPLAY_DURATION = Duration.seconds(3);
    private final Duration DELAY_BEFORE_REMOVAL_BY_MOUSE_CLICK = Duration.millis(500);


    public void displayNotification(ReceivedChatWrapper messageWrapper, GridPane phoneDisplay) {
        this.messageWrapper = messageWrapper;
        this.phoneDisplay = phoneDisplay;
        addMessageContent();
        chatNotification.setViewOrder((NotificationsViewOrder.CHAT.ordinal() * -1) - 10);
        playAnimation();
    }

    private void addMessageContent() {
        Player player = database.getPlayerById(messageWrapper.getFrom());
        robotFigure.setImage(new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/robots/robot"+ player.getRobotFigure() +"_side.png")).toString()));
        senderName.setText(player.getName());
        chatMessage.setText(messageWrapper.getMessage());
    }

    private void playAnimation() {
        Timeline slideOutAnimation = new Timeline(
                new KeyFrame(SLIDE_IN_AND_OUT_DURATION,
                        new KeyValue(chatNotification.translateYProperty(), -1 * (chatNotification.getPrefHeight() + phoneDisplay.getRowConstraints().get(0).getPrefHeight()), Interpolator.EASE_BOTH)
                )
        );
        slideOutAnimation.setOnFinished(event -> phoneDisplay.getChildren().remove(chatNotification));

        PauseTransition displayTime = new PauseTransition(DISPLAY_DURATION);
        displayTime.setOnFinished(event ->slideOutAnimation.play());

        Timeline slideInAnimation = new Timeline(
                new KeyFrame(SLIDE_IN_AND_OUT_DURATION,
                        new KeyValue(chatNotification.translateYProperty(), 0, Interpolator.EASE_BOTH)
                )
        );
        slideInAnimation.setOnFinished(actionEvent -> displayTime.play());

        phoneDisplay.add(chatNotification, 0, 1, 4, 1);
        chatNotification.setTranslateY(-1 * (chatNotification.getPrefHeight() + phoneDisplay.getRowConstraints().get(0).getPrefHeight()));
        slideInAnimation.play();

        chatNotification.setOnMouseClicked(event -> {
            if (displayTime.getStatus().equals(Animation.Status.RUNNING)) {
                displayTime.stop();
                displayTime.setDuration(DELAY_BEFORE_REMOVAL_BY_MOUSE_CLICK);
                displayTime.play();
            }
        });
    }
}





















