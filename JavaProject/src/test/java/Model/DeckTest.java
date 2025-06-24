package Model;

import org.junit.jupiter.api.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DeckTest {
    @Test
    public void createSubDecksANDShuffle() {
        Deck deck = new Deck();
        deck.create4SubDecks();

        // Verifica che ci siano 4 subdeck
        assertEquals(4, deck.subDecks.size());
        // Verifica che il quarto subdeck abbia tutte le carte impostate come non accessibili
        for (Card card : deck.subDecks.get(3)) {
            assertFalse(card.isAccessible());
        }
        // Verifica la distribuzione delle carte nei subdeck
        // Ogni subdeck dovrebbe contenere 1 carta di livello 1 e 2 carte di livello 2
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

            assertEquals(1, level1Count);  // 1 carta di livello 1
            assertEquals(2, level2Count);  // 2 carte di livello 2
        }
    }


    @Test

    //testo se pescando una carta ritorna la carta giusta del gamedeck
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
        // potenzialmente stesso ordine, ma molto raro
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
        assertEquals(8, deck.getGameDeck().size()); // 8 carte predefinite
    }


}