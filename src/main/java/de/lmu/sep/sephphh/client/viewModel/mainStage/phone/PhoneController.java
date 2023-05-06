package de.lmu.sep.sephphh.client.viewModel.mainStage.phone;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.viewModel.mainStage.phone.notifcations.NotificationFactory;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionModel;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;


/**
 * ViewModel for the Phone View
 *
 * @author Oliver Kühle
 */
public class PhoneController implements Initializable {

    @FXML private StackPane phoneViewStackPane;
    @FXML private GridPane phoneDisplay;
    @FXML private GridPane phaseOverview;
    @FXML private Tab chatTab;
    @FXML private Tab historyTab;
    @FXML private Tab upgradesTab;
    @FXML private Tab overviewTab;
    @FXML private VBox registrationView;
    @FXML private Label phoneTime;
    @FXML private Label phoneEnergy;
    @FXML private TabPane phoneContent;
    @FXML private Label overviewButton;
    @FXML private Label upgradesButton;
    @FXML private Label historyButton;
    @FXML private Label chatButton;
    private NotificationFactory notificationFactory;
    private SelectionModel<Tab> visibleTab;
    private Label currentlyActiveButton;
    private final Database database = Database.getInstance();
    private final AnimationTimer phoneTimeTimer = new AnimationTimer() {
        @Override
        public void handle(long now) {
            phoneTime.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        }
    };

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        addListeners();

        //Phase overview should only become visible when game starts
        phaseOverview.setVisible(false);

        Platform.runLater(() -> {
            // makes notifications invisible when outside of phone frame, because they spawn above the phone and then slide in.
            phoneDisplay.setClip(new Rectangle(phoneDisplay.getWidth(), phoneDisplay.getHeight()));

            // adds functionality to change phone app with key combination
            phoneDisplay.getScene().getAccelerators().put(new KeyCodeCombination(KeyCode.DIGIT1, KeyCombination.SHORTCUT_DOWN), this::onOverviewClicked);
            phoneDisplay.getScene().getAccelerators().put(new KeyCodeCombination(KeyCode.DIGIT4, KeyCombination.SHORTCUT_DOWN), this::onChatClicked);
        });

        // updates the phones time.
        phoneTimeTimer.start();

        // remembers last active button, so that it can be set to inactive.
        currentlyActiveButton = overviewButton;

        // saves reference of tabPane's selectionModel in a variable for easier access.
        visibleTab = phoneContent.getSelectionModel();

        // Scale phone's size with scene/window
        Platform.runLater(() -> {
            phoneViewStackPane.scaleYProperty().bind(phoneViewStackPane.scaleXProperty());
            final double ratio = 0.18947015425888666; // == phoneView.getWidth() / phoneView.getScene().getWidth() / 1.4
            phoneViewStackPane.setScaleX(Math.max(1.0, phoneViewStackPane.getScene().getWidth() * ratio / phoneViewStackPane.getWidth()));
            phoneViewStackPane.getScene().widthProperty().addListener((observable, oldValue, newWidth) -> phoneViewStackPane.setScaleX(Math.max(1.0, newWidth.doubleValue() * ratio / phoneViewStackPane.getWidth())));
        });

        visibleTab.selectedIndexProperty().addListener((observable, oldValue, activeTabIndex) -> setNewActiveButton(List.of(overviewButton, upgradesButton, historyButton, chatButton).get(activeTabIndex.intValue())));
    }

    private void addListeners() {
        database.myPlayerProperty().addListener((observableValue, empty, myPlayer) -> {
            phoneDisplay.getChildren().remove(registrationView);
            notificationFactory = new NotificationFactory(phoneDisplay, visibleTab);
        });
        database.gameBoardProperty().addListener((observableValue, empty, gameBoard) -> {
            loadUpgradesTab();
            loadHistoryTab();
            phaseOverview.setVisible(true);
        });
        database.gamePhaseProperty().addListener((observableValue, previous, currentPhase) -> {
            switch (currentPhase) {
                case SetupPhase -> loadOverviewTab(); // TODO move above listener to here?
                case UpgradePhase -> onUpgradesClicked();
                case ProgrammingPhase, ActivationPhase -> onOverviewClicked();
                default -> {}
            }
        });
        phoneEnergy.textProperty().bind(database.myEnergyProperty().asString());
        database.playerWhoWonProperty().addListener((observable, empty, winner) -> loadWinningScreenTab());
    }

    private void loadUpgradesTab() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/de/lmu/sep/sephphh/client/fxmlViews/mainStage/phone/phoneUpgradeShop.fxml"));
        try {
            upgradesTab.setContent(fxmlLoader.load());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        upgradesTab.setDisable(false);
        upgradesButton.setDisable(false);
        upgradesButton.setOpacity(1.0);
        phoneDisplay.getScene().getAccelerators().put(new KeyCodeCombination(KeyCode.DIGIT2, KeyCombination.SHORTCUT_DOWN), this::onUpgradesClicked);
    }

    private void loadHistoryTab() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/de/lmu/sep/sephphh/client/fxmlViews/mainStage/phone/phoneHistory.fxml"));
        try {
            historyTab.setContent(fxmlLoader.load());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        historyTab.setDisable(false);
        historyButton.setDisable(false);
        historyButton.setOpacity(1.0);
        phoneDisplay.getScene().getAccelerators().put(new KeyCodeCombination(KeyCode.DIGIT3, KeyCombination.SHORTCUT_DOWN), this::onHistoryClicked);
    }

    private void loadWinningScreenTab() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/de/lmu/sep/sephphh/client/fxmlViews/mainStage/phone/phoneVictoryScreen.fxml"));
        try {
            overviewTab.setContent(fxmlLoader.load());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        onOverviewClicked();
    }

    private void loadOverviewTab() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/de/lmu/sep/sephphh/client/fxmlViews/mainStage/phone/phoneOverview.fxml"));
        try {
            overviewTab.setContent(fxmlLoader.load());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    private void onOverviewClicked() {
        visibleTab.select(overviewTab);
    }

    @FXML
    private void onUpgradesClicked() {
        visibleTab.select(upgradesTab);
    }

    @FXML
    private void onHistoryClicked() {
        visibleTab.select(historyTab);
    }

    @FXML
    private void onChatClicked() {
        visibleTab.select(chatTab);
    }

    /**
     * Sets the active newActiveButton to inactive (black) and a new newActiveButton to active (green)
     * @param newActiveButton the newActiveButton to be set active (green)
     */
    private void setNewActiveButton(Label newActiveButton) {
        currentlyActiveButton.getStyleClass().remove("active");
        currentlyActiveButton.getStyleClass().add("inactive");
        newActiveButton.getStyleClass().remove("inactive");
        newActiveButton.getStyleClass().add("active");
        currentlyActiveButton = newActiveButton;
    }
}
