package Model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Deck {
    public List <Card> mainDeck; //mazzo generale da 40 carte
    private List <Card>  gameDeck; //mazzo di gioco da 12 carte
    private List<Card>[] subdecks;
    private Random random;

    // Costruttore: inizializza i mazzi e l'oggetto Random
    public Deck (){
        this.mainDeck = new ArrayList<>();
        this.subdecks = (List<Card>[]) new ArrayList[4];
        for (int i = 0; i < 4; i++) {
            this.subdecks[i] = new ArrayList<>();
        }
        this.gameDeck = new ArrayList<>();
        this.random = new Random();
    }

    // Metodo placeholder: sarà il controller a chiamare addToMainDeck per popolare il mainDeck
    public void initializeMainDeck(){

        // Il controller chiamerà deck.addToMainDeck per popolare il mazzo
    }

    // Aggiunge una singola carta al mazzo principale
    public void addToMainDeck(Card card){
        this.mainDeck.add(card);
    }

    // Mischia il mazzo principale
    public void shuffleMainDeck() {
        Collections.shuffle(this.mainDeck, random);
    }


    // Estrae 12 carte dal mainDeck (4 di livello 1 e 8 di livello 2), le divide in 4 subdeck da 3 carte (1 di livello 1 e 2 di livello 2)
    public void create4SubDecks() {

        ArrayList<Card> level1Cards = new ArrayList<>();
        ArrayList<Card> level2Cards = new ArrayList<>();

        int i = 0;

        System.out.println(this.mainDeck.size());

        System.out.println(level1Cards.size());
        System.out.println(level2Cards.size());

        // Conta quante carte di ciascun livello sono nel mainDeck, fino a un massimo di 4 livello 1 e 8 livello 2
        while (i < this.mainDeck.size()) {

            Card c = mainDeck.get(i);

            System.out.println(c);

            System.out.println(c.getLevel());

            if (c.getLevel() == 1 && (level1Cards.size() < 4 || level2Cards.size() < 8)) {

                level1Cards.add(c);

            }
            if (c.getLevel() == 2 && (level1Cards.size() < 4 || level2Cards.size() < 8)) {

                level2Cards.add(c);

            }

            i++;

        }

        System.out.println("Livello 1 trovate: " + level1Cards.size());
        System.out.println("Livello 2 trovate: " + level2Cards.size());

        List<Card> twelveCards = new ArrayList<>();
        List<Integer> used = new ArrayList<>();

        twelveCards.addAll(level1Cards);
        twelveCards.addAll(level2Cards);

        System.out.println(twelveCards.size());

        // Inizializza la lista "used" per tracciare quali carte sono già state assegnate ai subdeck
        for (int h = 0; h < twelveCards.size(); h++) {
            used.add(1); // 1 = non ancora usata
        }


        // Costruisce i 4 subdeck da 3 carte (1 livello 1 + 2 livello 2)
        for (List<Card> subDeck : this.subdecks) {

            int level1 = 0;
            int level2 = 0;

            for (int j = 0; j < twelveCards.size(); j++) {

                if (used.get(j) == 1) {

                    Card card = twelveCards.get(j);

                    if (card.getLevel() == 1 && level1 < 1) {

                        subDeck.add(card);
                        level1++;
                        used.set(j, 0);
                        System.out.println("Carta di livello 1 aggiunta!");

                    } else if (card.getLevel() == 2 && level2 < 2) {

                        subDeck.add(card);
                        level2++;
                        used.set(j, 0);
                        System.out.println("Carta di livello 2 aggiunta!");

                    }
                }
                if (subDeck.size() == 3) break;
            }
        }


        // For per il testing
        for(int u = 0; u < 4; u++) {
            System.out.println("La lunghezza del deck " + (u + 1) + " è :" + this.subdecks[u].size());
        }

        // Imposta le carte del quarto subdeck come non accessibili
        for (Card card : this.subdecks[3]) {

            card.setAccessible(false);
            System.out.println("Tutti settati a false! nei subdecks");

        }

        // Unisce tutti i subdeck nel gameDeck
        for (List<Card> deck : subdecks)
        {
            this.gameDeck.addAll(deck);
        }

        // Imposta tutte le carte del gameDeck come non accessibili
        for (Card card : this.gameDeck) {

            card.setAccessible(false);
            System.out.println("Tutti settati a false nel gamedeck!");

        }

    }


    // Rende accessibili tutte le carte del gameDeck e lo mischia finché la prima carta non è di livello 2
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




    // Pesca e rimuove la prima carta dal gameDeck se non è vuoto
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

