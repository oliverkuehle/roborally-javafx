package de.lmu.sep.sephphh.client.viewModel.mainStage;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.model.Player;
import de.lmu.sep.sephphh.client.communication.MessageSender;
import de.lmu.sep.sephphh.shared.Card;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Cursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.TilePane;

import java.net.URL;
import java.util.ArrayList;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import java.util.stream.Collectors;


/**
 * ViewModel for the 'USB-Stick hub' View
 *
 * @author Oliver Kühle
 */
public class HubController implements Initializable {

    @FXML
    private AnchorPane anchorPane;
    @FXML
    private GridPane hubGridPane;
    @FXML
    private TilePane programmingCards;
    @FXML
    private GridPane registers;
    @FXML
    private GridPane permanentUpgrades;
    @FXML
    private GridPane temporaryUpgrades;
    private final Database database = Database.getInstance();
    private final MessageSender messageSender = MessageSender.getInstance();
    private Card activeUpgrade = null;
    private final ArrayList<ProgrammingCard> memorySwapReturnPile = new ArrayList<>();
    private final ArrayList<Card> temporarySticksPlayedThisRound = new ArrayList<>();


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        for (int i = 0; i < 5; i++) registers.add(new Register(i), i, 0);

        handleProgrammingCards();
        freeRegistersWhenStickHasBeenExecutedOrWhenRobotIsRebooting();
        handleUpgradeCards();
        restrictInsertingUpgradesOutsideOfProgrammingPhase();
        restrictPlayingUpgradesWhileRebooting();
        scaleHubsSize();
    }

    /**
     * Binds the hub's size to the scene's width.
     * Does not scale downwards but scales up with the scene's width.
     * This has the effect hat the hub becomes bigger, when e.g. the game is being played fullscreen.
     */
    private void scaleHubsSize() {
        Platform.runLater(() -> {
            hubGridPane.prefWidthProperty().bind(anchorPane.scaleXProperty().multiply(hubGridPane.getWidth()));
            final double ratio = 0.2608242044861763;
            anchorPane.scaleYProperty().bind(anchorPane.scaleXProperty());
            anchorPane.setScaleX(Math.max(1.0, hubGridPane.getScene().getWidth() * ratio / anchorPane.getWidth()));
            hubGridPane.getScene().widthProperty().addListener((observable, oldValue, newWidth) -> anchorPane.setScaleX(Math.max(1.0, newWidth.doubleValue() * ratio / anchorPane.getWidth())));
        });
    }

    /**
     * Adds and removes programming usb sticks from the usb case (= hand cards).
     */
    private void handleProgrammingCards() {
        database.programmingCardsInHandProperty().addListener((ListChangeListener<Card>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    change.getAddedSubList().forEach((Consumer<Card>) card ->
                            // Look for next free slot in hand to place new card
                            programmingCards.getChildren().stream().filter(usb -> ((ProgrammingCard) usb).isEmpty).findFirst().ifPresentOrElse(
                                    // If a free slot is present, add new card to that slot
                                    usb -> ((ProgrammingCard) usb).addNewStickToHand(card),
                                    // Or else, if no free slot exists, add a new one to the hand (TilePane)
                                    () -> programmingCards.getChildren().add(new ProgrammingCard(card))));
                } else if (change.wasRemoved()) {
                    if (change.getList().isEmpty()) {
                        programmingCards.getChildren().forEach(usb -> ((ProgrammingCard) usb).removeFromHand());
                    }
                }
            }
        });
    }

    /**
     * Removes the image of a filled usb register from the highest still filled register everytime a card has been played.
     * Displays all registers as free at one time if the client's robot reboots (because he does not execute any more after a reboot).
     */
    private void freeRegistersWhenStickHasBeenExecutedOrWhenRobotIsRebooting() {
        database.getMyPlayer().insertedProgrammingSticksProperty().addListener((observable1, oldValue1, executedRegister) -> {
            if (executedRegister.size() != 0)
                ((Register) registers.getChildren().get(executedRegister.size() - 1)).freeSlot();
        });

        database.getMyPlayer().isRebootingProperty().addListener((observable1, oldValue1, newValue1) -> registers.getChildren().forEach(register -> ((Register) register).freeSlot()));
    }

    /**
     * Adds listeners which handle the upgrade cards (displayed under the usb hub).
     * Add and remove them on certain events, depending on if the received/played upgrade card is permanent oder temporary.
     */
    private void handleUpgradeCards() {
        database.getMyPlayer().ownedUpgradeSticksProperty().addListener((ListChangeListener<Card>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    change.getAddedSubList().forEach((Consumer<Card>) addedUpgrade -> {
                        if (isTemporary(addedUpgrade)) {
                            temporaryUpgrades.getChildren().stream().filter(upgrade -> ((UpgradeCard) upgrade).isEmpty).findFirst().ifPresentOrElse(
                                    usb -> ((UpgradeCard) usb).addNewUpgrade(addedUpgrade),
                                    () -> temporaryUpgrades.add(new UpgradeCard(addedUpgrade, false), temporaryUpgrades.getChildren().size(), 0));
                        } else {
                            permanentUpgrades.getChildren().stream().filter(upgrade -> ((UpgradeCard) upgrade).isEmpty).findFirst().ifPresentOrElse(
                                    usb -> ((UpgradeCard) usb).addNewUpgrade(addedUpgrade),
                                    () -> permanentUpgrades.add(new UpgradeCard(addedUpgrade, true), permanentUpgrades.getChildren().size(), 0));
                        }
                    });
                } else if (change.wasRemoved()) {
                    change.getRemoved().forEach(removedUpgrade -> {
                        if (isTemporary(removedUpgrade)) {
                            temporaryUpgrades.getChildren().stream().filter(upgrade -> ((UpgradeCard) upgrade).card.equals(removedUpgrade) && ((UpgradeCard) upgrade).isInserted).findFirst().ifPresent(
                                    upgrade -> ((UpgradeCard) upgrade).removeUpgrade());
                        } else {
                            permanentUpgrades.getChildren().stream().filter(upgrade -> ((UpgradeCard) upgrade).card.equals(removedUpgrade) && ((UpgradeCard) upgrade).isInserted).findFirst().ifPresent(
                                    upgrade -> ((UpgradeCard) upgrade).removeUpgrade());
                        }
                    });
                }
            }
        });
        for (Player player : database.getPlayerList()) {
            player.ownedUpgradeSticksProperty().addListener((ListChangeListener<Card>) change -> {
                while (change.next()) {
                    if (change.wasAdded()) {
                        change.getAddedSubList().forEach((Consumer<Card>) addedUpgrade -> {
                            if (addedUpgrade.equals(Card.RearLaser)) {
                                player.setRearLaserActive(true);
                            }
                        });
                    }
                    if (change.wasRemoved()) {
                        change.getRemoved().forEach(removedUpgrade -> {
                            if (removedUpgrade.equals(Card.RearLaser)) {
                                player.setRearLaserActive(false);
                            }
                        });
                    }
                }
            });
        }
    }

    /**
     * Only allows temporary upgrade sticks to be inserted during the programming phase.
     */
    private void restrictInsertingUpgradesOutsideOfProgrammingPhase() {
        database.gamePhaseProperty().addListener((observable, oldValue, currentPhase) -> {
            boolean isNotProgrammingPhase = !currentPhase.equals(Database.GamePhase.ProgrammingPhase);
            temporaryUpgrades.getChildren().forEach(upgrade -> upgrade.setDisable(isNotProgrammingPhase));
            if (isNotProgrammingPhase) temporarySticksPlayedThisRound.clear();
        });
    }

    /**
     * If a player has rebooted, disable playing upgrade cards until the next round.
     * (No effect because currently upgrade cards only playable during programming phase and not activation phase.
     * But needed for when other upgrade cards get implemented, which have an effect during activation phase)
     */
    private void restrictPlayingUpgradesWhileRebooting() {
        database.getMyPlayer().isRebootingProperty().addListener((observable, oldValue, isRebooting) -> {
            if (isRebooting) temporaryUpgrades.getChildren().forEach(upgrade -> upgrade.setDisable(true));
        });
    }


    /**
     * Class extending an ImageView and representing a programming usb stick
     */
    private class ProgrammingCard extends ImageView {

        private boolean isEmpty;
        private Card card;

        public ProgrammingCard(Card newCard) {
            this.card = newCard;
            setImage(loadImage(card.toString()));
            setFitWidth(115);
            setFitHeight(55);
            scaleYProperty().bind(scaleXProperty());
            setOnMouseEntered(mouseEvent -> {
                if (!(card.equals(Card.Again) && ((Register) registers.getChildren().get(0)).isEmpty && activeUpgrade != Card.MemorySwap)) {
                    setScaleX(1.12);
                    setCursor(Cursor.HAND);
                } else setCursor(Cursor.DEFAULT);
            });
            setOnMouseExited(mouseEvent -> setScaleX(1));
            setOnMouseClicked(mouseEvent -> {
                if (activeUpgrade == Card.MemorySwap) addToOrRemoveFromMemorySwapReturnPile();
                else if (!(card.equals(Card.Again) && ((Register) registers.getChildren().get(0)).isEmpty))
                    insertInRegister();
            });
        }

        private void addNewStickToHand(Card card) {
            setImage(loadImage(card.toString()));
            setVisible(true);
            this.card = card;
            isEmpty = false;
        }

        private void insertInRegister() {
            Register nextFreeRegister = (Register) registers.getChildren().stream().filter(register -> ((Register) register).isEmpty).findFirst().orElse(null);
            if (nextFreeRegister == null) return;
            nextFreeRegister.fillSlot(this);
            setVisible(false);
        }

        private void removeFromHand() {
            setVisible(false);
            isEmpty = true;
        }

        /**
         * If the current active upgrade card is a MemoryStick then clicking on usb sticks, will display them as selected,
         * until 3 sticks have been selected, instead of inserting them into the register.
         */
        private void addToOrRemoveFromMemorySwapReturnPile() {
            if (memorySwapReturnPile.contains(this)) {
                memorySwapReturnPile.remove(this);
                setScaleX(1);
                setOpacity(1);
                setOnMouseEntered(mouseEvent -> {
                    if (!(card.equals(Card.Again) && ((Register) registers.getChildren().get(0)).isEmpty && activeUpgrade != Card.MemorySwap)) {
                        setScaleX(1.12);
                        setCursor(Cursor.HAND);
                    } else setCursor(Cursor.DEFAULT);
                });
                setOnMouseExited(mouseEvent -> setScaleX(1));
            } else {
                memorySwapReturnPile.add(this);
                setScaleX(0.7);
                setOpacity(0.5);
                setOnMouseEntered(event -> {
                    setScaleX(0.85);
                    setCursor(Cursor.HAND);
                });
                setOnMouseExited(event -> setScaleX(0.7));
            }
            if (memorySwapReturnPile.size() == 3) {
                messageSender.sendReturnCards(memorySwapReturnPile.stream().map(programmingCard -> programmingCard.card).collect(Collectors.toList()));
                programmingCards.getChildren().removeAll(memorySwapReturnPile);
                memorySwapReturnPile.clear();
                activeUpgrade = null;
            }
        }
    }

    /**
     * Class extending an ImageView and representing the 5 registers in the usb hub.
     */
    private class Register extends ImageView {

        private boolean isEmpty = true;
        private ProgrammingCard insertedUSB;
        private final int registerNumber;

        public Register(int index) {
            this.registerNumber = index + 1;
            setImage(loadImage("insertedStick"));
            setVisible(false);
            setFitWidth(63);
            setFitHeight(38);
            scaleYProperty().bind(scaleXProperty());
            setOnMouseEntered(mouseEvent -> setScaleX(1.12));
            setOnMouseExited(mouseEvent -> setScaleX(1));
            setOnMouseClicked(mouseEvent -> takeStickBackToHand());
            setCursor(Cursor.HAND);
            disableProperty().bind(database.gamePhaseProperty().isEqualTo(Database.GamePhase.ActivationPhase).or(database.programmingCardsInHandProperty().emptyProperty()));
            database.programmingCardsInHandProperty().emptyProperty().addListener((observable, oldValue, isDoneProgramming) -> {
                if (isDoneProgramming) {
                    isEmpty = false;
                    setVisible(true);
                }
            });
        }

        /**
         * Display the register as filled.
         * @param usb usb stick that is being inserted
         */
        private void fillSlot(ProgrammingCard usb) {
            isEmpty = false;
            setVisible(true);
            insertedUSB = usb;
            messageSender.sendSelectedCard(usb.card, registerNumber);
            database.getSelectedCards()[registerNumber - 1] = usb.card;
        }

        /**
         * Free the register once the stick has been executed
         */
        private void freeSlot() {
            isEmpty = true;
            setVisible(false);
            insertedUSB = null;
        }

        /**
         * Display the register as free and place the inserted stick back into the hand cards/sticks.
         */
        private void takeStickBackToHand() {
            messageSender.sendSelectedCard(null, registerNumber);
            insertedUSB.setVisible(true);
            database.getSelectedCards()[registerNumber - 1] = null;
            freeSlot();
        }
    }

    /**
     * Class extending an ImageView and representing the 1-5 upgrade sticks (under the ubs hub)
     * This class represents the permanent and temporary upgrade sticks.
     */
    private class UpgradeCard extends ImageView {

        private boolean isInserted;
        private boolean isEmpty;
        private final boolean isPermanent;
        private Card card;

        public UpgradeCard(Card card, boolean isPermanent) {
            this.card = card;
            this.isPermanent = isPermanent;
            setImage(loadImage(card.toString()));
            setRotate(270);
            setFitWidth(121);
            setFitHeight(55);
            scaleYProperty().bind(scaleXProperty());
            addMouseEvents(card, isPermanent);
            setDisable(database.getGamePhase().equals(Database.GamePhase.UpgradePhase));
        }

        private void addNewUpgrade(Card card) {
            this.card = card;
            this.isEmpty = false;
            setImage(loadImage(card.toString()));
            setVisible(true);
            addMouseEvents(card, isPermanent);
        }

        private void addMouseEvents(Card card, boolean isPermanent) {
            if (isPermanent) insert();
            else {
                setOnMouseEntered(mouseEvent -> {
                    if (!temporarySticksPlayedThisRound.contains(card)) {
                        setScaleX(1.05);
                        setCursor(Cursor.HAND);
                    } else setCursor(Cursor.DEFAULT);
                });
                setOnMouseExited(mouseEvent -> setScaleX(1));
                setOnMouseClicked(mouseEvent -> {
                    if (!temporarySticksPlayedThisRound.contains(card)) insert();
                });
            }
        }

        private void removeUpgrade() {
            setVisible(false);
            setTranslateY(0);
            isEmpty = true;
            isInserted = false;
        }

        private void insert() {
            executeUpgrade(card);
            setTranslateY(-42);
            isInserted = true;
            isEmpty = false;
            setOnMouseClicked(null);
            setOnMouseEntered(null);
            setCursor(Cursor.DEFAULT);
            messageSender.sendPlayCard(card);
            if (!isPermanent) temporarySticksPlayedThisRound.add(this.card);
        }

        private void executeUpgrade(Card card) {
            switch (card) {
                case SpamBlocker -> {
                    database.getProgrammingCardsInHand().removeIf(card1 -> card1.equals(Card.Spam));
                    registers.getChildren().stream()
                            .filter(register -> ((Register) register).insertedUSB != null)
                            .filter(register -> ((Register) register).insertedUSB.card.equals(Card.Spam))
                            .forEach(spamRegister -> ((Register) spamRegister).takeStickBackToHand());
                    programmingCards.getChildren().removeIf(card1 -> ((ProgrammingCard) card1).card.equals(Card.Spam));
                }
                case MemorySwap -> activeUpgrade = Card.MemorySwap;
                case RearLaser, AdminPrivilege -> {
                }
                default -> throw new IllegalArgumentException("Unsupported upgrade card: " + card);
            }
        }
    }

    private Image loadImage(String card) {
        return new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/hub/usbSticks/" + card + ".png")).toString());
    }

    private boolean isTemporary(Card card) {
        return card.equals(Card.MemorySwap) || card.equals(Card.SpamBlocker);
    }
}
