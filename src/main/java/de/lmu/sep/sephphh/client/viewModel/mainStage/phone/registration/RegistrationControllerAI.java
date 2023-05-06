package de.lmu.sep.sephphh.client.viewModel.mainStage.phone.registration;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.model.Player;
import de.lmu.sep.sephphh.client.communication.MessageSender;
import javafx.beans.binding.Bindings;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.controlsfx.control.SegmentedButton;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;


/**
 * ViewModel for the Registration View
 *
 * @author Oliver Kühle, Sara Ruckstuhl
 */
public class RegistrationControllerAI implements Initializable {

    public Text difficultyText;
    @FXML
    private VBox registrationView;
    @FXML
    private TextField inputName;
    @FXML
    private Button doneButton;
    @FXML
    private TilePane robotContainer;
    @FXML
    private ImageView robot1;
    @FXML
    private ImageView robot2;
    @FXML
    private ImageView robot3;
    @FXML
    private ImageView robot4;
    @FXML
    private ImageView robot5;
    @FXML
    private ImageView robot6;
    @FXML
    private SegmentedButton aiDifficultySegmentedButton;
    private ImageView[] robotBackup = new ImageView[]{robot1, robot2, robot3, robot4, robot5, robot6};
    private final Database database = Database.getInstance();
    private final IntegerProperty selectedFigureId = new SimpleIntegerProperty(-1);
    private final MessageSender messageSender = MessageSender.getInstance();


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        bindProperties();
        addListeners();
        restrictValidNames();
        setMouseEventsForRobots();
        setSegmentedButton();
        robotBackup = new ImageView[]{robot1, robot2, robot3, robot4, robot5, robot6};
        registrationView.setOnMouseClicked(event -> registrationView.requestFocus());
    }

    private void bindProperties() {
        // Disable the 'Done' button until figure and name have been input.
        doneButton.disableProperty().bind(
                Bindings.or(
                        selectedFigureId.isEqualTo(-1),
                        inputName.textProperty().isEmpty()
                )
        );
    }

    private void addListeners() {
        // Adds and removes robots from the selection, depending on their availability.
        database.playerListProperty().addListener((ListChangeListener<Player>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    // Remove the robot, that a different player has chosen.
                    int takenFigureId = change.getAddedSubList().get(0).getRobotFigure();
                    robotContainer.getChildren().remove(robotContainer.lookup("#" + takenFigureId));
                    // Reset current selection, if the figure that has been removed was selected.
                    if (takenFigureId == selectedFigureId.get()) selectedFigureId.set(-1);
                } else if (change.wasRemoved()) {
                    // Add the roboter, of the player who left, back to the selection.
                    robotContainer.getChildren().add(robotBackup[change.getRemoved().get(0).getRobotFigure()]);

                }
            }
        });
    }

    /**
     * Creates and sets a TextFormatter that reject names that contain consecutive or leading whitespaces or are longer than 30 characters.
     */
    private void restrictValidNames() {
        inputName.setTextFormatter(new TextFormatter<>(change -> {
            String newText = change.getControlNewText();
            if (newText.contains("  ") || newText.startsWith(" ") || newText.length() > 7) change.setText("");
            return change;
        }));
    }

    private void setSegmentedButton() {
        // Segmented Button
        for (String difficulty : List.of("Easy", "Medium", "Hard")) {
            ToggleButton button = new ToggleButton(difficulty);
            button.getStyleClass().add("segmentedButton");
            aiDifficultySegmentedButton.getButtons().add(button);
        }
        aiDifficultySegmentedButton.getButtons().get(0).setSelected(true);
    }

    /**
     * Saves the selected figure id and sets the opacity of the selected figure to 100%
     */
    private void setMouseEventsForRobots() {
        robotContainer.getChildren().forEach(robot -> robot.setOnMouseClicked(event -> {
            if (selectedFigureId.get() != -1) {
                Node previousSelected = robotContainer.lookup("#" + selectedFigureId.get());
                previousSelected.setScaleX(1);
                previousSelected.setScaleY(1);
                previousSelected.setRotate(0);
                previousSelected.getStyleClass().remove("selected");
            }
            robot.setScaleX(1.3);
            robot.setScaleY(1.3);
            robot.setRotate(-3);
            robot.getStyleClass().add("selected");
            selectedFigureId.set(Integer.parseInt(robot.getId()));
        }));
    }

    /**
     * Forwards chosen figure and name to the MessageSender to be transferred to the server.
     */
    public void onDoneButtonClicked() {
        messageSender.sendPlayerValues(inputName.getText().trim() + " (AI)", selectedFigureId.get());
        aiDifficultySegmentedButton.getButtons()
                .stream()
                .filter(ToggleButton::isSelected)
                .findFirst()
                .ifPresentOrElse(
                        selectedButton -> database.setAiDifficulty(selectedButton.getText()),
                        () -> database.setAiDifficulty("Hard")
                );

    }
}
