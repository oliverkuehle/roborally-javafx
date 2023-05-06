package de.lmu.sep.sephphh.client.model;

import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.Coordinates;
import de.lmu.sep.sephphh.shared.Orientation;
import de.lmu.sep.sephphh.shared.Rotation;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableSet;

import java.util.ArrayList;
import java.util.List;


/**
 * Data model that represents one player and holds all it's information (id, position, cards ...)
 *
 * @author Oliver Kühle
 */
public class Player {
    private final int id;
    private final StringProperty name = new SimpleStringProperty();
    private final String color;
    private final int robotFigure;
    private boolean isRearLaserActive = false;
    private final ObjectProperty<Orientation> robotOrientation = new SimpleObjectProperty<>();
    private final ObjectProperty<Coordinates> robotCoordinates = new SimpleObjectProperty<>();
    private final BooleanProperty isReady = new SimpleBooleanProperty(false);
    private final BooleanProperty isMyTurn = new SimpleBooleanProperty(false);
    private final BooleanProperty isRebooting = new SimpleBooleanProperty();
    private final ListProperty<Card> insertedProgrammingSticks = new SimpleListProperty<>(FXCollections.observableArrayList());
    private final ListProperty<Card> upgradeSticks = new SimpleListProperty<>(FXCollections.observableArrayList());
    private final IntegerProperty reachedCheckpoints = new SimpleIntegerProperty(0);
    private final IntegerProperty energyAmount = new SimpleIntegerProperty(5);
    private final SetProperty<Integer> filledRegisterNumbers = new SimpleSetProperty<>(FXCollections.observableSet());


    public Player(int id, String name, int robotFigure) {
        this.id = id;
        this.name.set(name);
        this.robotFigure = robotFigure;
        final ArrayList<String> availableColors = new ArrayList<>(List.of("#F0B083", "#ABBDF5", "#A2E3AA", "#E1DDA3", "#A4DCEF", "#EA96B3"));
        this.color = availableColors.get(robotFigure);
    }


    // GETTER & SETTER

    public int getId() {
        return id;
    }

    public StringProperty nameProperty() {
        return name;
    }

    public String getName() {
        return name.get();
    }

    public void setName(String name) {
        this.name.set(name);
    }

    public int getRobotFigure() {
        return robotFigure;
    }

    public String getColor() {
        return color;
    }

    public ObjectProperty<Coordinates> robotCoordinatesProperty() {
        return robotCoordinates;
    }

    public Coordinates getRobotCoordinates() {
        return robotCoordinates.get();
    }

    public void setRobotCoordinates(Coordinates robotCoordinates) {
        this.robotCoordinates.set(robotCoordinates);
    }

    public void rotate(Rotation rotation) {
        robotOrientation.set(
                rotation.equals(Rotation.clockwise)
                        ? Orientation.getRight(robotOrientation.get())
                        : Orientation.getLeft(robotOrientation.get())
        );
    }

    public BooleanProperty isMyTurnProperty() {
        return isMyTurn;
    }

    public void setIsMyTurn(boolean isMyTurn) {
        this.isMyTurn.set(isMyTurn);
    }

    public BooleanProperty isReadyProperty() {
        return isReady;
    }

    public void setIsReady(boolean isReady) {
        this.isReady.set(isReady);
    }

    public ObjectProperty<Orientation> robotOrientationProperty() {
        return robotOrientation;
    }

    public void setRobotOrientation(Orientation robotOrientation) {
        this.robotOrientation.set(robotOrientation);
    }

    public BooleanProperty isRebootingProperty() {
        return isRebooting;
    }

    public void setIsRebooting(boolean isRebooting) {
        this.isRebooting.set(isRebooting);
    }

    public ListProperty<Card> insertedProgrammingSticksProperty() {
        return insertedProgrammingSticks;
    }

    public ObservableList<Card> getInsertedProgrammingSticks() {
        return insertedProgrammingSticks.get();
    }

    public ListProperty<Card> ownedUpgradeSticksProperty() {
        return upgradeSticks;
    }

    public ObservableList<Card> getUpgradeSticks() {
        return upgradeSticks.get();
    }

    public boolean isRearLaserActive() {
        return isRearLaserActive;
    }

    public void setRearLaserActive(boolean rearLaserActive) {
        this.isRearLaserActive = rearLaserActive;
    }

    public IntegerProperty reachedCheckpointsProperty() {
        return reachedCheckpoints;
    }

    public int getReachedCheckpoints() {
        return reachedCheckpoints.get();
    }

    public void setReachedCheckpoints(int reachedCheckpoints) {
        this.reachedCheckpoints.set(reachedCheckpoints);
    }

    public IntegerProperty energyAmountProperty() {
        return energyAmount;
    }

    public void setEnergyAmount(int energyAmount) {
        this.energyAmount.set(energyAmount);
    }

    public SetProperty<Integer> filledRegisterNumbersProperty() {
        return filledRegisterNumbers;
    }

    public ObservableSet<Integer> getFilledRegisterNumbers() {
        return filledRegisterNumbers.get();
    }
}

