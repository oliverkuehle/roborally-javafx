package de.lmu.sep.sephphh.client.viewModel.mainStage;


import de.lmu.sep.sephphh.client.viewModel.jfxApplication.PrimaryStageAI;
import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.model.GlobalOptions;
import de.lmu.sep.sephphh.shared.Card;
import javafx.application.Platform;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.VPos;
import javafx.scene.CacheHint;
import javafx.scene.Cursor;
import javafx.scene.control.ScrollBar;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;


/**
 * ViewModel for DeskController View
 *
 * @author Oliver Kühle
 */
public class DeskControllerAI implements Initializable {

    @FXML
    private GridPane deskContainer;
    @FXML
    private ImageView deskBackground;
    @FXML
    private StackPane deskAndBoard;
    @FXML
    private GridPane ticTacToeField;
    @FXML
    private ImageView boardPreview;
    @FXML
    private ScrollBar horizontalScrollBar;
    @FXML
    private ScrollBar verticalScrollBar;
    private final GlobalOptions globalOptions = GlobalOptions.getInstance();
    private final Database database = Database.getInstance();
    private final DoubleProperty translateXBound = new SimpleDoubleProperty(639);
    private final DoubleProperty translateYBound = new SimpleDoubleProperty(360);
    private double anchorX, anchorY;
    private double layoutX, layoutY;


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        addListenersAndBinding();
        Platform.runLater(this::addZoomingAndScrolling); // Platform.runLater because we need to get the Scene
    }

    private void addListenersAndBinding() {
        // Listeners that wait for game to start
        database.gameBoardProperty().addListener((gameBoard, noGameBoard, selectedGameBoard) -> {

            // Removes game board preview once the game has started.
            deskContainer.getChildren().remove(boardPreview);

            // Adds the tally counter if the player buys 'AdminPrivilege' upgrade card
            database.getMyPlayer().ownedUpgradeSticksProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue.contains(Card.AdminPrivilege)) addTallyCounterToBoard();
            });
        });

        // Binds scrollBars visibility to the setting in the options.
        horizontalScrollBar.visibleProperty().bind(globalOptions.isScrollBarVisibleProperty());
        verticalScrollBar.visibleProperty().bind(globalOptions.isScrollBarVisibleProperty());

        // Binds the tic-tac-toe size to adjust with the desk/scenes size.
        ticTacToeField.layoutXProperty().bind(deskBackground.fitWidthProperty().multiply(0.8828));
        ticTacToeField.layoutYProperty().bind(deskBackground.fitHeightProperty().multiply(0.4046));
        ticTacToeField.prefWidthProperty().bind(deskBackground.fitWidthProperty().divide(18.94));
        ticTacToeField.prefHeightProperty().bind(deskBackground.fitHeightProperty().divide(10.83));
    }

    /**
     * Adds scroll support for:
     * <ul>
     *     <li>mousewheel and touchpad scrolling</li>
     *     <li>mouse dragging</li>
     * </ul>
     * Adds zoom support for:
     * <ul>
     *     <li>touchpad pinch zoom (macOS only)</li>
     *     <li>mousewheel/touchpad scrolling while shortcut key is pressed</li>
     *     <li>key combination: shortcut and +/- keys</li>
     *     <li>slider in options menu</li>
     * </ul>
     */
    private void addZoomingAndScrolling() {
        deskBackground.setCache(true);
        deskBackground.setCacheHint(CacheHint.SCALE);

        // Set desk image to always cover the whole visible scene
        deskBackground.fitWidthProperty().bind(deskBackground.getScene().widthProperty().multiply(2));
        deskBackground.fitHeightProperty().bind(deskBackground.getScene().heightProperty().multiply(2));
        deskBackground.fitWidthProperty().addListener((observableValue, oldWidth, newWidth) -> scroll(0, 0, false));
        deskBackground.fitHeightProperty().addListener((observableValue, oldHeight, newHeight) -> scroll(0, 0, false));

        // On a scrolling event either move the desk or zoom the desk depending on if the shortcut key (windows: control, mac: command) is being pressed
        deskAndBoard.setOnScroll(scrollEvent -> {
            if (scrollEvent.isShortcutDown()) zoom(scrollEvent.getDeltaY() > 0 ? 1.07 : 0.93);
            else scroll(scrollEvent.getDeltaX(), scrollEvent.getDeltaY(), false);
        });

        // Scroll by dragging the desk with the mouse
        deskAndBoard.setOnMousePressed(event -> {
            anchorX = event.getSceneX();
            anchorY = event.getSceneY();
            layoutX = deskAndBoard.getTranslateX();
            layoutY = deskAndBoard.getTranslateY();
            deskAndBoard.setCursor(Cursor.CLOSED_HAND);
        });
        deskAndBoard.setOnMouseDragged(event -> scroll(event.getSceneX() - anchorX, event.getSceneY() - anchorY, true));
        deskAndBoard.setOnMouseReleased(event -> deskAndBoard.setCursor(Cursor.OPEN_HAND));

        // Zoom on zoom event
        deskAndBoard.setOnZoom(zoomEvent -> zoom(zoomEvent.getZoomFactor()));

        // Zoom in/out by pressing the shortcut key (windows: control, mac: command) and the plus/minus key
        deskAndBoard.getScene().getAccelerators().put(new KeyCodeCombination(KeyCode.CLOSE_BRACKET, KeyCombination.SHORTCUT_DOWN), () -> zoom(1.1)); //MacOs
        deskAndBoard.getScene().getAccelerators().put(new KeyCodeCombination(KeyCode.SLASH, KeyCombination.SHORTCUT_DOWN), () -> zoom(0.9)); //MacOs
        deskAndBoard.getScene().getAccelerators().put(new KeyCodeCombination(KeyCode.MINUS, KeyCombination.SHORTCUT_DOWN), () -> zoom(0.9)); //Windows
        deskAndBoard.getScene().getAccelerators().put(new KeyCodeCombination(KeyCode.PLUS, KeyCombination.SHORTCUT_DOWN), () -> zoom(1.1)); //Windows

        // Synchronize the zoom scale with the slider in the options menu
        globalOptions.deskZoomScaleProperty().bindBidirectional(deskAndBoard.scaleXProperty());
        globalOptions.deskZoomScaleProperty().bindBidirectional(deskAndBoard.scaleYProperty());
        globalOptions.deskZoomScaleProperty().addListener((observableValue, oldScale, newScale) -> scroll(0, 0, false)); // ensures that desk image stays in correct location while zooming

        // Ensures that scrollbars always have correct bounds
        horizontalScrollBar.minProperty().bind(translateXBound.multiply(-1));
        horizontalScrollBar.maxProperty().bind(translateXBound);
        horizontalScrollBar.valueProperty().bindBidirectional(deskAndBoard.translateXProperty());
        verticalScrollBar.minProperty().bind(translateYBound.multiply(-1));
        verticalScrollBar.maxProperty().bind(translateYBound);
        verticalScrollBar.valueProperty().bindBidirectional(deskAndBoard.translateYProperty());

        // Calculate beginning translate bounds
        scroll(0, 0, false);
    }

    private void scroll(double deltaX, double deltaY, boolean isScrolledByDrag) {
        double currentX = isScrolledByDrag ? layoutX : deskAndBoard.getTranslateX();
        double currentY = isScrolledByDrag ? layoutY : deskAndBoard.getTranslateY();

        translateXBound.set((deskAndBoard.getWidth() * deskAndBoard.getScaleX() - deskAndBoard.getScene().getWidth()) / 2);
        translateYBound.set((deskAndBoard.getHeight() * deskAndBoard.getScaleY() - deskAndBoard.getScene().getHeight()) / 2);

        deskAndBoard.setTranslateX(Math.max(-translateXBound.get(), Math.min(currentX + deltaX, translateXBound.get())));
        deskAndBoard.setTranslateY(Math.max(-translateYBound.get(), Math.min(currentY + deltaY, translateYBound.get())));
    }

    private void zoom(double zoomFactor) {
        double unboundedScale = deskAndBoard.getScaleX() * zoomFactor;
        double boundedScale = Math.max(0.5, Math.min(unboundedScale, 1.5));
        globalOptions.setDeskZoomScale(boundedScale); //scaleX and scaleY are bound to the deskZoomScale property
    }

    @FXML
    private void onSettingsClicked() {
        PrimaryStageAI.getOptionsStage().show();
    }

    @FXML
    private void onHelpClicked() {
        PrimaryStageAI.getHelpStage().show();
    }

    private void addTallyCounterToBoard() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/de/lmu/sep/sephphh/client/fxmlViews/mainStage/board/tallyCounter.fxml"));
        AnchorPane tallyCounter;
        try {
            tallyCounter = fxmlLoader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        deskContainer.add(tallyCounter, 1, 0);
        GridPane.setValignment(tallyCounter, VPos.BOTTOM);
        GridPane.setHalignment(tallyCounter, HPos.LEFT);
        GridPane.setMargin(tallyCounter, new Insets(0, 0, 35, 0));
    }
}
