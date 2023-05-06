package de.lmu.sep.sephphh.client.viewModel.mainStage.phone.chat;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.model.GlobalOptions;
import de.lmu.sep.sephphh.client.model.Player;
import de.lmu.sep.sephphh.client.communication.MessageSender;
import de.lmu.sep.sephphh.client.communication.ReceivedWrapperHandler;
import javafx.beans.property.StringProperty;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import org.controlsfx.control.PopOver;

import java.net.URL;
import java.util.ResourceBundle;


/**
 * ViewModel for the Chat View
 *
 * @author Oliver Kühle
 */
public class ChatController implements Initializable {

    @FXML
    private TextField chatInput;
    @FXML
    private Button chatSendButton;
    @FXML
    private VBox chatDisplay;
    @FXML
    private Button selectedRecipient;
    @FXML
    private ScrollPane chatScrollPane;
    private PopOver recipientPopOver;
    private VBox popOverContent;
    private int targetID = -1;
    private final Database database = Database.getInstance();
    private final ReceivedWrapperHandler receivedWrapperHandler = ReceivedWrapperHandler.getInstance();
    private final MessageSender messageSender = MessageSender.getInstance();


    public void initialize(URL url, ResourceBundle resourceBundle) {
        addListeners();
        bindProperties();
        createRecipientSelectionPopOver();
        addRecipientToSelection(null, -1, "lightgray");
    }

    private void addListeners() {
        // Ensures that chat scrolls automatically in order to display the newest messages at the bottom
        chatDisplay.heightProperty().addListener(observable -> chatScrollPane.setVvalue(1D));

        // Listens for new received chat messages to be displayed
        receivedWrapperHandler.receivedChatProperty().addListener((v, o, n) -> displayReceivedChat(n.getFrom(), n.getMessage(), n.isPrivate()));

        // Updates the available recipients according to changes in 'playersList'
        database.playerListProperty().addListener((ListChangeListener<Player>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    Player addedPlayer = change.getAddedSubList().get(0);
                    if (addedPlayer.equals(database.getMyPlayer())) return;
                    addRecipientToSelection(addedPlayer.nameProperty(), addedPlayer.getId(), addedPlayer.getColor());
                } else if (change.wasRemoved()) {
                    Player removedPlayer = change.getRemoved().get(0);
                    Button recipientToBeRemoved = (Button) popOverContent.lookup("#" + removedPlayer.getId());
                    if (recipientToBeRemoved == null) return;
                    popOverContent.getChildren().remove(recipientToBeRemoved);
                    if (targetID == removedPlayer.getId()) {
                        // sets "Everyone" as recipient, if the removed player is the current target.
                        ((Button) popOverContent.getChildren().get(0)).fire();
                    }
                }
            }
        });
        database.gameBoardProperty().addListener((observable, oldValue, isGameStarted) -> chatDisplay.setPadding(new Insets(49, 10, 10, 10)));
    }

    private void bindProperties() {
        // Disables send button while input is empty.
        chatSendButton.disableProperty().bind(chatInput.textProperty().isEmpty());
    }

    /**
     * Creates a PopOver containing a selection of all available recipients.
     */
    private void createRecipientSelectionPopOver() {
        popOverContent = new VBox();
        popOverContent.setId("popOverContent");
        popOverContent.setCursor(Cursor.DEFAULT);
        recipientPopOver = new PopOver(popOverContent);
        recipientPopOver.setDetachable(false);
        recipientPopOver.setArrowLocation(PopOver.ArrowLocation.BOTTOM_CENTER);
        selectedRecipient.setOnMouseClicked(mouseEvent -> recipientPopOver.show(selectedRecipient));
    }

    /**
     * Creates a button displaying the recipients name and color and adds it to the PopOver selection.
     * Sets button's OnAction to update the current target and hide the PopOver.
     *
     * @param nameProperty recipients name as property or null to add the "Everyone" button
     * @param id   recipients id
     */
    private void addRecipientToSelection(StringProperty nameProperty, int id, String color) {
        Button recipient = new Button();
        if (nameProperty == null) recipient.setText("Everyone");
        else recipient.textProperty().bind(nameProperty);
        recipient.setStyle("-fx-background-color: " + color);
        recipient.getStyleClass().add("recipientButton");
        recipient.setId(String.valueOf(id));
        recipient.setCursor(Cursor.HAND);
        recipient.setOnAction(actionEvent -> {
            selectedRecipient.textProperty().unbind();
            if (nameProperty == null) selectedRecipient.setText("Everyone");
            else selectedRecipient.textProperty().bind(nameProperty);
            targetID = id;
            recipientPopOver.hide();
            selectedRecipient.setStyle("-fx-background-color: " + color);
        });
        popOverContent.getChildren().add(recipient);
    }

    /**
     * Displays received messages from other players to the chat.
     * Arranges the given information to be displayed correctly.
     *
     * @param senderId  id of player who sent the message
     * @param message   the text message to be displayed
     * @param isPrivate defines if the message should be displayed as private or public
     */
    private void displayReceivedChat(int senderId, String message, boolean isPrivate) {
        if (senderId != database.getMyId()) {
            String senderName = database.getPlayerById(senderId).getName();
            if (isPrivate) senderName += " whispered";
            createChatBubble(senderName, message, database.getPlayerById(senderId).getColor(), true);
        }
    }

    /**
     * Displays messages which one self has sent.
     * Arranges the given information to be displayed correctly.
     *
     * @param message Text message which has been sent to player(s)
     */
    private void displaySentChat(String message) {
        String senderName = GlobalOptions.getInstance().isAi() ? "You (AI)" : "You";
        if (targetID > -1) senderName += " whispered to " + database.getPlayerById(targetID).getName();
        createChatBubble(senderName, message, database.getPlayerById(database.getMyId()).getColor(), false);
    }

    /**
     * Creates and adds a chat bubble, containing message and author, to the chat.
     *
     * @param senderName      author's name to be displayed above chat bubble
     * @param receivedMessage text message to be displayed in chat bubble
     * @param bubbleColor     chat bubbles background color
     * @param isLeft          defines if the chat bubble should be displayed on the left or right side of chat
     */
    private void createChatBubble(String senderName, String receivedMessage, String bubbleColor, boolean isLeft) {
        // Create components
        Label sender = new Label(senderName);
        Text message = new Text(receivedMessage);
        TextFlow chatBubble = new TextFlow(message);
        VBox chatMessageContainer = new VBox();

        // Set style
        chatBubble.setStyle("-fx-background-color: " + bubbleColor);
        chatBubble.getStyleClass().add("chatTextFlow");
        chatMessageContainer.getStyleClass().add(isLeft ? "receivedMessage" : "sentMessage");
        VBox.setMargin(sender, new Insets(5, 5, -1, 5));

        // Add to Chat
        chatMessageContainer.getChildren().addAll(sender, chatBubble);
        chatDisplay.getChildren().add(chatMessageContainer);
    }

    /**
     * Sends one's input text message and targetID via the MessageSender class to the server for distribution.
     * Displays the input text message in the chat.
     * Clears the input field.
     */
    public void onSendButtonClicked() {
        messageSender.sendSendChat(chatInput.getText(), targetID);
        displaySentChat(chatInput.getText());
        chatInput.clear();
    }
}
