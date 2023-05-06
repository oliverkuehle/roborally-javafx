package de.lmu.sep.sephphh.client.viewModel.mainStage.phone.victoryScreen;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.model.GlobalOptions;
import de.lmu.sep.sephphh.client.viewModel.SoundFactory;
import de.lmu.sep.sephphh.client.viewModel.jfxApplication.PrimaryStage;
import de.lmu.sep.sephphh.client.viewModel.jfxApplication.PrimaryStageAI;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

import java.net.URL;
import java.util.ResourceBundle;

public class VictoryScreenController implements Initializable {

    @FXML
    private Label winner;
    private final GlobalOptions globalOptions = GlobalOptions.getInstance();
    private final Database database = Database.getInstance();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        winner.setText((database.getPlayerWhoWon().equals(database.getMyPlayer()) ? "You have" : database.getPlayerWhoWon().getName() + " has") + " won the game!");
        SoundFactory.playAudio("game_winner");
    }

    @FXML
    private void mainMenu() {
        if (globalOptions.isAi()) PrimaryStageAI.loadMainMenu();
        else PrimaryStage.loadMainMenu();
    }
}
