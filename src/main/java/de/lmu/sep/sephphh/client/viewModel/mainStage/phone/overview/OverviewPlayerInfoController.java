package de.lmu.sep.sephphh.client.viewModel.mainStage.phone.overview;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.model.GlobalOptions;
import de.lmu.sep.sephphh.client.model.Player;
import de.lmu.sep.sephphh.shared.Card;
import javafx.beans.binding.BooleanBinding;
import javafx.collections.ListChangeListener;
import javafx.collections.SetChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.util.Duration;
import org.controlsfx.control.PopOver;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;

/**
 * ViewModel for the detailed player view which each player has (in the phone overview)
 *
 * @author Oliver Kühle
 */
public class OverviewPlayerInfoController implements Initializable {

    @FXML private Label playerName;
    @FXML private HBox playerNameTab;
    @FXML private GridPane registers;
    @FXML private ImageView robotImage;
    @FXML private HBox energyTab;
    @FXML private Label energyAmount;
    @FXML private HBox checkpointsTab;
    @FXML private HBox upgradesTab;
    @FXML private Label reachedCheckpoints;
    private final VBox detailedUpgradeView = new VBox();
    private Player player;
    private final Database database = Database.getInstance();
    private int filledRegisters = 0;
    private final BooleanBinding isActivationPhase = database.gamePhaseProperty().isEqualTo(Database.GamePhase.ActivationPhase);
    private final Map<Card, String> UPGRADE_CARD_DESCRIPTIONS = new HashMap<>();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        upgradesTab.setVisible(false);
        for (int i=0; i<5; i++) {
            registers.add(new Register(i+1), i, 0);
        }
        resetOnNewRound();
        addDetailedUpgradesInfo();
        addDescriptionsForUpgradeCards();
    }

    private void resetOnNewRound() {
        isActivationPhase.addListener((observable, oldValue, isActivationPhase) -> {
            if (!isActivationPhase) {
                registers.getChildren().forEach(register -> ((Register)register).reset());
                filledRegisters = 0;
            }
        });
    }

    private void addDetailedUpgradesInfo() {
        detailedUpgradeView.setSpacing(3);
        detailedUpgradeView.setAlignment(Pos.CENTER);
        detailedUpgradeView.setPadding(new Insets(5));

        PopOver upgradesPopOver = new PopOver(detailedUpgradeView);
        upgradesPopOver.setDetachable(false);
        upgradesPopOver.setAutoHide(true);
        upgradesPopOver.setArrowLocation(PopOver.ArrowLocation.RIGHT_CENTER);
        upgradesPopOver.setArrowSize(15);
        upgradesTab.setOnMouseClicked(event -> upgradesPopOver.show(upgradesTab));
    }

    public void loadPlayerInformation(Player player) {
        this.player = player;
        if (player.equals(database.getMyPlayer())) playerName.setText(GlobalOptions.getInstance().isAi() ? "You (AI)" : "You");
        else playerName.textProperty().bind(player.nameProperty());
        robotImage.setImage(loadImage("robots/robot" + player.getRobotFigure() + "_side"));

        energyTab.setStyle("-fx-background-color: " + player.getColor());
        registers.setStyle("-fx-background-color: " + player.getColor());
        playerNameTab.setStyle("-fx-background-color: " + player.getColor());
        checkpointsTab.setStyle("-fx-background-color: " + player.getColor());
        addGlowAndTooltipWhenHovering(checkpointsTab, "Reached checkpoints");
        addGlowAndTooltipWhenHovering(upgradesTab, "Click here to see upgrade card!");
        addGlowAndTooltipWhenHovering(energyTab, "Energy count");

        updateReachedCheckpoints();
        updateEnergyAmount();
        updateUpgradeSticks();
        displayExecutedProgrammingSticks();
        displayAmountOfFilledRegisters();
    }

    private void addGlowAndTooltipWhenHovering(Node element, String tooltipMessage) {
        element.setOnMouseEntered(event -> element.setEffect(new Glow(0.3)));
        element.setOnMouseExited(event -> element.setEffect(null));
        Tooltip tooltip = new Tooltip(tooltipMessage);
        tooltip.setWrapText(true);
        tooltip.setFont(new Font(13));
        tooltip.setShowDelay(Duration.millis(100));
        Tooltip.install(element, tooltip);
    }

    private void updateReachedCheckpoints() {
        reachedCheckpoints.setText("0/" + database.getNeededCheckpointsToWin());
        player.reachedCheckpointsProperty().addListener((observable, oldValue, newAmount) -> reachedCheckpoints.setText(newAmount + reachedCheckpoints.getText().substring(1)));
    }

    private void updateEnergyAmount() {
        player.energyAmountProperty().addListener((observable, oldValue, newEnergyAmount) -> energyAmount.setText(String.valueOf(newEnergyAmount)));
    }

    private void updateUpgradeSticks() {
        player.ownedUpgradeSticksProperty().emptyProperty().addListener((observable, oldValue, isEmpty) -> {
            upgradesTab.setStyle(isEmpty ? "" : "-fx-background-color: " + player.getColor());
            upgradesTab.setVisible(!isEmpty);
        });

        player.ownedUpgradeSticksProperty().addListener((ListChangeListener<Card>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (Card upgradeCard : change.getAddedSubList()) {
                        boolean isTemporaryUpgrade = isTemporary(upgradeCard);

                        ImageView previewImage = new ImageView(loadImage("hub/usbSticksOverview/" + (isTemporaryUpgrade ? "temporary" : "permanent")));
                        previewImage.setPreserveRatio(true);
                        previewImage.setFitHeight(22);
                        upgradesTab.getChildren().add(isTemporaryUpgrade ? upgradesTab.getChildren().size() : 0,  previewImage);

                        ImageView detailedImage = new ImageView(loadImage("hub/usbSticks/" + upgradeCard));
                        detailedImage.setId(upgradeCard.name());
                        detailedImage.setPreserveRatio(true);
                        detailedImage.setFitWidth(110);
                        installTooltip(detailedImage, upgradeCard);
                        detailedUpgradeView.getChildren().add(isTemporaryUpgrade ? detailedUpgradeView.getChildren().size() : 0, detailedImage);
                    }
                } else if (change.wasRemoved()) {
                    change.getRemoved().forEach(removedUpgrade -> {
                        upgradesTab.getChildren().remove(upgradesTab.getChildren().size() - 1);
                        detailedUpgradeView.getChildren().remove(detailedUpgradeView.lookup("#"+removedUpgrade.name()));
                    });
                }
            }
        });
    }

    private void installTooltip(ImageView cardImage, Card cardName) {
        Tooltip tooltip = new Tooltip(UPGRADE_CARD_DESCRIPTIONS.get(cardName));
        tooltip.setMaxWidth(250);
        tooltip.setWrapText(true);
        tooltip.setFont(Font.font(14));
        tooltip.setShowDelay(Duration.millis(100));
        Tooltip.install(cardImage, tooltip);
    }

    private void displayExecutedProgrammingSticks() {
        player.isMyTurnProperty().addListener((observable, oldValue, isMyTurn) -> {
            if (isActivationPhase.get()) {
                if (isMyTurn) {
                    int registerToBeEnlarged = database.getCurrentRegister();
                    ((Register)registers.getChildren().get(registerToBeEnlarged == 0 ? 0 : registerToBeEnlarged-1)).enlarge();
                } else registers.getChildren().stream().filter(register -> ((Register)register).isEnlarged).forEach((registers -> ((Register)registers).shrink()));
            }
        });

        player.insertedProgrammingSticksProperty().addListener((ListChangeListener<Card>) c -> {
            while (c.next()) {
                if (c.wasReplaced()) {
                    c.getAddedSubList().forEach(card -> ((Register)registers.getChildren().get(filledRegisters-1)).replaceSpam(card));
                }
                else if (c.wasAdded()) {
                    c.getAddedSubList().forEach(card -> ((Register)registers.getChildren().get(filledRegisters++)).fill(card));
                }
            }
        });
    }

    private void displayAmountOfFilledRegisters() {
        player.filledRegisterNumbersProperty().addListener((SetChangeListener<Integer>) change -> {
            if (change.wasAdded()) {
                registers.getChildren().get(change.getElementAdded()-1).setVisible(true);
            }
            else if (change.wasRemoved()) {
                registers.getChildren().get(change.getElementRemoved()-1).setVisible(false);
            }
        });
    }

    private class Register extends ImageView {

        private boolean isEnlarged;
        private final int registerNumber;
        private Card card;

        public Register(int registerNumber) {
            this.registerNumber = registerNumber;
            setImage(loadImage("hub/empty_usb"));
            setPreserveRatio(true);
            setFitWidth(53);
            setOpacity(0.4);
            setVisible(false);
        }

        private void fill(Card card) {
            this.card = card;
            if (card != Card.Spam) setImage(loadImage("hub/usbSticks/"+card.toString()));
        }

        private void replaceSpam(Card card) {
            this.card = card;
            if (card != Card.Spam && card != Card.Trojan && card != Card.Virus && card != Card.Worm) setImage(loadImage("hub/usbSticks/"+card.toString()+"_SPAM"));
        }

        private void reset() {
            setImage(loadImage("hub/empty_usb"));
            setOpacity(0.4);
            shrink();
        }

        private void enlarge() {
            setOpacity(1);
            setViewOrder(-1);
            setRotate(-3);
            isEnlarged = true;
            setScaleX(2);
            setScaleY(2);
            if (registerNumber == 1) setTranslateX(12);
        }

        private void shrink() {
            setRotate(0);
            setScaleX(1);
            setScaleY(1);
            setEffect(null);
            setViewOrder(0);
            setTranslateX(0);
            isEnlarged = false;
        }
    }

    private Image loadImage(String card) {
        return new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/" + card + ".png")).toString());
    }

    private boolean isTemporary(Card card) {
        return card.equals(Card.MemorySwap) || card.equals(Card.SpamBlocker);
    }

    private void addDescriptionsForUpgradeCards() {
        UPGRADE_CARD_DESCRIPTIONS.put(Card.AdminPrivilege, "Once per round, you may give your robot priority for one register.");
        UPGRADE_CARD_DESCRIPTIONS.put(Card.RearLaser, "Your robot can shoot backward as well as forward.");
        UPGRADE_CARD_DESCRIPTIONS.put(Card.MemorySwap, "Draw three cards.\nThen choose three from your hand to put on top of your deck.");
        UPGRADE_CARD_DESCRIPTIONS.put(Card.SpamBlocker, """
                Replace each SPAM damage card in your hand with a card from the top of your deck.
                Immediately discard the SPAM damage cards by placing them in the SPAM damage card draw pile.
                If you draw new SPAM damage cards from your deck, keep them in your hand for this round.""");
    }
}
