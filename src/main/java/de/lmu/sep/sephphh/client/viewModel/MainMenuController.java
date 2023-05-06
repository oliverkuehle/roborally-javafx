package de.lmu.sep.sephphh.client.viewModel;

import de.lmu.sep.sephphh.client.viewModel.jfxApplication.PrimaryStage;
import de.lmu.sep.sephphh.client.viewModel.jfxApplication.PrimaryStageAI;
import de.lmu.sep.sephphh.client.Main;
import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.model.GlobalOptions;
import de.lmu.sep.sephphh.client.communication.ConnectionHandler;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.controlsfx.control.PopOver;

import java.net.URISyntaxException;
import java.net.URL;
import java.util.Objects;
import java.util.ResourceBundle;


/**
 * ViewModel for the MainMenu View
 * @author Oliver Kühle
 */
public class MainMenuController implements Initializable {

    @FXML private MediaView backgroundVideo;
    @FXML private ImageView playButton;
    @FXML private ImageView tutorialButton;
    @FXML private ImageView optionsButton;
    @FXML private ImageView exitButton;
    @FXML private Button copyright;
    private final Image playImage = new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/buttons/play.png")).toString());
    private final Image playHoverImage = new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/buttons/play_hover.png")).toString());
    private final Image tutorialImage = new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/buttons/tutorial.png")).toString());
    private final Image tutorialHoverImage = new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/buttons/tutorial_hover.png")).toString());
    private final Image optionsImage = new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/buttons/options.png")).toString());
    private final Image optionsHoverImage = new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/buttons/options_hover.png")).toString());
    private final Image exitImage = new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/buttons/exit.png")).toString());
    private final Image exitHoverImage = new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/buttons/exit_hover.png")).toString());
    private static final Logger LOGGER = LogManager.getLogger(MainMenuController.class);
    private final GlobalOptions globalOptions = GlobalOptions.getInstance();


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setBackgroundMedia();
        setupButtons();

        Database.getInstance().myIdProperty().addListener((observableValue, parent, newParent) -> backgroundVideo.getMediaPlayer().stop());
    }

    /**
     * Loads and sets the background video that plays in the main menu.
     */
    private void setBackgroundMedia() {
        String path = "/de/lmu/sep/sephphh/client/assets/background_video.mp4";
        try {
            MediaPlayer mediaPlayer = new MediaPlayer(new Media(Objects.requireNonNull(Main.class.getResource(path)).toURI().toString()));
            mediaPlayer.setAutoPlay(true);
            mediaPlayer.volumeProperty().bind(globalOptions.soundVolumeProperty());
            mediaPlayer.muteProperty().bind(globalOptions.isSoundsMuteProperty());
            mediaPlayer.setOnEndOfMedia(() -> {
                mediaPlayer.seek(Duration.ZERO);
                mediaPlayer.play();
            });
            backgroundVideo.setMediaPlayer(mediaPlayer);
        } catch (URISyntaxException e) {
            LOGGER.error(e);
            throw new RuntimeException(e);
        }

        SoundFactory.addListener();
    }

    /**
     * Sets the initial and the onHover images for the 'Start', 'Options' and 'Exit' buttons
     */
    private void setupButtons() {
        playButton.setOnMouseEntered(event -> playButton.setImage(playHoverImage));
        playButton.setOnMouseExited(event -> playButton.setImage(playImage));

        tutorialButton.setOnMouseEntered(event -> tutorialButton.setImage(tutorialHoverImage));
        tutorialButton.setOnMouseExited(event -> tutorialButton.setImage(tutorialImage));

        optionsButton.setOnMouseEntered(event -> optionsButton.setImage(optionsHoverImage));
        optionsButton.setOnMouseExited(event -> optionsButton.setImage(optionsImage));

        exitButton.setOnMouseEntered(event -> exitButton.setImage(exitHoverImage));
        exitButton.setOnMouseExited(event -> exitButton.setImage(exitImage));
    }

    /**
     * Calls the startConnection method in the ConnectionHandler class.
     * Also stops the background video.
     */
    @FXML
    private void onPlayClicked() {
        try {
            ConnectionHandler.getInstance().startConnection();
        } catch (Exception e) {
            PrimaryStage.showErrorMessage("Connection failed");
        }
    }

    @FXML
    private void onTutorialClicked() {
        if (GlobalOptions.getInstance().isAi()) PrimaryStageAI.loadTutorialScene(); else PrimaryStage.loadTutorialScene();
    }

    @FXML
    private void onOptionsClicked() {
        if (GlobalOptions.getInstance().isAi()) {
            PrimaryStageAI.getOptionsStage().show();
        } else {
            PrimaryStage.getOptionsStage().show();
        }
    }

    /**
     * Closes the JavaFX Application.
     */
    @FXML
    private void onExitClicked() {
        Stage stage = (Stage) exitButton.getScene().getWindow();
        stage.close();
        System.exit(0);
    }

    @FXML
    private void copyYoutubeLinkBackgroundVideo() {
        ClipboardContent clipBoardContent = new ClipboardContent();
        clipBoardContent.putString("https://www.youtube.com/watch?v=PCvEmTeD1-8&t");
        Clipboard.getSystemClipboard().setContent(clipBoardContent);

        PopOver copyrightsPopOver = new PopOver();
        copyrightsPopOver.setArrowLocation(PopOver.ArrowLocation.BOTTOM_RIGHT);
        Label label = new Label("The YouTube link has been copied to your clipboard.");
        label.setStyle("-fx-font-size: 15");
        label.setPadding(new Insets(0, 8, 0, 8));
        copyrightsPopOver.setContentNode(label);
        copyrightsPopOver.show(copyright);
    }
}

