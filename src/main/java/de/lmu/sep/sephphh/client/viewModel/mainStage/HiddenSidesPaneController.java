package de.lmu.sep.sephphh.client.viewModel.mainStage;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.model.GlobalOptions;
import de.lmu.sep.sephphh.client.viewModel.jfxApplication.PrimaryStage;
import de.lmu.sep.sephphh.shared.Card;
import javafx.beans.value.ChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Side;
import javafx.scene.input.KeyCode;
import org.controlsfx.control.HiddenSidesPane;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Main ViewModel for the mainStage's scene
 *
 * @author Oliver Kühle
 */
public class HiddenSidesPaneController implements Initializable {
    @FXML
    private HiddenSidesPane hiddenSidesPane;
    private final Database database = Database.getInstance();
    private final GlobalOptions globalOptions = GlobalOptions.getInstance();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Opens/shows options stage when the 'ESC' key is pressed
        hiddenSidesPane.setOnKeyPressed(keyEvent -> {
            if (keyEvent.getCode() == KeyCode.ESCAPE) {
                PrimaryStage.getOptionsStage().show();
            }
        });

        addUSBHubListeners();
    }

    /**
     * Loads the hub's fxml file, once the game has started.
     * Sets the hub pinned (always visible) if it gets set so in the options.
     */
    private void addUSBHubListeners() {
        // Make USB-Hub either only appear while programming phase and when mouse moves to the right side, or set it permanently visible (if set in options)
        ChangeListener<ObservableList<Card>> hubPinnedStateListener = (observable, oldValue, currentCards) -> hiddenSidesPane.setPinnedSide(currentCards.isEmpty() ? null : Side.RIGHT);
        database.programmingCardsInHandProperty().addListener(hubPinnedStateListener);
        // React to options setting
        globalOptions.isUsbHubPinnedProperty().addListener((observable, oldValue, isPinned) -> {
            if (isPinned) {
                database.programmingCardsInHandProperty().removeListener(hubPinnedStateListener);
                hiddenSidesPane.setPinnedSide(Side.RIGHT);
            } else {
                hiddenSidesPane.setPinnedSide(database.programmingCardsInHandProperty().isEmpty() ? null : Side.RIGHT);
                database.programmingCardsInHandProperty().addListener(hubPinnedStateListener);
            }
        });

        // Adds hub, once game has started
        database.gameBoardProperty().addListener((observable, oldValue, gameStarted) -> {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/de/lmu/sep/sephphh/client/fxmlViews/mainStage/hub.fxml"));
            try {
                hiddenSidesPane.setRight(fxmlLoader.load());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }
}
