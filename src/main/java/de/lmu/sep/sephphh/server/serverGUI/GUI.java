package de.lmu.sep.sephphh.server.serverGUI;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.net.URL;

/**
 * server gui
 *
 * @author Tobias
 */
public class GUI extends Application {

    private ViewModel viewModel;

    public static void createGUI() {
        launch();
    }

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("Main2.fxml"));
        Parent root = fxmlLoader.load();
        viewModel = fxmlLoader.getController();

        Scene scene = new Scene(root);


        //make stage Movable
        root.setOnMousePressed(pressEvent -> root.setOnMouseDragged(dragEvent -> {
            stage.setX(dragEvent.getScreenX() - pressEvent.getSceneX());
            stage.setY(dragEvent.getScreenY() - pressEvent.getSceneY());
        }));

        URL url = getClass().getResource("/de/lmu/sep/sephphh/server/serverGUI/RoboRallyIcon.png");
        assert url != null;
        Image icon = new Image(url.toString());

        stage.getIcons().add(icon);
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        viewModel.onCloseButton();
    }
}
