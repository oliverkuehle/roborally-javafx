package de.lmu.sep.sephphh.client.viewModel.mainStage.board;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.communication.MessageSender;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.shape.Circle;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * ViewModel for the TallyCounter:
 * A counter with which a not yet executed register can be selected for the AdminPrivilege upgrade effect.
 *
 * @author Oliver Kühle
 */
public class TallyCounterController implements Initializable {

    @FXML private AnchorPane tallyCounter;
    @FXML private Label selectedRegisterNumber;
    @FXML private Label counter;
    @FXML private Circle increaseCountButton;
    @FXML private ImageView sendButton;
    private final IntegerProperty nextPossibleRegister = new SimpleIntegerProperty(1);
    private final Database database = Database.getInstance();
    private final BooleanBinding isUpgradePhase = database.gamePhaseProperty().isEqualTo(Database.GamePhase.UpgradePhase);
    private boolean isSelected = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        selectedRegisterNumber.setVisible(isUpgradePhase.get());
        counter.setVisible(isUpgradePhase.get());

        tallyCounter.setOnMouseEntered(event -> {
            tallyCounter.setScaleX(2.5);
            tallyCounter.setScaleY(2.5);
            tallyCounter.setTranslateX(75);
            tallyCounter.setTranslateY(-97);
        });

        tallyCounter.setOnMouseExited(event -> {
            tallyCounter.setScaleX(1);
            tallyCounter.setScaleY(1);
            tallyCounter.setTranslateX(0);
            tallyCounter.setTranslateY(0);
        });


        database.gamePhaseProperty().addListener((observable, oldValue, currentPhase) -> {
            boolean isUpgradePhase = currentPhase.equals(Database.GamePhase.UpgradePhase);
            selectedRegisterNumber.setVisible(!isUpgradePhase);
            counter.setVisible(!isUpgradePhase);
            if (isUpgradePhase) {
                increaseCountButton.setCursor(Cursor.DEFAULT);
                sendButton.setCursor(Cursor.DEFAULT);
                counter.setText("1");
                increaseCountButton.setMouseTransparent(false);
                sendButton.setMouseTransparent(false);
                sendButton.setTranslateX(0);
                counter.setStyle("");
                selectedRegisterNumber.setStyle("");
                nextPossibleRegister.set(0);
                isSelected = false;
            } else if (oldValue.equals(Database.GamePhase.UpgradePhase)) {
                increaseCountButton.setCursor(Cursor.HAND);
                sendButton.setCursor(Cursor.HAND);
            }
        });

        database.getMyPlayer().insertedProgrammingSticksProperty().addListener((observable, oldValue, newValue) -> {
            int playedRegisters = newValue.size();
            if (nextPossibleRegister.get() < 5) nextPossibleRegister.set(playedRegisters + 1);
            if (!isSelected && Integer.parseInt(counter.getText()) < nextPossibleRegister.get()) counter.setText("" + nextPossibleRegister.get());
        });

        database.getMyPlayer().isRebootingProperty().addListener((observable, oldValue, isRebooting) -> {
            if (isRebooting) {
                increaseCountButton.setMouseTransparent(true);
                sendButton.setMouseTransparent(true);
                selectedRegisterNumber.setVisible(false);
                counter.setVisible(false);
            }
        });

    }

    @FXML
    private void increaseRegisterSelection() {
        if (counter.isVisible()) {
            int currentSelection = Integer.parseInt(counter.getText());
            if (currentSelection == 5) counter.setText("" + nextPossibleRegister.get());
            else counter.setText("" + ++currentSelection);
        }
    }

    @FXML
    private void sendRegisterSelection() {
        if (counter.isVisible()) {
            MessageSender.getInstance().sendChooseRegister(Integer.parseInt(counter.getText()));
            increaseCountButton.setMouseTransparent(true);
            sendButton.setMouseTransparent(true);
            increaseCountButton.setCursor(Cursor.DEFAULT);
            sendButton.setCursor(Cursor.DEFAULT);
            sendButton.setTranslateX(-14);
            selectedRegisterNumber.setStyle("-fx-text-fill: #00c400");
            counter.setStyle("-fx-text-fill: #00c400");
            isSelected = true;
        }
    }
}
