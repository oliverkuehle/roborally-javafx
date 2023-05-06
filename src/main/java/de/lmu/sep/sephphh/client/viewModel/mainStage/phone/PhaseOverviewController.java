package de.lmu.sep.sephphh.client.viewModel.mainStage.phone;

import de.lmu.sep.sephphh.client.model.Database;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.text.TextFlow;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * ViewModel for the phase overview which is (always) visible in the phone
 *
 * @author Oliver Kühle
 */
public class PhaseOverviewController implements Initializable {

    @FXML private TextFlow upgradePhaseDisplay;
    @FXML private TextFlow programmingPhaseDisplay;
    @FXML private TextFlow activationPhaseDisplay;
    @FXML private Label register1;
    @FXML private Label register2;
    @FXML private Label register3;
    @FXML private Label register4;
    @FXML private Label register5;
    private final Database database = Database.getInstance();


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        register1.setVisible(false);
        register2.setVisible(false);
        register3.setVisible(false);
        register4.setVisible(false);
        register5.setVisible(false);

        database.gamePhaseProperty().addListener((observable, oldValue, currentPhase) -> {
            switch (currentPhase) {
                case SetupPhase -> {}
                case UpgradePhase -> changeToUpgradePhase();
                case ProgrammingPhase -> changeToProgrammingPhase();
                case ActivationPhase -> changeToActivationPhase();
            }
        });

        database.currentRegisterProperty().addListener((observable, previousRegister, currentRegister) -> {
            switch (currentRegister.intValue()) {
                case 0 -> {}
                case 1 -> {
                    register5.getStyleClass().remove("activeRegister");
                    register1.getStyleClass().add("activeRegister");
                }
                case 2 -> {
                    register1.getStyleClass().remove("activeRegister");
                    register2.getStyleClass().add("activeRegister");
                }
                case 3 -> {
                    register2.getStyleClass().remove("activeRegister");
                    register3.getStyleClass().add("activeRegister");
                }
                case 4 -> {
                    register3.getStyleClass().remove("activeRegister");
                    register4.getStyleClass().add("activeRegister");
                }
                case 5 -> {
                    register4.getStyleClass().remove("activeRegister");
                    register5.getStyleClass().add("activeRegister");
                }
            }
        });
    }

    private void changeToUpgradePhase() {
        activationPhaseDisplay.getStyleClass().remove("activePhase");
        upgradePhaseDisplay.getStyleClass().add("activePhase");
        register1.setVisible(false);
        register2.setVisible(false);
        register3.setVisible(false);
        register4.setVisible(false);
        register5.setVisible(false);
    }

    private void changeToProgrammingPhase() {
        upgradePhaseDisplay.getStyleClass().remove("activePhase");
        programmingPhaseDisplay.getStyleClass().add("activePhase");
    }

    private void changeToActivationPhase() {
        programmingPhaseDisplay.getStyleClass().remove("activePhase");
        activationPhaseDisplay.getStyleClass().add("activePhase");
        register1.setVisible(true);
        register2.setVisible(true);
        register3.setVisible(true);
        register4.setVisible(true);
        register5.setVisible(true);
    }
}
