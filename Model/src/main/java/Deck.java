import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Random;

public class Deck {
        private List<Card> deck1;
        private List<Card> deck2;
        private List<Card> deck3;
        private List<Card> deck4;
        private List <Card> mainDeck; //mazzo generale da 40 carte
        private List <Card>  gameDeck; //mazzo di gioco da 12 carte
        private Random random;

        public Deck (){
                this.mainDeck = new ArrayList<>();
                this.deck1 = new ArrayList<>();
                this.deck2 = new ArrayList<>();
                this.deck3 = new ArrayList<>();
                this.deck4 = new ArrayList<>();
                this.gameDeck = new ArrayList<>();
                this.random = new Random();
        }

        //metodo che popolerà il mainDeck (lo farà il controller)
        public void initializeMainDeck(){

                // Il controller chiamerà deck.addToMainDeck per popolare il mazzo
        }

        //aggiunge le 40 carte avventura al mainDeck
        public void addToMainDeck(Card card){
                mainDeck.add(card);
        }

        // Metodo per mischiare il mainDeck
        public void shuffleMainDeck() {
                Collections.shuffle(mainDeck, random);
        }


        //metodo per creare 4 subdeck dalle 12 carte prelevate da MainDeck
        public void create4SubDecks() {

                List<Card> level1Cards = new ArrayList<>();
                List<Card> level2Cards = new ArrayList<>();

                //seleziona 8 carte di livello II e 4 di livello 1 da MainDeck
                for (Card c : mainDeck) {
                        if (c.getLevel() == 1 && level1Cards.size() < 4) {
                                level1Cards.add(c);
                        } else if (c.getLevel() == 2 && level2Cards.size() < 8) {
                                level2Cards.add(c);
                        }

                        if (level1Cards.size() == 4 && level2Cards.size() == 8 ) {
                                break;
                        }
                }

                Map<Card, Boolean> twelveCards = new LinkedHashMap<>();
                level1Cards.forEach(card -> twelveCards.put(card, false));
                level2Cards.forEach(card -> twelveCards.put(card, false));
                Collections.shuffle(this.gameDeck, random);

                // Divido in 4 subdecks con 2 carte di livello 2 + 1 di livello 1
                List<List<Card>> subDecks = List.of(this.deck1, this.deck2, this.deck3, this.deck4);

                for (List<Card> subDeck : subDecks) {
                    int level1 = 0;
                    int level2 = 0;

                    while (subDeck.size() < 3) {
                        for (Map.Entry<Card, Boolean> entry : twelveCards.entrySet()) {
                            Card card = entry.getKey();
                            boolean used = entry.getValue();

                            if (!used) {
                                if (card.getLevel() == 1 && level1 < 1) {
                                    subDeck.add(card);
                                    twelveCards.put(card, true);
                                    level1++;
                                } else if (card.getLevel() == 2 && level2 < 2) {
                                    subDeck.add(card);
                                    twelveCards.put(card, true);
                                    level2++;
                                }
                            }

                            if (subDeck.size() == 3) {
                                break;
                            }
                        }
                    }
                }


                // Verifica che tutte le carte siano state usate (tutti i boolean siano true)
                for (Map.Entry<Card, Boolean> entry : twelveCards.entrySet()) {
                    if (!entry.getValue()) {
                        throw new IllegalStateException("La carta " + entry.getKey() + " non è stata assegnata a nessun subdeck.");
                    }
                }

                for ( int i = 0; i <4; i++)
                {
                        List<List<Card>> decks = List.of(this.deck1, this.deck2, this.deck3, this.deck4);
                        System.out.println("La lunghezza del deck " + (i+1) + " è :" + decks.size());
                }

                for (Card card : this.deck4)
                {
                        card.setAccessible(false);
                }

        }

        public void initializeGameDeck() {

                for (Card card : this.gameDeck)
                {
                        card.setAccessible(true);
                }

                Collections.shuffle(gameDeck, random);

                do {
                        Collections.shuffle(gameDeck, random);
                } while (!gameDeck.isEmpty() && gameDeck.get(0).getLevel() != 2);

        }




        // Metodo per pescare una carta dal deck
        public Card drawCard() {
                if (this.gameDeck.isEmpty()) {
                        System.out.println("Il deck è vuoto! Non posso pescare altre carte.");
                        return null;
                } else {
                       // rimuove e restituisce la prima carta
                        System.out.println("Carta in gioco: " + this.gameDeck.get(0));

                }
                return this.gameDeck.remove(0);
        }

        //utilizzato per il testing di deck
        public void addCard() {
        }

        // Ritorna 4 subdeck da 2 carte: 1 di livello 1 e 1 di livello 2 ciascuno
        public List<List<Card>> splitInto4MiniDecks() {
            List<Card> level1 = new ArrayList<>();
            List<Card> level2 = new ArrayList<>();

            for (Card c : gameDeck) {
                if (c.getLevel() == 1) {
                    level1.add(c);
                } else if (c.getLevel() == 2) {
                    level2.add(c);
                }
            }

            if (level1.size() < 4 || level2.size() < 4) {
                throw new IllegalStateException("Servono almeno 4 carte di livello 1 e 4 di livello 2 per dividere in 4 mini-deck.");
            }

            List<List<Card>> miniDecks = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                List<Card> mini = new ArrayList<>();
                mini.add(level1.get(i));
                mini.add(level2.get(i));
                miniDecks.add(mini);
            }

            return miniDecks;
        }
}
