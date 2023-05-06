package de.lmu.sep.sephphh.client.viewModel.jfxApplication;

import de.lmu.sep.sephphh.client.model.Database;
import de.lmu.sep.sephphh.client.model.GlobalOptions;
import de.lmu.sep.sephphh.client.communication.ConnectionHandler;
import de.lmu.sep.sephphh.client.communication.ReceivedWrapperHandler;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.controlsfx.control.Notifications;

import java.io.IOException;
import java.util.Objects;


/**
 * The JavaFX Application class which creates 3 stages for the main game, the help and options screen
 *
 * @author Oliver Kühle
 */
public class PrimaryStageAI extends Application {

    private static Stage mainStage;
    private static Stage optionsStage;
    private static Stage helpStage;
    private final Image icon = new Image(Objects.requireNonNull(getClass().getResource("/de/lmu/sep/sephphh/client/assets/mainIcon.png")).toString());


    public static void createGUI() {
        launch();
    }

    @Override
    public void start(Stage stage) throws Exception {
        mainStage = stage;

        createMainStage();
        createOptionsStage();
        createHelpStage();

        ReceivedWrapperHandler.getInstance().receivedErrorProperty().addListener((observable, oldValue, errorWrapper) -> showErrorMessage(errorWrapper.getError()));
    }

    /**
     * Creates the main stage and sets the main-menu as scene.
     * Sets minWidth, icons, title, closeRequestEvent, etc...
     * Adds listener which changes scene to the desk view once the client has connected to the server.
     */
    private void createMainStage() {
        mainStage.setScene(loadScene("mainMenu"));
        mainStage.setTitle("RoboRally (Artificial intelligence at work)");
        mainStage.getIcons().add(icon);
        mainStage.setResizable(false);
        mainStage.show();
        mainStage.setMinWidth(650);
        mainStage.setMinHeight(mainStage.getScene().getHeight());
        mainStage.setOnCloseRequest(event -> {
            optionsStage.close();
            helpStage.close();
        });

        Database.getInstance().myIdProperty().addListener((observableValue, noId, myId) -> {
            GlobalOptions.getInstance().serverOptionsReadOnlyProperty().set(true);
            mainStage.setScene(loadScene("mainStage/hiddenSidesPaneAI"));
            mainStage.setResizable(true);
        });
    }

    /**
     * Creates the options stage & scene.
     * Does not show the stage yet.
     */
    private void createOptionsStage() {
        optionsStage = new Stage();
        optionsStage.setScene(loadScene("options"));
        optionsStage.setTitle("Options");
        optionsStage.initModality(Modality.WINDOW_MODAL);
        optionsStage.getIcons().add(icon);
        optionsStage.setAlwaysOnTop(true);
        optionsStage.setResizable(false);
    }

    /**
     * Creates the help stage & scene.
     * Does not show the stage yet.
     */
    private void createHelpStage() {
        helpStage = new Stage();
        helpStage.setScene(loadScene("help"));
        helpStage.setTitle("Help");
        helpStage.initModality(Modality.WINDOW_MODAL);
        helpStage.getIcons().add(icon);
        helpStage.setAlwaysOnTop(true);
    }

    @Override
    public void stop() {
        ConnectionHandler.getInstance().stopConnection();
    }

    /**
     * Loads the tutorial scene fxml file and sets it as the mainStage's content.
     */
    public static void loadTutorialScene() {
        mainStage.setScene(loadScene("tutorial"));
    }

    /**
     * Resets the game and returns to the main menu.
     * Stop the connection to the server, resets all singleton instances and loads the mainMenu.fxml.
     * Adds listener to the new Database instance, which will trigger when a connection has been established and load the game scene.
     */
    public static void loadMainMenu() {
        GlobalOptions.getInstance().serverOptionsReadOnlyProperty().set(false); // enables server-ip/port input in options.

        ConnectionHandler.getInstance().stopConnection();
        ConnectionHandler.getInstance().resetInstance();
        Database.getInstance().resetInstance();
        GlobalOptions.getInstance().resetInstance();

        mainStage.setScene(loadScene("mainMenu"));
        mainStage.setResizable(false);

        // Change scene to game view (desk) once client has connected to the server.
        Database.getInstance().myIdProperty().addListener((observableValue, noId, myId) -> {
            GlobalOptions.getInstance().serverOptionsReadOnlyProperty().set(true);
            mainStage.setScene(loadScene("mainStage/hiddenSidesPaneAI"));
            mainStage.setResizable(true);
        });
    }

    /**
     * Loads a fxml file by using a FXMLLoader and returns a new Scene with the loaded fxml file as content.
     *
     * @param fxmlFile name of the fxml file to be loaded
     * @return loaded Scene ready to be set to a stage
     */
    private static Scene loadScene(String fxmlFile) {
        FXMLLoader fxmlLoader = new FXMLLoader(PrimaryStageAI.class.getResource("/de/lmu/sep/sephphh/client/fxmlViews/" + fxmlFile + ".fxml"));
        try {
            return new Scene(fxmlLoader.load());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Displays an error as a notification PopUp in the right-bottom corner of the stage
     *
     * @param error the error message to be displayed
     */
    public static void showErrorMessage(String error) {
        Notifications.create()
                .text(error)
                .owner(mainStage)
                .hideAfter(Duration.seconds(4))
                .showError();
    }

    public static Stage getHelpStage() {
        return helpStage;
    }

    public static Stage getOptionsStage() {
        return optionsStage;
    }
}
