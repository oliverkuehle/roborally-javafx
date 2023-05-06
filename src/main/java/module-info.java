module de.lmu.sep.sephphh {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires moshi;
    requires org.controlsfx.controls;
    requires jsr305;
    requires org.apache.logging.log4j;
    requires java.sql;

    opens de.lmu.sep.sephphh.client;
    opens de.lmu.sep.sephphh.client.viewModel;
    opens de.lmu.sep.sephphh.client.viewModel.mainStage.phone;

    opens de.lmu.sep.sephphh.server.serverGUI;

    opens de.lmu.sep.sephphh.shared to javafx.fxml;
    opens de.lmu.sep.sephphh.shared.communication to javafx.fxml, moshi;

    opens de.lmu.sep.sephphh.shared.communication.actions to moshi;
    opens de.lmu.sep.sephphh.shared.communication.chatmessages to moshi;
    opens de.lmu.sep.sephphh.shared.communication.connection to moshi;
    opens de.lmu.sep.sephphh.shared.communication.gamecards to moshi;
    opens de.lmu.sep.sephphh.shared.communication.lobby to moshi;
    opens de.lmu.sep.sephphh.shared.communication.specialmessages to moshi;
    opens de.lmu.sep.sephphh.shared.communication.turn to moshi;
    opens de.lmu.sep.sephphh.shared.communication.turn.activationphase to moshi;
    opens de.lmu.sep.sephphh.shared.communication.turn.programmingphase to moshi;
    opens de.lmu.sep.sephphh.shared.communication.turn.setupphase to moshi;
    opens de.lmu.sep.sephphh.shared.communication.turn.upgradephase to moshi;

    opens de.lmu.sep.sephphh.client.aiLogic;
    opens de.lmu.sep.sephphh.client.communication;
    opens de.lmu.sep.sephphh.client.model;
    opens de.lmu.sep.sephphh.client.viewModel.jfxApplication;
    opens de.lmu.sep.sephphh.client.viewModel.mainStage;
    opens de.lmu.sep.sephphh.client.viewModel.mainStage.board;
    opens de.lmu.sep.sephphh.client.viewModel.mainStage.phone.chat;
    opens de.lmu.sep.sephphh.client.viewModel.mainStage.phone.history;
    opens de.lmu.sep.sephphh.client.viewModel.mainStage.phone.notifcations;
    opens de.lmu.sep.sephphh.client.viewModel.mainStage.phone.overview;
    opens de.lmu.sep.sephphh.client.viewModel.mainStage.phone.preGameLobby;
    opens de.lmu.sep.sephphh.client.viewModel.mainStage.phone.registration;
    opens de.lmu.sep.sephphh.client.viewModel.mainStage.phone.upgradeShop;
    opens de.lmu.sep.sephphh.client.viewModel.mainStage.phone.victoryScreen;

    exports de.lmu.sep.sephphh.client.viewModel.mainStage.phone to javafx.fxml;
    exports de.lmu.sep.sephphh.client.viewModel.mainStage.phone.chat to javafx.fxml;
    exports de.lmu.sep.sephphh.client.viewModel.mainStage.phone.history to javafx.fxml;
    exports de.lmu.sep.sephphh.client.viewModel.mainStage.phone.notifcations to javafx.fxml;
    exports de.lmu.sep.sephphh.client.viewModel.mainStage.phone.overview to javafx.fxml;
    exports de.lmu.sep.sephphh.client.viewModel.mainStage.phone.preGameLobby to javafx.fxml;
    exports de.lmu.sep.sephphh.client.viewModel.mainStage.phone.registration to javafx.fxml;
    exports de.lmu.sep.sephphh.client.viewModel.mainStage.phone.upgradeShop to javafx.fxml;
    exports de.lmu.sep.sephphh.client.viewModel.mainStage.phone.victoryScreen to javafx.fxml;

    exports de.lmu.sep.sephphh.shared;
    exports de.lmu.sep.sephphh.shared.boardelements;
    exports de.lmu.sep.sephphh.shared.communication;
    exports de.lmu.sep.sephphh.shared.communication.connection;
    exports de.lmu.sep.sephphh.shared.communication.actions;
    exports de.lmu.sep.sephphh.shared.communication.chatmessages;
    exports de.lmu.sep.sephphh.shared.communication.gamecards;
    exports de.lmu.sep.sephphh.shared.communication.lobby;
    exports de.lmu.sep.sephphh.shared.communication.specialmessages;
    exports de.lmu.sep.sephphh.shared.communication.turn;
    exports de.lmu.sep.sephphh.shared.communication.turn.activationphase;
    exports de.lmu.sep.sephphh.shared.communication.turn.programmingphase;
    exports de.lmu.sep.sephphh.shared.communication.turn.setupphase;
    exports de.lmu.sep.sephphh.shared.communication.turn.upgradephase;
    exports de.lmu.sep.sephphh.shared.map;
    exports de.lmu.sep.sephphh.shared.map.mapCreators;
    exports de.lmu.sep.sephphh.shared.map.wrapper;
    exports de.lmu.sep.sephphh.client;
    exports de.lmu.sep.sephphh.client.aiLogic;
    exports de.lmu.sep.sephphh.client.communication;
    exports de.lmu.sep.sephphh.client.model;
    exports de.lmu.sep.sephphh.client.viewModel.jfxApplication;
    exports de.lmu.sep.sephphh.client.viewModel;
    exports de.lmu.sep.sephphh.client.viewModel.mainStage.board;
    exports de.lmu.sep.sephphh.client.viewModel.mainStage;

}