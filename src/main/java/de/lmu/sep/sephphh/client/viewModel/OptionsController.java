package de.lmu.sep.sephphh.client.viewModel;

import de.lmu.sep.sephphh.client.model.GlobalOptions;
import de.lmu.sep.sephphh.client.viewModel.jfxApplication.PrimaryStage;
import de.lmu.sep.sephphh.client.viewModel.jfxApplication.PrimaryStageAI;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import org.controlsfx.control.PopOver;
import org.controlsfx.control.ToggleSwitch;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * ViewModel for the options view/stage
 *
 * @author Oliver Kühle, Mario Sögtrop
 */
public class OptionsController implements Initializable {

    @FXML private AnchorPane scene;
    @FXML private Slider zoomSlider;
    @FXML private Slider checkpointOpacitySlider;
    @FXML private ToggleSwitch isScrollBarsVisible;
    @FXML private ToggleSwitch isHubPinned;
    @FXML private ToggleSwitch muteSounds;
    @FXML private ToggleSwitch muteMusic;
    @FXML private Slider volumeSoundSlider;
    @FXML private Slider volumeMusicSlider;
    @FXML private TextField serverIp;
    @FXML private TextField serverPort;
    @FXML private ChoiceBox<String> musicTrackSelection;
    @FXML private Button mainMenuButton;
    private final GlobalOptions globalOptions = GlobalOptions.getInstance();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        // Closes/hides options stage when the 'ESC' key is pressed
        scene.setOnKeyPressed(keyEvent -> {
            if (keyEvent.getCode() == KeyCode.ESCAPE) hideOptions();
        });

        addBindingsToGlobalOptions();

        addAutoSaveForOptionsSettings();
    }

    /**
     * Binds all the view controls to the data model which holds all option settings.
     */
    private void addBindingsToGlobalOptions() {
        // Desk zoom scale
        zoomSlider.valueProperty().bindBidirectional(globalOptions.deskZoomScaleProperty());

        // Opacity of checkpoint images
        checkpointOpacitySlider.valueProperty().bindBidirectional(globalOptions.checkpointOpacityScaleProperty());

        // Scroll bar visibility for desk zooming
        isScrollBarsVisible.selectedProperty().bindBidirectional(globalOptions.isScrollBarVisibleProperty());

        // USB-Hub pinned state
        isHubPinned.selectedProperty().bindBidirectional(globalOptions.isUsbHubPinnedProperty());

        // Server Ip & Port
        serverIp.textProperty().bindBidirectional(globalOptions.serverIpProperty());
        serverPort.textProperty().bindBidirectional(globalOptions.serverPortProperty());
        serverIp.disableProperty().bind(globalOptions.serverOptionsReadOnlyProperty());
        serverPort.disableProperty().bind(globalOptions.serverOptionsReadOnlyProperty());

        // Music & Sounds
        muteMusic.setSelected(!globalOptions.isIsMusicMute());
        muteSounds.setSelected(!globalOptions.isIsSoundsMute());
        globalOptions.isMusicMuteProperty().bind(muteMusic.selectedProperty().not());
        globalOptions.isSoundsMuteProperty().bind(muteSounds.selectedProperty().not());
        volumeMusicSlider.valueProperty().bindBidirectional(globalOptions.musicVolumeProperty());
        volumeSoundSlider.valueProperty().bindBidirectional(globalOptions.soundVolumeProperty());

        musicTrackSelection.getItems().addAll(SoundFactory.backgroundMusicTracks);
        musicTrackSelection.getSelectionModel().select(0);
        musicTrackSelection.setOnAction(event -> globalOptions.setSelectedBackgroundTrack(musicTrackSelection.getSelectionModel().getSelectedIndex()));
        globalOptions.selectedBackgroundTrackProperty().addListener((observable, oldValue, newIndex) -> {
            if ((Integer) newIndex != 100) {
                musicTrackSelection.getSelectionModel().select(newIndex.intValue());
            }
        });
        int trackID = globalOptions.getSelectedBackgroundTrack();
        globalOptions.setSelectedBackgroundTrack(100);
        globalOptions.setSelectedBackgroundTrack(trackID);
    }

    /**
     * Everytime the options window get closed the currently selected options get saved in a JSON file.
     *
     * @author Mario Sögtrop
     */
    private void addAutoSaveForOptionsSettings() {
        if (globalOptions.isAi()) {
            PrimaryStageAI.getOptionsStage().showingProperty().addListener(((observable, oldValue, optionWindowOpen) -> {
                if (!optionWindowOpen) {
                    try {
                        globalOptions.saveOptions();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }));
        }
        else {
            PrimaryStage.getOptionsStage().showingProperty().addListener(((observable, oldValue, optionWindowOpen) -> {
                if (!optionWindowOpen) {
                    try {
                        globalOptions.saveOptions();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }));

        }
    }

    @FXML
    private void hideOptions() {
        if (GlobalOptions.getInstance().isAi()) PrimaryStageAI.getOptionsStage().hide(); else PrimaryStage.getOptionsStage().hide();
    }

    /**
     * Creates & shows a PopOver with a confirmation button.
     * If the confirmation button is clicked, the main menu scene gets loaded.
     */
    @FXML
    private void exitToMainMenu() {

        // Create confirmation PopOver
        Button yesButton = new Button("Yes");
        yesButton.setCursor(Cursor.HAND);
        Label uSureLabel = new Label("Are you sure?");
        uSureLabel.setStyle("-fx-font-size: 15");
        VBox container = new VBox(uSureLabel, yesButton);
        container.setAlignment(Pos.CENTER);
        container.setSpacing(5);
        container.setPadding(new Insets(0, 5, 5 , 5));
        PopOver confirm = new PopOver(container);
        confirm.setDetachable(false);
        confirm.setArrowLocation(PopOver.ArrowLocation.BOTTOM_CENTER);

        // Show PopOver
        confirm.show(mainMenuButton);

        // Add onAction event for confirmation button
        if (globalOptions.isAi()) yesButton.setOnMouseClicked(event -> PrimaryStageAI.loadMainMenu());
        else yesButton.setOnMouseClicked(event -> PrimaryStage.loadMainMenu());
    }

    @FXML
    private void resetOptions() {
        globalOptions.resetOptions();
        muteMusic.setSelected(true);
        muteSounds.setSelected(true);
    }
}
