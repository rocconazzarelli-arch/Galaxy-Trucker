package Model;

import java.io.Serializable;
import java.util.*;
import java.util.Random;

// Classe che gestisce il mazzo di carte del gioco, incluse le fasi di inizializzazione, suddivisione in subdeck,
// costruzione del gameDeck e meccanismi di pesca. Supporta logiche di livello delle carte e accessibilità.
public class Deck  implements Serializable {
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
        initializeDeck();
    }


    private void initializeDeck() {
        mainDeck.add(new Slavers(this, 5, 1,1, 6, 3)); //GT-cards_I_IT_01.jpg
        mainDeck.add(new Slavers(this, 8, 2,2, 7, 4)); //GT-cards_II_IT_01.jpg
        mainDeck.add(new Smugglers(this, 0, 1,1, 1, new ArrayList<>(List.of(3,2,1)) , 2));// GT-cards_I_IT_012.jpg
        mainDeck.add(new Smugglers(this, 0, 1,2, 8, new ArrayList<>(List.of(4,4,3)) , 3));// GT-cards_II_IT_012.jpg
        mainDeck.add(new Pirates(this, 4, 1,1, 5, new ArrayList<>(List.of(new Pair(1, 2), new Pair(2, 2), new Pair(1, 2)) )));// GT-cards_I_IT_013.jpg
        mainDeck.add(new Pirates(this, 7, 2,2, 6, new ArrayList<>(List.of(new Pair(2, 2), new Pair(1, 2), new Pair(2, 2)) )));// GT-cards_II_IT_013.jpg

        mainDeck.add(new Stardust(this, 0, 0,1));// GT-cards_I_IT_014.jpg
        mainDeck.add(new Stardust(this, 0, 0,2));// GT-cards_II_IT_014.jpg
        mainDeck.add(new Epidemic(this, 0, 0,2));// GT-cards_II_IT_014.jpg

        mainDeck.add(new OpenSpace(this, 0, 0,1, null));//GT-cards_I_IT_015.jpg
        mainDeck.add(new OpenSpace(this, 0, 0,1, null));//GT-cards_I_IT_016.jpg
        mainDeck.add(new OpenSpace(this, 0, 0,1, null));//GT-cards_I_IT_017.jpg
        mainDeck.add(new OpenSpace(this, 0, 0,1, null));//GT-cards_I_IT_018.jpg
        mainDeck.add(new OpenSpace(this, 0, 0,2, null));//GT-cards_II_IT_016.jpg
        mainDeck.add(new OpenSpace(this, 0, 0,2, null));//GT-cards_II_IT_017.jpg
        mainDeck.add(new OpenSpace(this, 0, 0,2, null));//GT-cards_II_IT_018.jpg

        mainDeck.add(new MeteorSwarm(this, 0, 0,1, new ArrayList<>(List.of(new Pair(2, 2), new Pair(1, 1), new Pair(1, 3)))));//GT-cards_I_IT_019.jpg
        mainDeck.add(new MeteorSwarm(this, 0, 0,1, new ArrayList<>(List.of(new Pair(1, 2), new Pair(1, 2), new Pair(1, 2), new Pair(1, 3), new Pair(1, 4)))));//GT-cards_I_IT_0110.jpg
        mainDeck.add(new MeteorSwarm(this, 0, 0,1, new ArrayList<>(List.of(new Pair(2, 2), new Pair(1, 2), new Pair(2, 2)))));//GT-cards_I_IT_0111.jpg
        mainDeck.add(new MeteorSwarm(this, 0, 0,2, new ArrayList<>(List.of(new Pair(1, 2), new Pair(1, 2), new Pair(2, 1), new Pair(1, 1), new Pair(1, 1)))));//GT-cards_II_IT_019.jpg
        mainDeck.add(new MeteorSwarm(this, 0, 0,2, new ArrayList<>(List.of(new Pair(2, 2), new Pair(2, 2), new Pair(1, 4), new Pair(1, 4)))));//GT-cards_II_IT_0110.jpg
        mainDeck.add(new MeteorSwarm(this, 0, 0,2, new ArrayList<>(List.of(new Pair(1, 2), new Pair(1, 2), new Pair(2, 3), new Pair(1, 3), new Pair(1, 3)))));//GT-cards_II_IT_0111.jpg

        mainDeck.add(new Planets(this, 0, 2,1, new HashMap<>(Map.of(1, new ArrayList<>(List.of(4,2,1,1,1)), 2, new ArrayList<>(List.of(4,3,1)), 3, new ArrayList<>(List.of(4, 1,1,1)),4, new ArrayList<>(List.of(4, 2))))));//GT-cards_I_IT_0112.jpg
        mainDeck.add(new Planets(this, 0, 2,1, new HashMap<>(Map.of(1, new ArrayList<>(List.of(4,4)), 2, new ArrayList<>(List.of(4,1,1)), 3, new ArrayList<>(List.of(3))))));//GT-cards_I_IT_0113.jpg
        mainDeck.add(new Planets(this, 0, 3,1, new HashMap<>(Map.of(1, new ArrayList<>(List.of(3,2,1,1)), 2, new ArrayList<>(List.of(3,3))))));//GT-cards_I_IT_0114.jpg
        mainDeck.add(new Planets(this, 0, 1,1, new HashMap<>(Map.of(1, new ArrayList<>(List.of(2,2)), 2, new ArrayList<>(List.of(3)), 3, new ArrayList<>(List.of(1,1,1))))));//GT-cards_I_IT_0115.jpg
        mainDeck.add(new Planets(this, 0, 4,2, new HashMap<>(Map.of(1, new ArrayList<>(List.of(4,4,4,3)), 2, new ArrayList<>(List.of(4,4,2,2)), 3, new ArrayList<>(List.of(4,1,1,1,1))))));//GT-cards_II_IT_0112.jpg
        mainDeck.add(new Planets(this, 0, 3,2, new HashMap<>(Map.of(1, new ArrayList<>(List.of(4,4)), 2, new ArrayList<>(List.of(2,2,2,2))))));//GT-cards_II_IT_0113.jpg
        mainDeck.add(new Planets(this, 0, 2,2, new HashMap<>(Map.of(1, new ArrayList<>(List.of(4,3)), 2, new ArrayList<>(List.of(3,2,1)),3, new ArrayList<>(List.of(2,2)), 4, new ArrayList<>(List.of(3))))));//GT-cards_II_IT_0114.jpg
        mainDeck.add(new Planets(this, 0, 3,2, new HashMap<>(Map.of(1, new ArrayList<>(List.of(2,2,2,2)), 2, new ArrayList<>(List.of(3,3)),3, new ArrayList<>(List.of(1,1,1,1))))));//GT-cards_II_IT_0115.jpg

        mainDeck.add(new CombatZone(this, 0, 0,1, new ArrayList<>(List.of(new Action("passenger","days", 3,null), new Action("heater","passenger", 2, null), new Action("drill", null,0,List.of(new Pair(1,4), new Pair(2, 4)))))));//GT-cards_I_IT_0116.jpg
        mainDeck.add(new CombatZone(this, 0, 0,2, new ArrayList<>(List.of(new Action("drill","days", 4,null), new Action("heater","cargo", 3, null), new Action("passenger", null,0,List.of(new Pair(1,2),new Pair(1,1),new Pair(1,3), new Pair(2, 4)))))));//GT-cards_II_IT_0116.jpg

        mainDeck.add(new AbandonedShip(this, 3, 1,1, 2));//GT-cards_I_IT_0117.jpg
        mainDeck.add(new AbandonedShip(this, 4, 1,1, 3));//GT-cards_I_IT_0118.jpg
        mainDeck.add(new AbandonedShip(this, 6, 1,2, 4));//GT-cards_II_IT_0117.jpg
        mainDeck.add(new AbandonedShip(this, 8, 2,2, 5));//GT-cards_II_IT_0118.jpg

        mainDeck.add(new AbandonedStation(this, 0, 1,1, 5, new ArrayList<>(List.of(3,2))));//GT-cards_I_IT_0119.jpg
        mainDeck.add(new AbandonedStation(this, 0, 1,1, 6, new ArrayList<>(List.of(4,4))));//GT-cards_I_IT_0120.jpg
        mainDeck.add(new AbandonedStation(this, 0, 1,2, 7, new ArrayList<>(List.of(4,3))));//GT-cards_II_IT_0119.jpg
        mainDeck.add(new AbandonedStation(this, 0, 2,2, 8, new ArrayList<>(List.of(3,3,2))));//GT-cards_II_IT_0120.jpg


        shuffleMainDeck();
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

//        System.out.println(this.mainDeck.size());
//
//        System.out.println(level1Cards.size());
//        System.out.println(level2Cards.size());

        // Conta quante carte di ciascun livello sono nel mainDeck, fino a un massimo di 4 livello 1 e 8 livello 2
        while (i < this.mainDeck.size()) {

            Card c = mainDeck.get(i);

//            System.out.println(c);
//
//            System.out.println(c.getLevel());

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
//                        System.out.println("Carta di livello 1 aggiunta!");

                    } else if (card.getLevel() == 2 && level2 < 2) {

                        subDeck.add(card);
                        level2++;
                        used.set(j, 0);
//                        System.out.println("Carta di livello 2 aggiunta!");

                    }
                }
                if (subDeck.size() == 3) break;
            }
        }


        // For per il testing
        for(int u = 0; u < 4; u++) {
            //System.out.println("La lunghezza del deck " + (u + 1) + " è :" + this.subdecks[u].size());
        }

        // Imposta le carte del quarto subdeck come non accessibili
        for (Card card : this.subdecks[3]) {
            card.setAccessible(false);
            //System.out.println("Carta del subdeck 4 impostata a false!");
        }

        // Unisce tutti i subdeck nel gameDeck
        for (List<Card> deck : subdecks) {
            this.gameDeck.addAll(deck);
        }

//        // Imposta tutte le carte del gameDeck come non accessibili
//        for (Card card : this.gameDeck) {
//
//            card.setAccessible(false);
//            System.out.println("Tutti settati a false nel gamedeck!");
//
//        }

    }
    public List <Card> getGameDeck() {
        return this.gameDeck;
    }


    /**
     * Rende tutte le carte del gameDeck accessibili e lo mescola finché la prima carta non è di livello 2.
     * Garantisce che il primo evento della partita sia sufficientemente impegnativo.
     */
    public void initializeGameDeck() {
        for (Card card : this.gameDeck) {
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
