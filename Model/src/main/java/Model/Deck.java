package Model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Deck {
        private List <Card> mainDeck; //mazzo generale da 40 carte
        private List <Card>  gameDeck; //mazzo di gioco da 12 carte
        private List<Card>[] subdecks;
        private Random random;

        public Deck (){
                this.mainDeck = new ArrayList<>();
                this.subdecks = new List[4];
                for (int i = 0; i < 4; i++) {
                  this.subdecks[i] = new ArrayList<>();
                }
                this.gameDeck = new ArrayList<>();
                this.random = new Random();
        }

        //metodo che popolerà il mainDeck (lo farà il controller)
        public void initializeMainDeck(){

                // Il controller chiamerà deck.addToMainDeck per popolare il mazzo
        }

        //aggiunge le 40 carte avventura al mainDeck
        public void addToMainDeck(Card card){
                this.mainDeck.add(card);
        }

        // Metodo per mischiare il mainDeck
        public void shuffleMainDeck() {
                Collections.shuffle(this.mainDeck, random);
        }


        //metodo per creare 4 subdeck dalle 12 carte prelevate da MainDeck
        public void create4SubDecks() {

                List<Card> level1Cards = new ArrayList<>();
                List<Card> level2Cards = new ArrayList<>();

                int i = 0;
                while (i < mainDeck.size() && (level1Cards.size() < 4 || level2Cards.size() < 8)) {

                    Card c = mainDeck.get(i);
                    if (c.getLevel() == 1 && level1Cards.size() < 4) {
                        level1Cards.add(c);
                    } else if (c.getLevel() == 2 && level2Cards.size() < 8) {
                        level2Cards.add(c);
                    }
                    i++;
                }

                List<Card> twelveCards = new ArrayList<>();
                twelveCards.addAll(level1Cards);
                twelveCards.addAll(level2Cards);
                Collections.shuffle(twelveCards, random);


                for (List<Card> subDeck : this.subdecks) {
                    int level1 = 0;
                    int level2 = 0;
                    int index = 0;

                    while (subDeck.size() < 3 && index < twelveCards.size()) {
                        Card card = twelveCards.get(index++);
                        if (card.getLevel() == 1 && level1 < 1) {
                            System.out.println("Carta di livello 1 aggiunta!");
                            subDeck.add(card);
                            level1++;
                        } else if (card.getLevel() == 2 && level2 < 2) {
                            System.out.println("Carta di livello 2 aggiunta!");
                            subDeck.add(card);
                            level2++;
                        }
                    }
                }

                for(int j = 0; j < 4; j++) {
                    System.out.println("La lunghezza del deck " + (j + 1) + " è :" + this.subdecks[j].size());
                }

                for (Card card : this.subdecks[3]) {
                        card.setAccessible(false);
                        System.out.println("Tutti settati a false!");
                }

        }

        /**
        public void initializeGameDeck()
        {

                for (Card card : this.gameDeck)
                {
                        card.setAccessible(true);
                }

                do {
                        Collections.shuffle(gameDeck, random);
                } while (!gameDeck.isEmpty() && gameDeck.get(0).getLevel() != 2);

        }
        **/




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


}
