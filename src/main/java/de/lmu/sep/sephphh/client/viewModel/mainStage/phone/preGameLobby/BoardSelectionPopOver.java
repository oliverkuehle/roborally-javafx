package de.lmu.sep.sephphh.client.viewModel.mainStage.phone.preGameLobby;

import de.lmu.sep.sephphh.client.communication.MessageSender;
import de.lmu.sep.sephphh.shared.BoardName;
import javafx.collections.ObservableList;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import org.controlsfx.control.PopOver;

import java.util.ArrayList;

/**
 * PopOver containing all board from the available boards list, as buttons.
 * The buttons are sorted by difficulty (Easy, Intermediate, Advanced, Robots.Must.Die)
 *
 * @author Oliver Kühle
 */
public class BoardSelectionPopOver extends PopOver {

    private final VBox vBox = new VBox();
    private final ArrayList<BoardName> availableBoardNames;
    private final MessageSender messageSender = MessageSender.getInstance();

    public BoardSelectionPopOver(ObservableList<BoardName> availableBoardNames) {
        this.availableBoardNames = new ArrayList<>(availableBoardNames);
        vBox.setPrefWidth(280);
        vBox.setId("boardSelectionVBox");

        addEasyBoards();
        addIntermediateBoards();
        addAdvancedBoards();
        addRobotsMustDieBoards();

        setDetachable(false);
        setAutoHide(true);
        setArrowLocation(PopOver.ArrowLocation.TOP_CENTER);
        setContentNode(vBox);
    }

    private void addEasyBoards() {
        FlowPane easyBoards = new FlowPane();
        easyBoards.getStyleClass().add("boardSelectionFlowPane");

        for (BoardName board : availableBoardNames) {
            if (board.equals(BoardName.Fractionation)) break;
            easyBoards.getChildren().add(createButton(board, "easyBoardsButton"));
        }

        availableBoardNames.removeIf(board -> availableBoardNames.indexOf(board) < availableBoardNames.indexOf(BoardName.Fractionation));
        Label label = new Label("Easy boards:");
        label.getStyleClass().addAll("boardSelectionLabel", "easyBoardsLabel");
        vBox.getChildren().addAll(label, easyBoards);
    }

    private void addIntermediateBoards() {
        FlowPane intermediateBoard = new FlowPane();
        intermediateBoard.getStyleClass().add("boardSelectionFlowPane");

        for (BoardName board : availableBoardNames) {
            if (board.equals(BoardName.Twister)) break;
            intermediateBoard.getChildren().add(createButton(board, "intermediateBoardButton"));
        }

        availableBoardNames.removeIf(board -> availableBoardNames.indexOf(board) < availableBoardNames.indexOf(BoardName.Twister));
        Label label = new Label("Intermediate boards:");
        label.getStyleClass().addAll("boardSelectionLabel", "intermediateBoardsLabel");
        vBox.getChildren().addAll(label, intermediateBoard);
    }

    private void addAdvancedBoards() {
        FlowPane advancedBoards = new FlowPane();
        advancedBoards.getStyleClass().add("boardSelectionFlowPane");

        for (BoardName board : availableBoardNames) {
            if (board.equals(BoardName.DeathTrap)) break;
            advancedBoards.getChildren().add(createButton(board, "advancedBoardButton"));
        }

        availableBoardNames.removeIf(board -> availableBoardNames.indexOf(board) < availableBoardNames.indexOf(BoardName.DeathTrap));
        Label label = new Label("Advanced boards:");
        label.getStyleClass().addAll("boardSelectionLabel", "advancedBoardsLabel");
        vBox.getChildren().addAll(label, advancedBoards);
    }

    private void addRobotsMustDieBoards() {
        FlowPane robotsMustDieBoards = new FlowPane();
        robotsMustDieBoards.getStyleClass().add("boardSelectionFlowPane");
        availableBoardNames.forEach(board -> robotsMustDieBoards.getChildren().add(createButton(board, "robotsMustDieBoardButton")));
        Label label = new Label("Robots. must. die. boards:");
        label.getStyleClass().addAll("boardSelectionLabel", "robotsMustDieBoardsLabel");
        vBox.getChildren().addAll(label, robotsMustDieBoards);
    }

    private Button createButton(BoardName board, String styleclass) {
        Button button = new Button(board.name());
        button.setCursor(Cursor.HAND);

        button.getStyleClass().addAll(styleclass, "boardButton");
        button.setOnAction(event -> {
            messageSender.sendMapSelected(board);
            this.hide();
        });
        button.setOnMouseEntered(mouseEvent -> BoardPreviewController.setPreviewImageProperty(board.name()));
        button.setOnMouseExited(mouseEvent -> BoardPreviewController.setPreviewImageProperty(null));
        return button;
    }
}

