package de.lmu.sep.sephphh.client.viewModel.mainStage;

import de.lmu.sep.sephphh.client.aiLogic.AIConsidersBoardElements;
import de.lmu.sep.sephphh.client.aiLogic.AIFirstFive;
import de.lmu.sep.sephphh.client.aiLogic.AIShortestPath;
import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.viewModel.jfxApplication.PrimaryStageAI;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.input.KeyCode;
import org.controlsfx.control.HiddenSidesPane;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Main ViewModel for the mainStage's scene
 *
 * @author Sara Ruckstuhl, Luise Donat
 */
public class HiddenSidesPaneControllerAI implements Initializable {
    @FXML
    private HiddenSidesPane hiddenSidesPane;
    private final Database database = Database.getInstance();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Opens/shows options stage when the 'ESC' key is pressed
        hiddenSidesPane.setOnKeyPressed(keyEvent -> {
            if (keyEvent.getCode() == KeyCode.ESCAPE) {
                PrimaryStageAI.getOptionsStage().show();
            }
        });

        // Adds KI listeners, once game has started
        database.gameBoardProperty().addListener((observable, oldValue, gameStarted) -> {
            switch (database.getAiDifficulty()) {
                case "Easy" -> new AIFirstFive().addListeners();
                case "Medium" -> new AIShortestPath().addListeners();
                case "Hard" -> new AIConsidersBoardElements().addListeners();
                default -> throw new IllegalArgumentException();
            }
        });
    }
}
