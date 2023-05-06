package de.lmu.sep.sephphh.client.viewModel.mainStage.board;

import javafx.animation.PauseTransition;
import javafx.beans.binding.DoubleBinding;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Cursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;

import java.net.URL;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Random;
import java.util.ResourceBundle;

/**
 * ViewModel for the tic-tac-toe Easter egg which is on the right side of the desk
 *
 * @author Oliver Kühle
 */
public class TicTacToeController implements Initializable {

    @FXML private GridPane ticTacToeGrid;
    @FXML private ImageView gridImage;
    @FXML private ImageView victoryLine;
    private int[][] grid = new int[3][3];
    private final Random random = new Random();
    private boolean isXTurn;
    private int cellsFilled = 0;
    private final ArrayList<Cell> cells = new ArrayList<>();
    private int xCounter = 0, oCounter = 0;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        gridImage.fitWidthProperty().bind(ticTacToeGrid.widthProperty().multiply(0.78));
        gridImage.fitHeightProperty().bind(ticTacToeGrid.heightProperty().multiply(0.713));
        victoryLine.fitWidthProperty().bind(ticTacToeGrid.widthProperty().multiply(0.733));
        victoryLine.fitHeightProperty().bind(ticTacToeGrid.heightProperty().multiply(0.266));

        DoubleBinding cellWidth = ticTacToeGrid.widthProperty().multiply(0.193);
        DoubleBinding cellHeight = ticTacToeGrid.heightProperty().multiply(0.193);
        for (int i = 1; i < 10; i++) {
            Cell cell = new Cell((ImageView) ticTacToeGrid.getChildren().get(i), i-1);
            cell.image.fitWidthProperty().bind(cellWidth);
            cell.image.fitHeightProperty().bind(cellHeight);
            cells.add(cell);
        }

        victoryLine.setVisible(false);
    }

    private void resetGame() {
        PauseTransition waitTillRestart = new PauseTransition(Duration.seconds(3));
        waitTillRestart.setOnFinished(event -> {
            victoryLine.setVisible(false);
            victoryLine.setScaleX(1);
            victoryLine.setTranslateX(0);
            victoryLine.setTranslateY(0);
            cells.forEach(Cell::reset);
            cellsFilled = 0;
            grid = new int[3][3];
            oCounter = xCounter = 0;
        });
        waitTillRestart.play();
    }

    private class Cell {

        boolean isFilled;
        int x;
        int y;
        int cellIndex;
        ImageView image;

        public Cell(ImageView image, int cellIndex) {
            this.cellIndex = cellIndex;
            this.x = cellIndex % 3;
            this.y = Math.floorDiv(cellIndex, 3);
            this.image = image;
            reset();
        }

        private void reset() {
            image.setCursor(Cursor.HAND);
            isFilled = false;
            image.setImage(null);
            image.setOnMouseClicked(event -> {
                grid[x][y] = isXTurn ? 1 : -1;
                cellsFilled++;
                isFilled = true;
                image.setOnMouseClicked(null);
                image.setCursor(null);
                image.setImage(loadImage(isXTurn));
                if (checkWinningConditions()) resetGame();
                else if (cellsFilled < 9) fillEnemyField();
                else resetGame();
            });
        }
    }

    private void fillEnemyField() {
        isXTurn = !isXTurn;
        Cell freeCell = findFreeCell();
        grid[freeCell.x][freeCell.y] = isXTurn ? 1 : -1;
        freeCell.isFilled = true;
        freeCell.image.setImage(loadImage(isXTurn));
        freeCell.image.setOnMouseClicked(null);
        freeCell.image.setCursor(null);
        cellsFilled++;
        if (checkWinningConditions()) resetGame();
        else if (cellsFilled == 9) resetGame();
        isXTurn = !isXTurn;
    }

    private Cell findFreeCell() {
        Cell cell;
        do {
            cell = cells.get(random.nextInt(cells.size()));
        } while (cell.isFilled);
        return cell;
    }

    private boolean checkWinningConditions() {
        int neededSum = (isXTurn ? 1 : -1) * 3;
        int check = 0;

        // check cols
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                check += grid[x][y];
            }
            if (check == neededSum) {
                victoryLine.setTranslateX((x-1) * ticTacToeGrid.getWidth() * 0.233);
                victoryLine.setRotate(90);
                victoryLine.setVisible(true);
                cells.forEach(cell -> {
                    cell.image.setCursor(null);
                    cell.image.setOnMouseClicked(null);
                });
                return true;
            }
            check = 0;
        }

        // check rows
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                check += grid[x][y];
            }
            if (check == neededSum) {
                victoryLine.setTranslateY((y-1) * ticTacToeGrid.getHeight() * 0.233);
                victoryLine.setRotate(0);
                victoryLine.setVisible(true);
                cells.forEach(cell -> {
                    cell.image.setCursor(null);
                    cell.image.setOnMouseClicked(null);
                });
                return true;
            }
            check = 0;
        }

        // check left-bottom to right-top diagonal
        for (int i = 0; i < 3; i++) {
            check += grid[i][2-i];
        }
        if (check == neededSum) {
            victoryLine.setRotate(-39);
            victoryLine.setScaleX(1.18);
            victoryLine.setVisible(true);
            cells.forEach(cell -> {
                cell.image.setCursor(null);
                cell.image.setOnMouseClicked(null);
            });
            return true;
        }
        check = 0;

        // check left-top to right-bottom diagonal
        for (int i = 0; i < 3; i++) {
            check += grid[i][i];
        }
        if (check == neededSum) {
            victoryLine.setRotate(45);
            victoryLine.setScaleX(1.18);
            victoryLine.setVisible(true);
            cells.forEach(cell -> {
                cell.image.setCursor(null);
                cell.image.setOnMouseClicked(null);
            });
            return true;
        }

        return false;
    }

    private Image loadImage(boolean isX) {
        return new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/ticTacToe/" + (isX ? "X" + xCounter++ : "O" + oCounter++) + ".png")).toString());
    }
}
