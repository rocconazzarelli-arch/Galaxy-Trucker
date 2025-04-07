import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class DeckTest {

    @Test
    public void shuffleMainDeck() {
        Map<Integer, List<Integer>> planetCargo = new HashMap<>();
        planetCargo.put(1, List.of(1, 2, 3));
        planetCargo.put(2, List.of(2, 5, 6));

        List<Integer> rewardLoad1 = new ArrayList<>();
        rewardLoad1.add(4);
        rewardLoad1.add(3);
        rewardLoad1.add(3);
        List<Integer> rewardLoad2 = new ArrayList<>();
        rewardLoad2.add(3);
        rewardLoad2.add(2);
        rewardLoad2.add(1);

        List<Pair> meteoriteMap = new ArrayList<>();
        meteoriteMap.add(new Pair(1, 2));
        meteoriteMap.add(new Pair(2, 3));

        List<Pair> shootsPower = new ArrayList<>();
        shootsPower.add(new Pair(1, 4));




        Deck gamedeck = new Deck();
        Deck mainDeck = new Deck();
        Card carta1 = new AbandonedShip(gamedeck, 3,-1,2, 2);
        Card carta2 = new Planets(gamedeck, 0 , 3, 1, planetCargo);
        Card carta3 = new Smugglers(gamedeck, 0, 1, 2, 8, rewardLoad1, 3);
        Card carta4 = new AbandonedStation(gamedeck, 0, 2, 2, 8, rewardLoad2);
        Card carta5 = new MeteorSwarm(gamedeck, 0, 3, 2, meteoriteMap);
        Card carta6 = new Slavers(gamedeck, 3, 2, 1, 5,  3);
        Card carta7 = new Stardust(gamedeck, 2, 4, 2);
        Card carta8 = new OpenSpace(gamedeck, 0, 5, 1);
        Card carta9 = new Sabotage(gamedeck, 2, 5, 1);
        Card carta10 = new Pirates(gamedeck, 3, 4, 1, 1, shootsPower);
        Card Carta11 = new Slavers(gamedeck, 3, 4, 1, 5,  3);
        Card Carta12 = new Stardust(gamedeck, 2, 5, 1);

        //mainDeck.addCard(carta1);


    }

    @Test
    public void createSubDecks() {

        /**
        Map<Integer, List<Integer>> planetCargo = new HashMap<>();
        planetCargo.put(1, List.of(1, 2, 3));
        planetCargo.put(2, List.of(2, 5, 6));

        List<Integer> rewardLoad1 = new ArrayList<>();
        rewardLoad1.add(4);
        rewardLoad1.add(3);
        rewardLoad1.add(3);
        List<Integer> rewardLoad2 = new ArrayList<>();
        rewardLoad2.add(3);
        rewardLoad2.add(2);
        rewardLoad2.add(1);

        List<Pair> meteoriteMap = new ArrayList<>();
        meteoriteMap.add(new Pair(1, 2));
        meteoriteMap.add(new Pair(2, 3));

        List<Pair> shootsPower = new ArrayList<>();
        shootsPower.add(new Pair(1, 4));
        **/


        Deck mainDeck = new Deck();
        Card carta1 = new AbandonedShip(mainDeck, 3,-1,2, 2);
        Card carta2 = new Planets(mainDeck, 0 , 3, 1, null);
        Card carta3 = new Smugglers(mainDeck, 0, 1, 2, 8, null, 3);
        Card carta4 = new AbandonedStation(mainDeck, 0, 2, 2, 8, null);
        Card carta5 = new MeteorSwarm(mainDeck, 0, 3, 2, null);
        Card carta6 = new Slavers(mainDeck, 3, 2, 1, 5,  3);
        Card carta7 = new Stardust(mainDeck, 2, 4, 2);
        Card carta8 = new OpenSpace(mainDeck, 0, 5, 2);
        Card carta9 = new Sabotage(mainDeck, 2, 5, 2);
        Card carta10 = new Pirates(mainDeck, 3, 4, 2, 1, null);
        Card carta11 = new Slavers(mainDeck, 3, 4, 1, 5,  3);
        Card carta12 = new Stardust(mainDeck, 2, 5, 1);

        mainDeck.addToMainDeck(carta1);
        mainDeck.addToMainDeck(carta2);
        mainDeck.addToMainDeck(carta3);
        mainDeck.addToMainDeck(carta4);
        mainDeck.addToMainDeck(carta5);
        mainDeck.addToMainDeck(carta6);
        mainDeck.addToMainDeck(carta7);
        mainDeck.addToMainDeck(carta8);
        mainDeck.addToMainDeck(carta9);
        mainDeck.addToMainDeck(carta10);
        mainDeck.addToMainDeck(carta11);
        mainDeck.addToMainDeck(carta12);

        System.out.println("Lunghezza main deck: " + mainDeck.mainDeck.size());

        //mainDeck.shuffleMainDeck();
        mainDeck.create4SubDecks();

    }

    @Test
    public void mergeDecks() {
    }

    @Test

    //testo se pescando una carta ritorna la carta giusta del gamedeck
    public void drawCard() {
        Deck deck = new Deck();
        Card carta1 = new Card(null,1, 2, 2);
        Card carta2 = new Card(null,3, 0, 1);

        deck.drawCard();

    }

    @Test
    public void setDeck() {
    }
}