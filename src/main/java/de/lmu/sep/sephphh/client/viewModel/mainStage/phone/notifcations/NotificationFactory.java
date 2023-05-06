package de.lmu.sep.sephphh.client.viewModel.mainStage.phone.notifcations;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.model.GlobalOptions;
import de.lmu.sep.sephphh.client.communication.ReceivedWrapperHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.SelectionModel;
import javafx.scene.control.Tab;
import javafx.scene.layout.GridPane;
import javafx.util.Pair;

import java.io.IOException;
import java.util.concurrent.*;

/**
 * NotificationFactory which handles the event triggers on which the according notification should be displayed
 *
 * @author Oliver Kühle, Tatev Gevorgyan
 */
public class NotificationFactory {

    private final GridPane phoneDisplay;
    private final SelectionModel<Tab> visibleApp;
    private final Database database = Database.getInstance();
    private final ReceivedWrapperHandler receivedWrapperHandler = ReceivedWrapperHandler.getInstance();
    private RebootNotification rebootNotificationController;
    private TimerNotification timerNotificationController;
    private Future<?> lastTimerNotificationScheduledTask = CompletableFuture.completedFuture(null);
    private final int CHAT_APP_INDEX = 3;


    public NotificationFactory(GridPane phoneDisplay, SelectionModel<Tab> visibleApp) {
        this.phoneDisplay = phoneDisplay;
        this.visibleApp = visibleApp;
        addChatNotificationTrigger();
        if (!GlobalOptions.getInstance().isAi()) addRebootNotificationTrigger();
        addCheckpointNotificationTrigger();
        addTimerNotificationTrigger();
    }

    /**
     * @author Oliver
     */
    private void addChatNotificationTrigger() {
        receivedWrapperHandler.receivedChatProperty()
                .addListener((chat, previous, newMessage) -> {
                    if (!visibleApp.isSelected(CHAT_APP_INDEX) && newMessage.getFrom() != database.getMyId()) {
                        FXMLLoader loader = createFXMLLoader("chatNotification");
                        try {
                            loader.load();
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                        ChatNotification controller = loader.getController();
                        controller.displayNotification(newMessage, phoneDisplay);
                    }
                });
    }

    /**
     * @author Oliver
     */
    private void addRebootNotificationTrigger() {
        database.getMyPlayer().isRebootingProperty().addListener((oV, wasRebooting, isRebooting) -> {
            if (isRebooting) {
                if (rebootNotificationController == null) {
                    FXMLLoader loader = createFXMLLoader("rebootDirection");
                    try {
                        loader.load();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                    rebootNotificationController = loader.getController();
                    rebootNotificationController.createNotification(phoneDisplay);
                }
                rebootNotificationController.displayNotification();
            }
        });
    }

    /**
     * @author Oliver
     */
    private void addCheckpointNotificationTrigger() {
        receivedWrapperHandler.getGameMessageHandler().checkpointReachedWrapperProperty().addListener((oV, old, checkpointReached) -> {
            FXMLLoader loader = createFXMLLoader("checkpointNotification");
            try {
                loader.load();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            CheckpointNotification controller = loader.getController();
            controller.displayNotification(checkpointReached, phoneDisplay);
        });
    }


    /**
     * @author Tatev
     */
    private void addTimerNotificationTrigger() {
        FXMLLoader loader = createFXMLLoader("timerNotification");
        try {
            loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        timerNotificationController = loader.getController();
        timerNotificationController.createNotification(phoneDisplay);

        final ScheduledExecutorService scheduledExecutorService = Executors.newSingleThreadScheduledExecutor(
                r -> {
                    Thread thread = new Thread(r);
                    thread.setDaemon(true);
                    return thread;
                });

        ReceivedWrapperHandler.getInstance().getGameMessageHandler().timerStateProperty().addListener((oV, previous, timerState) -> {
            lastTimerNotificationScheduledTask.cancel(false);
            switch (timerState) {
                case STARTED -> lastTimerNotificationScheduledTask = scheduledExecutorService.scheduleWithFixedDelay(new TimerNotificationTask(), 0, 10, TimeUnit.SECONDS);
                case ENDED -> timerNotificationController.displayNotification("Time's up", "end.png");
                case NONE -> {
                }
            }
        });
    }

    /**
     * @author Tatev
     */
    private final class TimerNotificationTask implements Runnable {

        private static final Pair<String, String>[] views = new Pair[] {
                new Pair<>("Time remaining: 30", "30s.png"),
                new Pair<>("Time remaining: 20", "20s.png"),
                new Pair<>("Time remaining: 10", "10s.png")
        };

        private int currentIndex = 0;

        @Override
        public void run() {
            if (currentIndex == views.length) {
                throw new CancellationException();
            }

            Pair<String, String> pair = views[currentIndex++];

            timerNotificationController.displayNotification(pair.getKey(), pair.getValue());
        }
    }

    private FXMLLoader createFXMLLoader(String fxmlFile) {
        return new FXMLLoader(getClass().getResource("/de/lmu/sep/sephphh/client/fxmlViews/mainStage/phone/phoneNotifications/" + fxmlFile + ".fxml"));
    }
}
