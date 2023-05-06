package de.lmu.sep.sephphh.client.viewModel;

import de.lmu.sep.sephphh.client.viewModel.jfxApplication.PrimaryStage;
import de.lmu.sep.sephphh.client.viewModel.jfxApplication.PrimaryStageAI;
import de.lmu.sep.sephphh.client.model.GlobalOptions;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * ViewModel for the Tutorial
 *
 * @author Sara Ruckstuhl, Luise Donat
 */

public class TutorialController {
    @FXML
    private ImageView tutorialSlide;
    @FXML
    private Button nextButton;
    @FXML
    private Button backButton;
    private final Image slide1 = new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/tutorial/Start.png")).toString());
    private final Image slide2 = new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/tutorial/starting_points.png")).toString());
    private final Image slide3 = new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/tutorial/upgrade.png")).toString());
    private final Image slide4 = new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/tutorial/programming.png")).toString());
    private final Image slide5 = new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/tutorial/scaling.png")).toString());
    private final List<Image> slideImages = new ArrayList<>(Arrays.asList(slide1, slide2, slide3, slide4, slide5));
    private final GlobalOptions globalOptions = GlobalOptions.getInstance();


    @FXML
    private void onMainMenuClicked() {
        if (globalOptions.isAi()) PrimaryStageAI.loadMainMenu();
        else PrimaryStage.loadMainMenu();
    }

    @FXML
    private void onNextButtonClicked() {
        Image currentImage = tutorialSlide.getImage();
        int currentIndex = slideImages.indexOf(currentImage);
        if (currentIndex == -1) currentIndex = 0;
        if (currentIndex + 1 < slideImages.size()) {
            tutorialSlide.setImage(slideImages.get(currentIndex + 1));
            if (currentIndex + 1 >= slideImages.size() - 1) {
                nextButton.setText("Done");
                nextButton.setOnAction(actionEvent -> onMainMenuClicked());
            } else backButton.setDisable(false);
        }
    }

    @FXML
    private void onBackButtonClicked() {
        Image currentImage = tutorialSlide.getImage();
        int currentIndex = slideImages.indexOf(currentImage);
        if (currentIndex - 1 >= 0) {
            tutorialSlide.setImage(slideImages.get(currentIndex - 1));
            if (currentIndex - 1 <= 0) {
                backButton.setDisable(true);
            } else if (currentIndex - 1 < slideImages.size() - 1) {
                nextButton.setText("Next >");
                nextButton.setOnAction(actionEvent -> onNextButtonClicked());
            }
        }
    }
}
