package de.lmu.sep.sephphh.shared.communication;

import com.beust.ah.A;
import de.lmu.sep.sephphh.shared.BoardName;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.communication.chatmessages.SendChatWrapper;
import de.lmu.sep.sephphh.shared.communication.connection.HelloServerWrapper;
import de.lmu.sep.sephphh.shared.communication.lobby.GameStartedWrapper;
import de.lmu.sep.sephphh.shared.communication.turn.activationphase.CurrentCardsWrapper;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AllWrapperCreatorTest {

    @Test
    void testCreateGameStarted() throws Exception {
        AllWrapper wrapper = AllWrapperCreator.createGameStarted(BoardName.DizzyHighway);
        System.out.println(wrapper.wrapInJson());
//        GameStartedWrapper gameStartedWrapper = GameStartedWrapper.unwrapFromJson(wrapper.getMessageBody());
//        List<List<List<Field>>> xList = gameStartedWrapper.getGameMap();
//        for (List<List<Field>> lists : xList) {
//            System.out.println("\n"+lists);
//        }
    }

    @Test
    void testGameStartedWrapperConstructor() throws Exception {
        GameStartedWrapper gameStartedWrapper = new GameStartedWrapper(BoardName.DizzyHighway);
        AllWrapper wrapper = AllWrapperCreator.createGameStarted(BoardName.DizzyHighway);
        String json = wrapper.wrapInJson();
//        System.out.println(json);
        AllWrapper outputAllWrapper = AllWrapper.unwrapFromJson(json);
        GameStartedWrapper outputWrapper = (GameStartedWrapper) outputAllWrapper.getMessageBody();
        System.out.println(outputWrapper.wrapInJson());
        assertEquals(gameStartedWrapper.wrapInJson(), outputWrapper.wrapInJson());
    }

    @Test
    void testSendChatWrapper() throws IOException {
        AllWrapper allWrapper = AllWrapperCreator.createSendChat("Test", 1);
        String json = allWrapper.wrapInJson();
        System.out.println("Input: \n" + json);
        SendChatWrapper sendChatWrapper =  (SendChatWrapper) AllWrapper.unwrapFromJson(json).getMessageBody();
        System.out.println("Output: " + sendChatWrapper.wrapInJson());
        assertEquals(allWrapper.getMessageBody().wrapInJson(), sendChatWrapper.wrapInJson());
    }

    @Test
    void testHelloServerMessage() throws IOException {
        HelloServerWrapper helloServerWrapper = new HelloServerWrapper("HektischeHebammen", false, "Version 0.1");
        AllWrapper allWrapper = new AllWrapper(AllWrapper.MessageType.HelloServer, helloServerWrapper);
        HelloServerWrapper outputWrapper = (HelloServerWrapper) AllWrapper.unwrapFromJson(allWrapper.wrapInJson()).getMessageBody();
        assertEquals(helloServerWrapper.wrapInJson(), outputWrapper.wrapInJson());
        System.out.println(outputWrapper.wrapInJson());
    }

    @Test
    void testCurrentCardsWrapper() throws IOException {
        Map<Integer, Card> testMapSet = new HashMap<>();
        testMapSet.put(1, Card.MoveI);
        testMapSet.put(2, Card.Spam);
        AllWrapper wrapper = AllWrapperCreator.createCurrentCards(testMapSet);
        String json = wrapper.wrapInJson();
        System.out.println(json);
        CurrentCardsWrapper currentCardsWrapper = (CurrentCardsWrapper) AllWrapper.unwrapFromJson(json).getMessageBody();
        Map<Integer,Card> resultMap = currentCardsWrapper.getMapFromJson();
        System.out.println(resultMap);
    }
}