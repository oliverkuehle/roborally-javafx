package de.lmu.sep.sephphh.client.viewModel.mainStage.phone.preGameLobby;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.model.Player;
import de.lmu.sep.sephphh.client.communication.MessageSender;
import de.lmu.sep.sephphh.shared.BoardName;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.Objects;
import java.util.ResourceBundle;

/**
 * ViewModel for the PreGameLobby View
 *
 * @author  Mario Sögtrop, Oliver Kühle
 */
public class PreGameLobbyControllerAI implements Initializable {

    @FXML private VBox otherPlayers;
    @FXML private ImageView myRobotIcon;
    @FXML private CheckBox myReadyState;
    @FXML private Label myName;
    @FXML private Button selectMapButton;
    private final MessageSender messageSender = MessageSender.getInstance();
    private final Database database = Database.getInstance();
    private boolean isMapSelected;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        addListener();
    }

    private void addListener() {
        // Adds or removes a player from the lobby view.
        database.playerListProperty().addListener((ListChangeListener<Player>) change -> {
            while (change.next()) {
                if (change.wasAdded()) addPlayer(change.getAddedSubList().get(0));
                else if (change.wasRemoved()) removePlayer(change.getRemoved().get(0));
            }
        });

        // Once the available map names are available, create the overview which gets shown when the map selection button is clicked
        database.availableMapsProperty().addListener((observableValue, old, availableBoardNames) -> {
            createBoardSelectionPopOver(availableBoardNames);
            selectMapButton.setDisable(false);
            if (!isMapSelected) selectMapButton.setText("You may select the map!");
        });

        // Once map is selection, the map selection button is permanently disabled & the selected map name is displayed
        database.selectedBoardNameProperty().addListener((observableValue, old, selectedBoard) -> {
            isMapSelected = true;
            selectMapButton.setText("The selected board is: " + selectedBoard);
        });
    }

    /**
     * Adds a player to the lobby.
     * @param player player to be added to the lobby view
     */
    private void addPlayer(Player player) {
        if (player.equals(database.getMyPlayer())) addMyself(player);
        else addDifferentPlayer(player);
    }

    /**
     * Adds the client's player's information to the lobby view.
     * Sets the events for when the ready state gets changed.
     * @param player the client's player
     */
    private void addMyself(Player player) {
        myRobotIcon.setImage(new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/robots/robot"+ player.getRobotFigure() +"_side.png")).toString()));
        myReadyState.setOnAction(mouseEvent -> messageSender.sendSetStaus(myReadyState.isSelected()));
        myReadyState.selectedProperty().bind(player.isReadyProperty());
        myReadyState.selectedProperty().addListener((observableValue, old, readyState) -> {
            myName.setText(readyState ? "You are ready!" : "You are not ready!");
            if (!readyState && !selectMapButton.isDisable()) {
                selectMapButton.setDisable(true);
                if (!isMapSelected) selectMapButton.setText("The map has not been selected yet.");
            }
        });
    }

    /**
     * Adds players, that are not the client's player, to the lobby view.
     * Sets the events for when the ready state gets changed.
     * @param player the client's player
     */
    private void addDifferentPlayer(Player player) {
        HBox playerInfo = new HBox();
        playerInfo.setPadding(new Insets(0, 0, 0, 20));
        playerInfo.setId(String.valueOf(player.getId()));
        playerInfo.getStyleClass().addAll("otherPlayersReadyState");

        ImageView robotIcon = new ImageView(new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/robots/robot"+ player.getRobotFigure() +"_side.png")).toString()));
        robotIcon.setPreserveRatio(true);
        robotIcon.setFitWidth(50);

        Label playerName = new Label(player.getName() + " is not ready!");
        playerName.getStyleClass().add("futuraFontItalic");

        CheckBox checkBox = new CheckBox();
        checkBox.setMouseTransparent(true);
        checkBox.selectedProperty().bind(player.isReadyProperty());
        checkBox.selectedProperty().addListener((observableValue, old, readyState) ->
                playerName.setText(player.getName() + (readyState ? " is ready!" : " is not ready!")));

        playerInfo.getChildren().addAll(robotIcon, checkBox, playerName);
        otherPlayers.getChildren().add(playerInfo);
    }

    /**
     * Removes a player from the lobby view.
     * @param player player to be removed
     */
    private void removePlayer(Player player) {
        otherPlayers.getChildren().remove(otherPlayers.lookup("#"+player.getId()));
    }

    /**
     * Creates a PopOver containing buttons for each board.
     * @param availableMapNames list of available board names
     */
    private void createBoardSelectionPopOver(ObservableList<BoardName> availableMapNames) {
        BoardSelectionPopOver mapSelection = new BoardSelectionPopOver(availableMapNames);
        selectMapButton.setOnAction(event -> mapSelection.show(selectMapButton));
    }

}
