package de.lmu.sep.sephphh.client.model;

import de.lmu.sep.sephphh.client.viewModel.mainStage.board.TileFactory;
import de.lmu.sep.sephphh.client.viewModel.mainStage.board.TileFactoryAI;
import de.lmu.sep.sephphh.shared.BoardName;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.communication.AnimationType;
import de.lmu.sep.sephphh.shared.map.wrapper.Field;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.LinkedList;
import java.util.List;


/**
 * Data model containing mostly properties, which hold relevant connection and game information.
 *
 * @author Oliver Kühle, Mario Sögtrop, Sara Ruckstuhl
 */
public class Database {

    private static Database singleton = null;

    /**
     * Gets or generates a new singleton instance of Database
     *
     * @return Instance of Database
     */
    public static Database getInstance() {
        return singleton == null ? singleton = new Database() : singleton;
    }

    /**
     * Resets the Database by replacing the singleton with a new Database class
     */
    public void resetInstance() {
        singleton = new Database();
    }


    /**
     * ObjectProperty holding the current active game phase.
     */
    private final ObjectProperty<GamePhase> gamePhase = new SimpleObjectProperty<>();

    public ObjectProperty<GamePhase> gamePhaseProperty() {
        return gamePhase;
    }

    public GamePhase getGamePhase() {
        return gamePhase.get();
    }

    public void setGamePhase(GamePhase gamePhase) {
        this.gamePhase.set(gamePhase);
    }

    public enum GamePhase {
        /**
         * Gets set by an 'ActivePhase' message with "phase: 0" as body
         */
        SetupPhase,
        /**
         * Gets set by an 'ActivePhase' message with "phase: 1" as body
         */
        UpgradePhase,
        /**
         * Gets set by an 'ActivePhase' message with "phase: 2" as body
         */
        ProgrammingPhase,
        /**
         * Gets set by an 'ActivePhase' message with "phase: 3" as body
         */
        ActivationPhase
    }


    /**
     * Property that hold the client's hand cards (mostly 9).
     */
    private final ListProperty<Card> programmingCardsInHand = new SimpleListProperty<>(FXCollections.observableArrayList());

    /**
     * @return the property holding the client's hand cards
     */
    public ListProperty<Card> programmingCardsInHandProperty() {
        return programmingCardsInHand;
    }

    /**
     * @return the client's hand cards
     *
     * @see #programmingCardsInHandProperty()
     */
    public ObservableList<Card> getProgrammingCardsInHand() {
        return programmingCardsInHand.get();
    }


    private final IntegerProperty myId = new SimpleIntegerProperty(-1);

    public IntegerProperty myIdProperty() {
        return myId;
    }

    public int getMyId() {
        return myId.get();
    }

    public void setMyId(int myId) {
        this.myId.set(myId);
    }


    private final IntegerProperty myEnergy = new SimpleIntegerProperty(5);

    public IntegerProperty myEnergyProperty() {
        return myEnergy;
    }

    public int getMyEnergy() {
        return myEnergy.get();
    }

    public void setMyEnergy(int myEnergy) {
        this.myEnergy.set(myEnergy);
    }


    private final StringProperty selectedBoardName = new SimpleStringProperty();

    public StringProperty selectedBoardNameProperty() {
        return selectedBoardName;
    }

    public void setSelectedBoardName(String selectedBoardName) {
        this.selectedBoardName.set(selectedBoardName);
    }


    private final ObjectProperty<List<List<List<Field>>>> gameBoard = new SimpleObjectProperty<>();

    public ObjectProperty<List<List<List<Field>>>> gameBoardProperty() {
        return gameBoard;
    }

    public List<List<List<Field>>> getGameBoard() {
        return gameBoard.get();
    }

    public void setGameBoard(List<List<List<Field>>> gameBoard) {
        this.gameBoard.set(gameBoard);
    }


    private final ListProperty<BoardName> availableMaps = new SimpleListProperty<>(FXCollections.observableArrayList());

    public ListProperty<BoardName> availableMapsProperty() {
        return availableMaps;
    }

    public void setAvailableMaps(ObservableList<BoardName> availableMaps) {
        this.availableMaps.set(availableMaps);
    }


    private final ObjectProperty<AnimationType> currentAnimation = new SimpleObjectProperty<>();

    public ObjectProperty<AnimationType> currentAnimationProperty() {
        return currentAnimation;
    }

    public void setCurrentAnimation(AnimationType currentAnimation) {
        this.currentAnimation.set(currentAnimation);
    }


    private final BooleanProperty turnActive = new SimpleBooleanProperty(false);

    /**
     * @return boolean property that is holding track of if it is the client's turn
     */
    public BooleanProperty turnActiveProperty() {
        return turnActive;
    }

    /**
     * Sets the value of the boolean property holding track of if it is the client's turn
     *
     * @param turnActive true if it is the client's turn
     */
    public void setTurnActive(boolean turnActive) {
        this.turnActive.set(turnActive);
    }


    private final ObjectProperty<Player> playerWhoWon = new SimpleObjectProperty<>();

    public ObjectProperty<Player> playerWhoWonProperty() {
        return playerWhoWon;
    }

    public Player getPlayerWhoWon() {
        return playerWhoWon.get();
    }

    public void setPlayerWhoWon(int clientID) {
        this.playerWhoWon.set(getPlayerById(clientID));
    }


    private final ListProperty<Card> upgradeShopContent = new SimpleListProperty<>(FXCollections.observableArrayList());

    public ListProperty<Card> upgradeShopContentProperty() {
        return upgradeShopContent;
    }

    public ObservableList<Card> getUpgradeShopContent() {
        return upgradeShopContent.get();
    }


    private final ObjectProperty<Player> playerWhoseTurnItIs = new SimpleObjectProperty<>();

    public ObjectProperty<Player> playerWhoseTurnItIsProperty() {
        return playerWhoseTurnItIs;
    }

    public Player getPlayerWhoseTurnItIs() {
        return playerWhoseTurnItIs.get();
    }

    public void setPlayerWhoseTurnItIs(Player playerWhoseTurnItIs) {
        this.playerWhoseTurnItIs.set(playerWhoseTurnItIs);
    }


    private final IntegerProperty currentRegister = new SimpleIntegerProperty();

    public IntegerProperty currentRegisterProperty() {
        return currentRegister;
    }

    public int getCurrentRegister() {
        return currentRegister.get();
    }

    public void setCurrentRegister(int currentRegister) {
        this.currentRegister.set(currentRegister);
    }


    private final IntegerProperty currentCheckpoint = new SimpleIntegerProperty();

    /**
     * @return property containing the client's last reached checkpoint id
     */
    public IntegerProperty currentCheckpointProperty() {
        return currentCheckpoint;
    }

    /**
     * @param currentCheckpoint client's last reached checkpoint id
     */
    public void setCurrentCheckpoint(int currentCheckpoint) {
        this.currentCheckpoint.set(currentCheckpoint);
    }


    private final ListProperty<TileFactory.Checkpoint> checkpoints = new SimpleListProperty<>(FXCollections.observableArrayList());

    public ListProperty<TileFactory.Checkpoint> checkpointsProperty() {
        return checkpoints;
    }

    public ObservableList<TileFactory.Checkpoint> getCheckpoints() {
        return checkpoints.get();
    }


    private final ListProperty<TileFactoryAI.Checkpoint> checkpointsAI = new SimpleListProperty<>(FXCollections.observableArrayList());

    public ListProperty<TileFactoryAI.Checkpoint> checkpointsAIProperty() {
        return checkpointsAI;
    }

    public ObservableList<TileFactoryAI.Checkpoint> getCheckpointsAI() {
        return checkpointsAI.get();
    }


    private final ListProperty<Card> availableDamageCards = new SimpleListProperty<>(FXCollections.observableArrayList());

    /**
     * @return list property holding the available damage cards from which 1+ are to be selected
     */
    public ListProperty<Card> availableDamageCardsProperty() {
        return availableDamageCards;
    }

    /**
     * @return available damage cards from which 1+ are to be selected
     */
    public ObservableList<Card> getAvailableDamageCards() {
        return availableDamageCards.get();
    }


    private int damageCardAmountToChoose = 0;

    public int getDamageCardAmountToChoose() {
        return damageCardAmountToChoose;
    }

    public void setDamageCardAmountToChoose(int damageCardAmountToChoose) {
        this.damageCardAmountToChoose = damageCardAmountToChoose;
    }


    private int neededCheckpointsToWin = 0;

    public int getNeededCheckpointsToWin() {
        return neededCheckpointsToWin;
    }

    public void setNeededCheckpointsToWin(int neededCheckpointsToWin) {
        this.neededCheckpointsToWin = neededCheckpointsToWin;
    }


    private int currentTurn = 0;

    /**
     * @return the current register number
     */
    public int getCurrentTurn() {
        return currentTurn;
    }

    /**
     * @param currentTurn the current register number
     */
    public void setCurrentTurn(int currentTurn) {
        this.currentTurn = currentTurn;
    }


    private String aiDifficulty;

    public String getAiDifficulty() {
        return aiDifficulty;
    }

    public void setAiDifficulty(String aiDifficulty) {
        this.aiDifficulty = aiDifficulty;
    }


    private final Card[] selectedCards = new Card[5];

    /**
     * @return cards that are inserted in a register
     */
    public Card[] getSelectedCards() {
        return selectedCards;
    }


    private final ObjectProperty<Player> myPlayer = new SimpleObjectProperty<>();

    public ObjectProperty<Player> myPlayerProperty() {
        return myPlayer;
    }

    public Player getMyPlayer() {
        return myPlayer.get();
    }


    private final ListProperty<Player> playerList = new SimpleListProperty<>(FXCollections.observableArrayList());

    public ListProperty<Player> playerListProperty() {
        return playerList;
    }

    public ObservableList<Player> getPlayerList() {
        return playerList.get();
    }


    /**
     * Creates a new Player and add it to the playerList
     *
     * @param id     id of new player to be added
     * @param name   name of new player to be added
     * @param figure figure of new player to be added
     */
    public void addPlayer(int id, String name, int figure) {
        Player newPlayer = new Player(id, name, figure);
        if (id == myId.get()) myPlayer.set(newPlayer);
        playerList.add(newPlayer);
    }

    /**
     * Searches in the playerList for the player with the given id.
     *
     * @param id id of player who should be returned
     * @return wanted player with given id
     */
    public Player getPlayerById(int id) {
        return playerList.stream().filter(p -> p.getId() == id).findAny().orElse(null);
    }

    /**
     * Reacts on the action "Remove" of a 'ConnectionUpdate' Message and removes the player from playerList
     *
     * @param clientID Client to be removed
     */
    public void removePlayer(int clientID) {
        playerList.remove(getPlayerById(clientID));
    }

    /**
     * @return list of all coordinates that players have robots standing on
     */
    public LinkedList<Coordinates> getAllRobotCoordinates() {
        LinkedList<Coordinates> allRobotCoordinateList = new LinkedList<>();
        for (Player player : playerList) {
            allRobotCoordinateList.add(player.getRobotCoordinates());
        }
        return allRobotCoordinateList;
    }
}
