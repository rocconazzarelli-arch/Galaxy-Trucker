package Model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CardTest {

    @Test
    void getLevel() {
        Card card = new Card(new Deck(), 5, 3, 2, 1);
        assertEquals(2, card.getLevel());
    }

    @Test
    void getCardId() {
        Card card = new Card(new Deck(), 5, 3, 2, 42);
        assertEquals(42, card.getCardId());
    }

    @Test
    void getDeck() {
        Deck deck = new Deck();
        Card card = new Card(deck, 5, 3, 2, 1);
        assertEquals(deck, card.getDeck());
    }

    @Test
    void setDeck() {
        Card card = new Card(null, 5, 3, 2, 1);
        Deck newDeck = new Deck();
        card.setDeck(newDeck);
        assertEquals(newDeck, card.getDeck());
    }

    @Test
    void getCredit() {
        Card card = new Card(null, 8, 0, 0, 1);
        assertEquals(8, card.getCredit());
    }

    @Test
    void setCredit() {
        Card card = new Card(null, 0, 0, 0, 1);
        card.setCredit(10);
        assertEquals(10, card.getCredit());
    }

    @Test
    void getSteps() {
        Card card = new Card(null, 0, 7, 0, 1);
        assertEquals(7, card.getSteps());
    }

    @Test
    void setSteps() {
        Card card = new Card(null, 0, 0, 0, 1);
        card.setSteps(6);
        assertEquals(6, card.getSteps());
    }

    @Test
    void isAccessible() {
        Card card = new Card(null, 0, 0, 0, 1);
        assertTrue(card.isAccessible());
    }

    @Test
    void setAccessible() {
        Card card = new Card(null, 0, 0, 0, 1);
        card.setAccessible(false);
        assertFalse(card.isAccessible());
    }

    @Test
    void getImagePath_knownId() {
        Card card = new Card(null, 0, 0, 0, 1);
        assertEquals("GT-cards_I_IT_01.jpg", card.getImagePath());
    }

    @Test
    void getImagePath_unknownId() {
        Card card = new Card(null, 0, 0, 0, 999);
        assertNull(card.getImagePath());
    }

    @Test
    void getCardName_knownId() {
        Card card = new Card(null, 0, 0, 4, 1);
        assertEquals("Slavers, level 4", card.getCardName());
    }

    @Test
    void getCardName_unknownId() {
        Card card = new Card(null, 0, 0, 2, 999);
        assertNull(card.getCardName());
    }


}