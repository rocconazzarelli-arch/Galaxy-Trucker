package Model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// Classe che gestisce il mazzo di carte del gioco, incluse le fasi di inizializzazione, suddivisione in subdeck,
// costruzione del gameDeck e meccanismi di pesca. Supporta logiche di livello delle carte e accessibilità.
public class Deck {
    // Mazzo principale contenente tutte le carte (generalmente 40), da cui vengono selezionate le carte per la partita
    public List <Card> mainDeck; //mazzo generale da 40 carte
    // Mazzo della partita, composto da 12 carte selezionate da mainDeck e divise in subdeck
    private List <Card>  gameDeck; //mazzo di gioco da 12 carte
    // Array di 4 subdeck, ciascuno contenente 3 carte (2 livello 2, 1 livello 1)
    private List<Card>[] subdecks;
    // Generatore di numeri casuali utilizzato per mescolare i mazzi
    private Random random;

    // Costruttore: inizializza il mazzo principale, i subdeck, il gameDeck e il generatore casuale
    public Deck (){
        this.mainDeck = new ArrayList<>();
        this.subdecks = (List<Card>[]) new ArrayList[4];
        for (int i = 0; i < 4; i++) {
            this.subdecks[i] = new ArrayList<>();
        }
        this.gameDeck = new ArrayList<>();
        this.random = new Random();
    }

    // Metodo placeholder: il controller chiamerà addToMainDeck per popolare il mazzo principale
    public void initializeMainDeck(){

        // Il controller chiamerà deck.addToMainDeck per popolare il mazzo
    }

    // Aggiunge una singola carta al mazzo principale
    public void addToMainDeck(Card card){
        this.mainDeck.add(card);
    }

    // Mescola il mazzo principale usando il generatore casuale
    public void shuffleMainDeck() {
        Collections.shuffle(this.mainDeck, random);
    }


    /**
     * Seleziona 12 carte (4 di livello 1, 8 di livello 2) dal mainDeck, e le divide in 4 subdeck da 3 carte (1 livello 1 + 2 livello 2).
     * L'ultimo subdeck viene impostato come non accessibile.
     * Tutti i subdeck vengono uniti per formare il gameDeck, che viene inizialmente reso non accessibile.
     */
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


    /**
     * Rende tutte le carte del gameDeck accessibili e lo mescola finché la prima carta non è di livello 2.
     * Garantisce che il primo evento della partita sia sufficientemente impegnativo.
     */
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




    /**
     * Pesca e rimuove la prima carta dal gameDeck.
     * Se il mazzo è vuoto, stampa un messaggio di errore e restituisce null.
     * @return la prima carta del gameDeck oppure null se il mazzo è vuoto
     */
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
