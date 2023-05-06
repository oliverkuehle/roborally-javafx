package de.lmu.sep.sephphh.client.viewModel.mainStage.phone.preGameLobby;

import de.lmu.sep.sephphh.client.model.Database;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.net.URL;
import java.util.Objects;
import java.util.ResourceBundle;

/**
 * ViewModel for the preview of the board while in the preGameLobby
 *
 * @author Oliver Kühle
 */
public class BoardPreviewController implements Initializable {

    @FXML
    private ImageView previewImage;
    private static final StringProperty previewImageProperty = new SimpleStringProperty();
    private final Database database = Database.getInstance();
    private Image selectedMap = null;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        Platform.runLater(() -> {
            previewImage.fitWidthProperty().bind(previewImage.getScene().widthProperty().multiply(0.65).divide(1.3));
            previewImage.fitHeightProperty().bind(previewImage.getScene().heightProperty().divide(1.3));
        });

        previewImageProperty.addListener((observableValue, old, boardToBePreviewed) -> previewImage.setImage(boardToBePreviewed == null ? selectedMap : loadBoardPreview(boardToBePreviewed)));

        database.selectedBoardNameProperty().addListener((observable, oldValue, selectedMap) -> {
            this.selectedMap = loadBoardPreview(selectedMap);
            setPreviewImageProperty(selectedMap);
        });
    }

    public static void setPreviewImageProperty(String previewImageProperty) {
        BoardPreviewController.previewImageProperty.set(previewImageProperty);
    }

    private Image loadBoardPreview(String board) {
        Image image;
        String boardUrl = "/de/lmu/sep/sephphh/client/assets/boards/boardPreviewImages/" + board;
        if (getClass().getResource(boardUrl + ".jpg") != null) {
            image = new Image(Objects.requireNonNull(getClass().getResource(boardUrl + ".jpg")).toString());
        }
        else {
            image = new Image(Objects.requireNonNull(getClass().getResource(boardUrl + ".png")).toString());
        }
        return image;
    }
}
