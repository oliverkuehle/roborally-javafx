package de.lmu.sep.sephphh.client.viewModel.mainStage.board;

import de.lmu.sep.sephphh.client.communication.MessageSender;
import de.lmu.sep.sephphh.shared.Card;
import javafx.collections.ObservableList;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.controlsfx.control.PopOver;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

import static de.lmu.sep.sephphh.shared.Card.*;

/**
 * @author Mario Sögtrop
 */
public class PickDamagePopOver extends PopOver {

    private final VBox vBox = new VBox();
    private Button confirmButton;
    private final ObservableList<Card> availableDamageCards;
    private final int amountToChoose;
    private final Card[] selectedDamage;
    private final MessageSender messageSender = MessageSender.getInstance();
    private static final Logger LOGGER = LogManager.getLogger(PickDamagePopOver.class);

    /**
     * Creates a popover to pick another damage card if Damage-Card to draw is empty
     * @param availableDamageCards still available types of damage cards
     * @param amountToChoose damage card amount to choose
     * @author Mario Sögtrop
     */
    public PickDamagePopOver(ObservableList<Card> availableDamageCards, int amountToChoose) {
        LOGGER.debug("Creating a PickDamagePopOver.");

        LinkedList<Card> allPossibleDamageTypes = new LinkedList<>(Arrays.asList(Spam, Trojan, Virus, Worm));
        allPossibleDamageTypes.removeAll(availableDamageCards);
        selectedDamage = new Card[amountToChoose];
        this.availableDamageCards = availableDamageCards;
        this.amountToChoose = amountToChoose;

        vBox.setPrefWidth(150);
        vBox.setId("damageSelectionVBox");
        StringBuilder labelText = new StringBuilder();
        for (int i = 0; i < allPossibleDamageTypes.size(); i++) {
            labelText.append(allPossibleDamageTypes.get(i));
            if (i < allPossibleDamageTypes.size()-1) {
                labelText.append(", ");
            }
        }
        labelText.append(" cards are empty. Pick another type of damage card to draw!");

        Label label = new Label(labelText.toString());
        label.setWrapText(true);
        vBox.getChildren().add(label);

        addDamagePickers();
        addButtons();

        setDetachable(true);
        setAutoHide(false);
        setArrowLocation(ArrowLocation.LEFT_CENTER);
        setContentNode(vBox);
    }

    private void addButtons() {
        confirmButton = new Button("Confirm");
        confirmButton.setOnAction(event -> {
            messageSender.sendSelectedDamage(List.of(selectedDamage));
            this.hide();
        });
        confirmButton.setDisable(true);
        vBox.getChildren().add(confirmButton);
    }

    private void addDamagePickers() {
        for (int i = 0; i < amountToChoose; i++) {
            final ComboBox<Card> cardComboBox = new ComboBox<>(availableDamageCards);
            cardComboBox.setId("box" + i);
            vBox.getChildren().add(cardComboBox);

            int finalI = i;
            cardComboBox.valueProperty().addListener((observable, oldValue, selectedCard) -> {
                selectedDamage[finalI] = selectedCard;
                confirmButton.setDisable(Arrays.stream(selectedDamage).anyMatch(Objects::isNull));
            });
        }
    }
}
