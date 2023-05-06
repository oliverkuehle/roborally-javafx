package de.lmu.sep.sephphh.server.serverLogic;

import de.lmu.sep.sephphh.shared.BoardName;
import de.lmu.sep.sephphh.shared.Card;
import de.lmu.sep.sephphh.shared.Pair;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import static de.lmu.sep.sephphh.shared.Card.*;

/**
 * class used to store constant for sever wide use
 *
 * @author Tobias
 */
public class Constants {
    /**
     * minimum amount of player in game
     */
    public static final int MIN_PLAYERS = 1; //standard 2
    /**
     * maximum amount of player in game
     */
    public static final int MAX_PLAYERS = 6; //standard 6
    /**
     * Amount of min Players set at the beginning
     */
    public static final int STANDARD_AMOUNT_PLAYERS  = 2;

    /**
     * amount of hand cards drawn each round
     */
    public static final int CARDS_DRAWN = 9; //standard 9
    /**
     * time between check alives
     */
    public static final int TIME_BETWEEN_ALIVE_CHECKS = 5000; //standard 5000

    /**
     * time between actions in the activation phase
     */
    public static int TIME_BETWEEN_Action = 1000; //standard 1000
    /**
     * 30s timer for programming phase
     */
    public static final int TIMER_IN_MILLISECONDS = 30000; //standard 30000
    public static final String PROTOCOL_VERSION = "Version 2.0";

    /**
     * list of all map names
     */
    public final static BoardName[] mapList = BoardName.values();
    /**
     * list containing information about how many cards are in the deck
     */
    public final static List<Pair<Integer, Card>> CARD_AMOUNT_IN_DECK_OF_CARDS_IN_DECK;

    static {
        CARD_AMOUNT_IN_DECK_OF_CARDS_IN_DECK = new LinkedList<>();
        CARD_AMOUNT_IN_DECK_OF_CARDS_IN_DECK.add(new Pair<>(5, MoveI));
        CARD_AMOUNT_IN_DECK_OF_CARDS_IN_DECK.add(new Pair<>(3, MoveII));
        CARD_AMOUNT_IN_DECK_OF_CARDS_IN_DECK.add(new Pair<>(1, MoveIII));
        CARD_AMOUNT_IN_DECK_OF_CARDS_IN_DECK.add(new Pair<>(3, TurnRight));
        CARD_AMOUNT_IN_DECK_OF_CARDS_IN_DECK.add(new Pair<>(3, TurnLeft));
        CARD_AMOUNT_IN_DECK_OF_CARDS_IN_DECK.add(new Pair<>(1, UTurn));
        CARD_AMOUNT_IN_DECK_OF_CARDS_IN_DECK.add(new Pair<>(1, BackUp));
        CARD_AMOUNT_IN_DECK_OF_CARDS_IN_DECK.add(new Pair<>(1, PowerUp));
        CARD_AMOUNT_IN_DECK_OF_CARDS_IN_DECK.add(new Pair<>(2, Again));
    }

    /**
     * a map storing energy cost for upgrade cards
     */
    public final static Map<Card, Integer> upgradeCostMap;

    static {
        upgradeCostMap = new HashMap<>();
        upgradeCostMap.put(AdminPrivilege,3);
        upgradeCostMap.put(RearLaser,2);
        upgradeCostMap.put(MemorySwap,1);
        upgradeCostMap.put(SpamBlocker,3);
    }

    /**
     * map storing amounts of damage Cards
     */
    public final static List<Pair<Integer,Card>> DAMAGE_CARD_MAP;
    static {
        DAMAGE_CARD_MAP = new LinkedList<>();
        DAMAGE_CARD_MAP.add(new Pair<>(38, Spam));  //standard: 38
        DAMAGE_CARD_MAP.add(new Pair<>(18, Virus)); //standard: 18
        DAMAGE_CARD_MAP.add(new Pair<>(12, Trojan));//standard: 12
        DAMAGE_CARD_MAP.add(new Pair<>(6, Worm));   //standard: 6
    }
}
