package de.lmu.sep.sephphh.client.viewModel.mainStage.phone.overview;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.model.Player;
import de.lmu.sep.sephphh.client.communication.MessageSender;
import de.lmu.sep.sephphh.shared.Card;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

/**
 * ViewModel for the Overview View
 *
 * @author Oliver Kühle
 */
public class OverviewController implements Initializable {
    @FXML private Button executeRegisterButton;
    @FXML private Label phaseInformation;
    @FXML private GridPane playerInfo;
    private final Database database = Database.getInstance();
    private static final Logger LOGGER = LogManager.getLogger(OverviewController.class);
    private final MessageSender messageSender = MessageSender.getInstance();


    public void initialize(URL url, ResourceBundle resourceBundle) {
        executeRegisterButton.setVisible(false);
        addListeners();
        fillPlayerInfo();
    }

    private void addListeners() {
        database.getMyPlayer().isMyTurnProperty().addListener((turnToPlay, turnOld, isMyTurn) -> executeRegisterButton.setDisable(!isMyTurn));

        database.playerWhoseTurnItIsProperty().addListener((turnToPlay, turnOld, currentPlayer) -> {
            if (database.getGamePhase().equals(Database.GamePhase.SetupPhase)) phaseInformation.setText(currentPlayer.equals(database.getMyPlayer()) ? "Select your starting field!" : currentPlayer.getName() + " is choosing their starting field.");
        });

        database.gamePhaseProperty().addListener((observable, oldValue, currentPhase) -> {
            switch (currentPhase) {
                case SetupPhase -> {}
                case UpgradePhase -> {
                    phaseInformation.setText("Head over to the upgrade shop!");
                    phaseInformation.setVisible(true);
                    executeRegisterButton.setVisible(false);
                }
                case ProgrammingPhase -> phaseInformation.setText("Fill your registers! Be quick!");
                case ActivationPhase -> {
                    phaseInformation.setVisible(false);
                    executeRegisterButton.setVisible(true);
                }
            }
        });

        database.currentRegisterProperty().addListener((observable, previousRegister, currentRegister) -> executeRegisterButton.setText("Execute register #" + currentRegister));

        database.programmingCardsInHandProperty().addListener((observable, oldValue, currentCardsInHand) -> {
            if (database.getGamePhase().equals(Database.GamePhase.ProgrammingPhase) && currentCardsInHand.isEmpty()) phaseInformation.setText("Well done! Now just wait until the others have finished :) ");
        });
    }

    private void fillPlayerInfo() {
        ArrayList<Player> players = new ArrayList<>(database.getPlayerList());
        players.remove(database.getMyPlayer());
        players.add(0, database.getMyPlayer());
        for (int i=0; i<database.getPlayerList().size(); i++) {
            FXMLLoader loader = new FXMLLoader(OverviewController.class.getResource("/de/lmu/sep/sephphh/client/fxmlViews/mainStage/phone/phoneOverviewPlayerInfo.fxml"));
            try {
                playerInfo.add(loader.load(), 0, i);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            ((OverviewPlayerInfoController)loader.getController()).loadPlayerInformation(players.get(i));
        }
    }

    @FXML
    private void onExecuteRegisterClicked() {
        LOGGER.debug("The PlayCard-Button was clicked!");
        Card[] cards = database.getSelectedCards();
        for (int i=0; i< cards.length; i++) {
            if (cards[i] != null) {
                LOGGER.info("Playing card " + cards[i] + "...");
                messageSender.sendPlayCard(cards[i]);
                cards[i] = null;
                break;
            }
        }
        executeRegisterButton.setDisable(true);
        database.setTurnActive(false);
    }

}
