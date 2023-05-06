package de.lmu.sep.sephphh.server.serverGUI;

import de.lmu.sep.sephphh.server.serverLogic.Constants;
import de.lmu.sep.sephphh.server.serverLogic.Server;
import de.lmu.sep.sephphh.server.serverLogic.ServerState;
import de.lmu.sep.sephphh.server.socket.ClientHandler;
import de.lmu.sep.sephphh.server.socket.ClientList;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import org.controlsfx.control.PopOver;

import java.net.URL;
import java.util.Objects;
import java.util.ResourceBundle;

/**
 * Viewmodel, starts the server
 *
 * @author Tobias
 */
public class ViewModel implements Initializable {
    private Server server;

    @FXML
    private Spinner<Integer> min_Player_Spinner;

    @FXML
    private Button close_Button;
    @FXML
    private Button myButton;
    @FXML
    private Slider animationSpeedSlider;
    @FXML
    private TextField animationSpeedTextField;
    @FXML
    private Button startButton;
    @FXML
    private TextField inputPort;
    @FXML
    private Button cheatButton;
    private PopOver popup;
    private Label popupText;
    private PopOver cheatPopOver;
    private TextField x_Input;
    private TextField y_Input;
    private ChoiceBox<ClientHandler> clientHandlerChoiceBox;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        addListeners();
        setupCheat();
        hoverEnd();

        SpinnerValueFactory<Integer> spinnerFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(Constants.MIN_PLAYERS, Constants.MAX_PLAYERS);
        spinnerFactory.setValue(Constants.STANDARD_AMOUNT_PLAYERS);

        min_Player_Spinner.setValueFactory(spinnerFactory);

        popupText = new Label();
        popup = new PopOver(popupText);

        popupText.getStylesheets().add(Objects.requireNonNull(getClass().getResource("design.css")).toString());
        popupText.getStyleClass().add("popup");

        popup.setAutoHide(true);

        DataModel.getInstance().setController(this);

        animationSpeedTextField.setEditable(false);



    }

    private void setupCheat(){
        cheatPopOver = new PopOver();
        VBox vBox = new VBox();
        x_Input = new TextField();
        x_Input.setPromptText("x");
        x_Input.setFocusTraversable(false);
        y_Input = new TextField();
        y_Input.setPromptText("y");
        y_Input.setFocusTraversable(false);
        Button sendButton = new Button("send");
        clientHandlerChoiceBox = new ChoiceBox<>();
        clientHandlerChoiceBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(ClientHandler clientHandler) {
                if(clientHandler == null){
                    return "";
                }
                return clientHandler.getInfo().getUserName();
            }

            @Override
            public ClientHandler fromString(String s) {
                return ClientList.getInstance().getClients().stream()
                        .filter(client -> client.getInfo().getUserName().equals(s))
                        .findFirst().orElse(null);
            }
        });
        vBox.getChildren().add(x_Input);
        vBox.getChildren().add(y_Input);
        vBox.getChildren().add(clientHandlerChoiceBox);
        vBox.getChildren().add(sendButton);
        cheatPopOver.setContentNode(vBox);

        sendButton.onActionProperty().setValue((x)-> {
            if(clientHandlerChoiceBox.getValue() != null) {
                DataModel.getInstance().activateCheat(x_Input.getText(), y_Input.getText(), clientHandlerChoiceBox.getValue());
            }
        });
    }

    private void addListeners() {
        min_Player_Spinner.valueProperty().addListener((observableValue, integer, t1) -> {
            ServerState.getInstance().setMin_Players(min_Player_Spinner.getValue());
            Server.getInstance().getLobby().update();
        });

        animationSpeedSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
                    int tenthOFSecond = newValue.intValue();
                    int milliSecond = tenthOFSecond * 100;
                    float second = tenthOFSecond / 10f;
                    Constants.TIME_BETWEEN_Action = milliSecond + 1;
                    animationSpeedTextField.setText(second + "s");
                }
        );
        animationSpeedSlider.setValue(Constants.TIME_BETWEEN_Action / (double) 100);

        inputPort.textProperty().addListener((observableValue, s, t1) -> {
            if (!observableValue.getValue().isEmpty() && Integer.parseInt(t1) < 66535) {
                inputPort.setStyle("-fx-text-fill: black");
            } else {
                inputPort.setStyle("-fx-text-fill: red");
            }
        });

        inputPort.setTextFormatter(new TextFormatter<>(change -> {
            if (!change.getText().matches("\\d+") ||
                    (inputPort.getText() + change.getText()).length() > 8) {
                change.setText("");
            }
            return change;
        }));
    }

    /**
     * closes the server and ends the JVM
     */
    public void onCloseButton() {
        if (server != null) {
            server.closeServer();
        }
        System.exit(0);
    }

    /**
     * shows the info text popover
     */
    public void printInfo() {
        if (!popup.isShowing()) {
            updatePopup();
            popup.show(myButton);
            popup.detach();
        } else {
            popup.hide();
        }
    }

    /**
     * updates the popover
     */
    public void updatePopup() {
        Platform.runLater(() -> popupText.setText(DataModel.getInstance().print()));
    }

    /**
     * when you hover over the close button, sets opacity to 1
     */
    public void hoverStart() {
        close_Button.setOpacity(1);
    }

    /**
     * when you end hover over close button, reduces the Opacity
     */
    public void hoverEnd() {
        close_Button.setOpacity(0.6);
    }

    /**
     * starts the game with the Port in the TextField
     */
    public void onStartButtonClicked() {
        startButton.setDisable(true);
        inputPort.setDisable(true);
        startButton.setText("running");

        server = Server.getInstance();
        server.startServer(Integer.parseInt(inputPort.textProperty().get()));
    }

    /**
     * shows a cheat popup
     */
    public void showCheatPopUp() {
        ObservableList<ClientHandler> players = FXCollections.observableList(ClientList.getInstance().getClients().stream().toList());
        clientHandlerChoiceBox.setItems(players);
        cheatPopOver.show(cheatButton);
    }
}
