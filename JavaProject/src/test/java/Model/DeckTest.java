package Model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DeckTest {
    @Test
    public void createSubDecksANDShuffle() {
        Deck deck = new Deck();
        deck.create4SubDecks();

        // Checks that there are 4 subdecks
        assertEquals(4, deck.subDecks.size());
        // Checks that all the cards of the fourth subdeck are not accessible
        for (Card card : deck.subDecks.get(3)) {
            assertFalse(card.isAccessible());
        }
        // Checks how the cards are spread over the subdecks
        // Each subdeck should have 1 card of level 1 and 2 cards of level 2
        for (List<Card> subdeck : deck.subDecks) {
            int level1Count = 0;
            int level2Count = 0;

            for (Card card : subdeck) {
                if (card.getLevel() == 1) {
                    level1Count++;
                } else if (card.getLevel() == 2) {
                    level2Count++;
                }
            }

            assertEquals(1, level1Count);  // 1 card of level 1
            assertEquals(2, level2Count);  // 2 cards of level 2
        }
    }


    @Test

    //tests that drawing a card returns the right card of the gamedeck
    public void drawCard() {
        Deck deck = new Deck();
        Card carta1 = new Card(deck,1, 2, 2,0);
        Card carta2 = new Card(deck,3, 0, 1,0);

        deck.addToMainDeck(carta1);
        deck.addToMainDeck(carta2);
        deck.create4SubDecks();

        deck.drawCard();

    }

    @Test
    public void setDeck() {
    }
    @Test
    public void testAddToMainDeck() {
        Deck deck = new Deck();
        Card card = new Card(deck, 1, 1, 1, 0);
        int before = deck.mainDeck.size();
        deck.addToMainDeck(card);
        assertEquals(before + 1, deck.mainDeck.size());
        assertTrue(deck.mainDeck.contains(card));
    }
    @Test
    public void testShuffleMainDeck() {
        Deck deck = new Deck();
        Card c1 = new Card(deck, 1, 1, 1, 0);
        Card c2 = new Card(deck, 2, 2, 2, 0);
        deck.addToMainDeck(c1);
        deck.addToMainDeck(c2);

        List<Card> before = new ArrayList<>(deck.mainDeck);
        deck.shuffleMainDeck();
        // possibly the same order, but very rare
        assertNotEquals(before, deck.mainDeck);
    }
    @Test
    public void testInitializeGameDeckSetsAllCardsAccessible() {
        Deck deck = new Deck();
        deck.create4SubDecks();
        deck.initializeGameDeck();
        for (Card c : deck.getGameDeck()) {
            assertTrue(c.isAccessible());
        }
    }
    @Test
    public void testPickCardFromValidIndex() {
        Deck deck = new Deck();
        deck.create4SubDecks();

        Card picked = deck.pickCardFrom(1);
        assertNotNull(picked);
        assertFalse(picked.isAccessible());
    }

    @Test
    public void testPickCardFromInvalidIndexReturnsNull() {
        Deck deck = new Deck();
        deck.create4SubDecks();

        assertNull(deck.pickCardFrom(0));
        assertNull(deck.pickCardFrom(5));
    }
    @Test
    public void testLearningDeckInitialization() {
        Deck deck = new Deck(true);
        assertEquals(8, deck.getGameDeck().size()); // 8 predefined cards
    }


}