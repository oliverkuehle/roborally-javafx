package de.lmu.sep.sephphh.client.viewModel.mainStage.phone.history;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.model.Player;
import de.lmu.sep.sephphh.client.communication.ReceivedWrapperHandler;
import javafx.beans.property.StringProperty;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import org.controlsfx.control.PopOver;

import java.net.URL;
import java.util.LinkedList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.HashMap;
import java.util.Map;

/**
 * ViewModel for the History View
 *
 * @author Katharina Urban
 */
public class HistoryController implements Initializable {

    @FXML
    private ScrollPane historyScrollPane;
    @FXML
    private VBox historyDisplay;
    @FXML
    private Button historySelectedPlayer;
    private PopOver historySelectedPlayerPopOver;
    private VBox popOverContent;
    private int targetID = -1;
    private Map<Integer, List<HistoryEvent>> events;
    private final Database database = Database.getInstance();

    /**
     * For every player a list with history events is created
     * @param e History Event
     */
    public void appendHistoryEvent(HistoryEvent e) {
        if (this.events == null) {
            this.events = new HashMap<>();
            List<Player> playerList = this.database.getPlayerList();
            for (Player p : playerList) {
                List<HistoryEvent> l = new LinkedList<>();
                this.events.put(p.getId(), l);
                applyHistoryPlayerToSelection(p.nameProperty(), p.getId(), p.getColor());
            }
            List<HistoryEvent> k = new LinkedList<>();
            this.events.put(-1, k);
        }
        this.events.get(-1).add(e);
        this.events.get(e.playerId).add(e);
        displayHistoryEvent(e);
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        addListeners();
        createHistoryPlayerSelectionPopOver();
        applyHistoryPlayerToSelection(null, -1, "lightgray");
    }

    private void addListeners() {
        // Ensures that chat scrolls automatically in order to display the newest messages at the bottom
        historyDisplay.heightProperty().addListener(observable -> historyScrollPane.setVvalue(1D));

        // Listens for new received events to be displayed
        ReceivedWrapperHandler.getInstance().getGameMessageHandler().historyEventProperty().addListener((observable, previousEvent, currentEvent) -> appendHistoryEvent(currentEvent));
    }

    /**
     * Displays the history of every player
     * @param e History Event
     */
    private void displayHistoryEvent(HistoryEvent e) {
        if (targetID == -1) {
            String player = database.getPlayerById(e.playerId).getName();
            String color = database.getPlayerById(e.playerId).getColor();
            createHistoryBubble(player, e.move, color);
        } else {
            if (targetID == e.playerId) {
                String player = database.getPlayerById(e.playerId).getName();
                String color = database.getPlayerById(e.playerId).getColor();
                createHistoryBubble(player, e.move, color);
            }
        }
    }

    /**
     * Creates a PopOver containing a selection of all players
     */
    private void createHistoryPlayerSelectionPopOver() {
        popOverContent = new VBox();
        popOverContent.setId("popOverContent");
        popOverContent.setCursor(Cursor.DEFAULT);
        historySelectedPlayerPopOver = new PopOver(popOverContent);
        historySelectedPlayerPopOver.setDetachable(false);
        historySelectedPlayerPopOver.setArrowLocation(PopOver.ArrowLocation.BOTTOM_CENTER);
        historySelectedPlayer.setOnMouseClicked(mouseEvent -> historySelectedPlayerPopOver.show(historySelectedPlayer));
    }

    /**
     * Creates a button displaying the players name and color and adds it to the PopOver selection.
     *
     * @param nameProperty players name as property or null to add the "All" button
     * @param id players id
     */
    private void applyHistoryPlayerToSelection(StringProperty nameProperty, int id, String color) {
        Button selectedPlayer = new Button();
        if (nameProperty == null) selectedPlayer.setText("All");
        else selectedPlayer.textProperty().bind(nameProperty);
        selectedPlayer.setStyle("-fx-background-color: " + color);
        selectedPlayer.getStyleClass().add("filterOptionButton");
        selectedPlayer.setId(String.valueOf(id));
        selectedPlayer.setCursor(Cursor.HAND);
        selectedPlayer.setOnAction(actionEvent -> {
            historySelectedPlayer.textProperty().unbind();
            if (events != null) {
                if (nameProperty == null) {
                    historySelectedPlayer.setText("All");
                    targetID = -1;
                } else {
                    historySelectedPlayer.textProperty().bind(nameProperty);
                    targetID = id;
                }
                clearView();
                displaySelectedPlayer();
            }
            historySelectedPlayerPopOver.hide();
            historySelectedPlayer.setStyle("-fx-background-color: " + color);
        });
        popOverContent.getChildren().add(selectedPlayer);
    }

    /**
     * Creates and adds a history bubble, containing event/move and author
     *
     * @param playerName      author's name to be displayed above history bubble
     * @param move            played moves to be displayed in the bubble
     * @param color           history bubbles background color
     */
    private void createHistoryBubble(String playerName, String move, String color) {
        // Create components
        Label pId = new Label(playerName);
        Text m = new Text(move);
        TextFlow historyBubble = new TextFlow(m);
        VBox historyMessageContainer = new VBox();

        // Set style
        historyBubble.setStyle("-fx-background-color: " + color);
        historyBubble.getStyleClass().add("historyTextFlow");

        // Add to History
        historyMessageContainer.getChildren().addAll(pId, historyBubble);
        historyDisplay.getChildren().add(historyMessageContainer);
    }

    /**
     * Clears the display view
     */
    private void clearView() {
        historyDisplay.getChildren().clear();
    }

    /**
     * Displays the history events of one specific player
     */
    private void displaySelectedPlayer() {
        List<HistoryEvent> e = events.get(targetID);
        if(e.size() != 0) {
            for (HistoryEvent historyEvent : e) {
                createHistoryBubble(database.getPlayerById(historyEvent.playerId).getName(), historyEvent.move, database.getPlayerById(historyEvent.playerId).getColor());
            }
        }
    }
}

