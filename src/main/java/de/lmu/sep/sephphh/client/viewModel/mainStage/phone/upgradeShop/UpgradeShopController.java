package de.lmu.sep.sephphh.client.viewModel.mainStage.phone.upgradeShop;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.viewModel.SoundFactory;
import de.lmu.sep.sephphh.client.communication.MessageSender;
import de.lmu.sep.sephphh.shared.Card;
import javafx.beans.binding.BooleanBinding;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.control.Tooltip;
import javafx.scene.text.Font;
import javafx.util.Duration;

import java.net.URL;
import java.util.*;
import java.util.function.Consumer;

/**
 * ViewModel for the UpgradeShop View
 *
 * @author Oliver Kühle
 */
public class UpgradeShopController implements Initializable {

    @FXML
    private HBox info;
    @FXML
    private Label infoText;
    @FXML
    private Button skipButton;
    @FXML
    private GridPane upgradeShop;
    private final MessageSender messageSender = MessageSender.getInstance();
    private final Database database = Database.getInstance();
    private final BooleanBinding isUpgradePhase = database.gamePhaseProperty().isEqualTo(Database.GamePhase.UpgradePhase);
    private final BooleanBinding isMyPlayerAllowedToBuy = database.getMyPlayer().isMyTurnProperty().and(isUpgradePhase);
    private final Map<Card, String> UPGRADE_CARD_DESCRIPTIONS = new HashMap<>();



    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        skipButton.setOnAction(actionEvent -> messageSender.sendBuyUpgrade(false, null));
        infoText.setText("Shop is closed!\nCome back during opening hours.");
        info.getChildren().remove(skipButton);
        addDescriptionsForUpgradeCards();
        updateShopsStock();
        updateShopsOpeningTime();
    }

    private void updateShopsStock() {
        database.upgradeShopContentProperty().addListener((ListChangeListener<Card>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    change.getAddedSubList().forEach((Consumer<Card>) card -> {
                        try {
                            ((UpgradeStick) upgradeShop.lookup("#sold")).restock(card);
                        } catch (RuntimeException e) {
                            upgradeShop.add(new UpgradeStick(card), 0, upgradeShop.getChildren().size());
                        }
                    });
                } else if (change.wasRemoved()) {
                    change.getRemoved().forEach((Consumer<Card>) card -> ((UpgradeStick) upgradeShop.lookup("#" + card)).markAsSoldOut());
                }
            }
        });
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

    private void updateShopsOpeningTime() {
        isUpgradePhase.addListener((observable, oldValue, isShopOpen) -> {
            if (isShopOpen) {
                if (!isMyPlayerAllowedToBuy.get())
                    infoText.setText(database.getPlayerWhoseTurnItIs().getName() + "\nis choosing their upgrade...");
            } else {
                infoText.setText("Shop is closed! Come back during opening hours.");
            }
        });
        isMyPlayerAllowedToBuy.addListener((observable, oldValue, isMyPlayerAllowedToBuy) -> {
            if (isMyPlayerAllowedToBuy) {
                info.getChildren().add(skipButton);
                infoText.setText("Your Turn!");
                upgradeShop.getChildren().forEach(node -> ((UpgradeStick) node).enable());
            } else {
                info.getChildren().remove(skipButton);
                infoText.setText(database.playerWhoseTurnItIsProperty().getName() + "\nis choosing their upgrade...");
                upgradeShop.getChildren().forEach(node -> ((UpgradeStick) node).disable());
            }
        });
        database.playerWhoseTurnItIsProperty().addListener((observable, oldValue, currentPlayer) -> {
            if (isUpgradePhase.get()) {
                if (currentPlayer.equals(database.getMyPlayer())) infoText.setText("Your Turn!");
                else infoText.setText(currentPlayer.getName() + "\nis choosing their upgrade...");
            }
        });
    }

    private class UpgradeStick extends ImageView {

        private Card card;
        private boolean isSoldOut;
        private Tooltip tooltip;

        public UpgradeStick(Card newCard) {
            this.card = newCard;
            setPreserveRatio(true);
            setFitWidth(220);
            scaleYProperty().bind(scaleXProperty());

            installTooltip();

            restock(card);
            disable();
        }

        private void enable() {
            boolean isAffordable = getNeededEnergy(card) <= database.getMyEnergy();
            if (isAffordable && mayIOwn(card) && !isSoldOut) {
                setOpacity(1);
                setCursor(Cursor.HAND);
                setOnMouseClicked(mouseEvent -> {
                    SoundFactory.playAudio("upgrade_bought");
                    messageSender.sendBuyUpgrade(true, card);
                });
                setOnMouseEntered(mouseEvent -> setScaleX(1.05));
                setOnMouseExited(mouseEvent -> setScaleX(1));
            }
        }

        private void disable() {
            setOpacity(0.4);
            setCursor(Cursor.DEFAULT);
            setOnMouseClicked(null);
            setOnMouseEntered(null);
        }

        private void restock(Card newCard) {
            this.card = newCard;
            setId(card.toString());
            setImage(loadImage(card.toString()));
            isSoldOut = false;
            tooltip.setText(UPGRADE_CARD_DESCRIPTIONS.get(card));
        }

        private void markAsSoldOut() {
            setId("sold");
            setImage(loadImage(card.toString() + "SoldOut"));
            disable();
            isSoldOut = true;
        }

        private void installTooltip() {
            tooltip = new Tooltip(UPGRADE_CARD_DESCRIPTIONS.get(card));
            tooltip.setMaxWidth(250);
            tooltip.setWrapText(true);
            tooltip.setFont(Font.font(14));
            tooltip.setShowDelay(Duration.millis(130));
            Tooltip.install(this, tooltip);
        }

        private int getNeededEnergy(Card card) {
            return switch (card) {
                case SpamBlocker, AdminPrivilege -> 3;
                case RearLaser -> 2;
                case MemorySwap -> 1;
                default -> throw new IllegalStateException("Not supported upgrade card: " + card);
            };
        }

        private boolean mayIOwn(Card card) {
            if (isTemporary(card))
                return database.getMyPlayer().getUpgradeSticks().stream().filter(this::isTemporary).count() < 3;
            else return !database.getMyPlayer().getUpgradeSticks().contains(card);
        }

        private boolean isTemporary(Card card) {
            return card.equals(Card.MemorySwap) || card.equals(Card.SpamBlocker);
        }

        private Image loadImage(String card) {
            return new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/upgradeShop/" + card + ".png")).toString());
        }
    }
}
