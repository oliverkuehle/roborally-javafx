package de.lmu.sep.sephphh.client.viewModel.mainStage.phone.upgradeShop;

import de.lmu.sep.sephphh.client.model.Database;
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

import java.net.URL;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.function.Consumer;

/**
 * ViewModel for the UpgradeShop View
 *
 * @author Oliver Kühle, Luise Donat
 */
public class UpgradeShopControllerAI implements Initializable {

    @FXML
    private HBox info;
    @FXML
    private Label infoText;
    @FXML
    private Button skipButton;
    @FXML
    private GridPane upgradeShop;
    private final Database database = Database.getInstance();
    private final BooleanBinding isUpgradePhase = database.gamePhaseProperty().isEqualTo(Database.GamePhase.UpgradePhase);
    private final BooleanBinding isMyPlayerAllowedToBuy = database.getMyPlayer().isMyTurnProperty().and(isUpgradePhase);


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        //<KI> skipButton.setOnAction(actionEvent -> messageSender.sendBuyUpgrade(false, null));
        infoText.setText("Shop is closed!\nCome back during opening hours.");
        info.getChildren().remove(skipButton);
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

    private void updateShopsOpeningTime() {
        isUpgradePhase.addListener((observable, oldValue, isShopOpen) -> {
            if (isShopOpen) {
                if (!isMyPlayerAllowedToBuy.get())
                    infoText.setText(database.getPlayerWhoseTurnItIs().getName() + "\nis choosing their upgrade...");
            } else {
                infoText.setText("Shop is closed!\nCome back during opening hours.");
            }
        });
        isMyPlayerAllowedToBuy.addListener((observable, oldValue, isMyPlayerAllowedToBuy) -> {
            if (isMyPlayerAllowedToBuy) {
                info.getChildren().add(skipButton);
                infoText.setText("Your Turn!");
                //<KI> upgradeShop.getChildren().forEach(node -> ((UpgradeStick) node).enable());
            } else {
                infoText.setText(database.getPlayerWhoseTurnItIs().getName() + "\nis choosing their upgrade...");
                info.getChildren().remove(skipButton);
                upgradeShop.getChildren().forEach(node -> ((UpgradeStick) node).disable());
            }
        });
    }

    public class UpgradeStick extends ImageView {

        private Card card;
        private boolean isSoldOut;

        public UpgradeStick(Card newCard) {
            this.card = newCard;
            setPreserveRatio(true);
            setFitWidth(230);
            scaleYProperty().bind(scaleXProperty());

            restock(card);
            disable();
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
        }

        private void markAsSoldOut() {
            setId("sold");
            setImage(loadImage(card.toString() + "SoldOut"));
            disable();
            isSoldOut = true;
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
