package de.lmu.sep.sephphh.shared.map;

import de.lmu.sep.sephphh.client.viewModel.mainStage.board.BoardController;
import de.lmu.sep.sephphh.shared.map.mapCreators.Board;
import de.lmu.sep.sephphh.shared.map.mapCreators.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Main class to create all single boards defined in the main method.
 * @author Mario Sögtrop
 */
public class BoardJSONCreatorMain {

    private static final Logger LOGGER = LogManager.getLogger(BoardController.class);

    public static void main(String[] args) throws Exception {
        List<Board> boardList = new ArrayList<>(Arrays.asList(
                new StartA(),
                new StartB(),
                new OneA(),
                new OneB(),
                new TwoA(),
                new TwoB(),
                new ThreeA(),
                new ThreeB(),
                new FourA(),
                new FourB(),
                new FiveA(),
                new FiveB(),
                new SixA(),
                new SixB()
        ));

        for (Board board : boardList) {
            BoardJSONCreator boardJSONCreator = new BoardJSONCreator(board);
            LOGGER.info("Creating Board " + board.getName() + "...");
            boardJSONCreator.createJSONFile();
        }
    }
}
