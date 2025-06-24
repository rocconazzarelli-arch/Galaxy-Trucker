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
    List<List<Card>> subDecks;
    // Generatore di numeri casuali utilizzato per mescolare i mazzi
    private Random random;

    // Costruttore: (si può togliere)
    public Deck (){
        this.mainDeck = new ArrayList<>();
        this.subDecks = new ArrayList<>();
        this.gameDeck = new ArrayList<>();
        this.random = new Random();
        initializeDeck();
    }
    //Constructor for the Learning FLight
    public Deck(boolean isLearningDeck) {
        this.gameDeck = new ArrayList<>();
        this.random = new Random();

        if (isLearningDeck) {
            initializeLearningDeck();
        }else{
            this.mainDeck = new ArrayList<>();
            this.subDecks = new ArrayList<>();
            initializeDeck();
        }
    }


    private void initializeDeck() {
        mainDeck.add(new Slavers(this, 5, 1,1, 1, 6, 3)); //GT-cards_I_IT_01.jpg
        mainDeck.add(new Slavers(this, 8, 2,2, 2, 7, 4)); //GT-cards_II_IT_01.jpg
        mainDeck.add(new Smugglers(this, 0, 1,1, 3, 1, new ArrayList<>(List.of(3,2,1)) , 2));// GT-cards_I_IT_012.jpg
        mainDeck.add(new Smugglers(this, 0, 1,2, 4, 8, new ArrayList<>(List.of(4,4,3)) , 3));// GT-cards_II_IT_012.jpg
        mainDeck.add(new Pirates(this, 4, 1,1, 5,5, new ArrayList<>(List.of(new Pair(1, 2), new Pair(2, 2), new Pair(1, 2)) )));// GT-cards_I_IT_013.jpg
        mainDeck.add(new Pirates(this, 7, 2,2, 6,6, new ArrayList<>(List.of(new Pair(2, 2), new Pair(1, 2), new Pair(2, 2)) )));// GT-cards_II_IT_013.jpg

        mainDeck.add(new Stardust(this, 0, 0,1, 7));// GT-cards_I_IT_014.jpg
        mainDeck.add(new Stardust(this, 0, 0,2, 8));// GT-cards_II_IT_014.jpg
        mainDeck.add(new Epidemic(this, 0, 0,2, 9));// GT-cards_II_IT_015.jpg

        mainDeck.add(new OpenSpace(this, 0, 0,1,10, null));//GT-cards_I_IT_015.jpg
        mainDeck.add(new OpenSpace(this, 0, 0,1,11, null));//GT-cards_I_IT_016.jpg
        mainDeck.add(new OpenSpace(this, 0, 0,1, 12,null));//GT-cards_I_IT_017.jpg
        mainDeck.add(new OpenSpace(this, 0, 0,1,13, null));//GT-cards_I_IT_018.jpg
        mainDeck.add(new OpenSpace(this, 0, 0,2,14, null));//GT-cards_II_IT_016.jpg
        mainDeck.add(new OpenSpace(this, 0, 0,2,15, null));//GT-cards_II_IT_017.jpg
        mainDeck.add(new OpenSpace(this, 0, 0,2,16, null));//GT-cards_II_IT_018.jpg

        mainDeck.add(new MeteorSwarm(this, 0, 0,1, 17,new ArrayList<>(List.of(new Pair(2, 2), new Pair(1, 1), new Pair(1, 3)))));//GT-cards_I_IT_019.jpg
        mainDeck.add(new MeteorSwarm(this, 0, 0,1, 18,new ArrayList<>(List.of(new Pair(1, 2), new Pair(1, 2), new Pair(1, 2), new Pair(1, 3), new Pair(1, 4)))));//GT-cards_I_IT_0110.jpg
        mainDeck.add(new MeteorSwarm(this, 0, 0,1,19, new ArrayList<>(List.of(new Pair(2, 2), new Pair(1, 2), new Pair(2, 2)))));//GT-cards_I_IT_0111.jpg
        mainDeck.add(new MeteorSwarm(this, 0, 0,2,20, new ArrayList<>(List.of(new Pair(1, 2), new Pair(1, 2), new Pair(2, 1), new Pair(1, 1), new Pair(1, 1)))));//GT-cards_II_IT_019.jpg
        mainDeck.add(new MeteorSwarm(this, 0, 0,2, 21,new ArrayList<>(List.of(new Pair(2, 2), new Pair(2, 2), new Pair(1, 4), new Pair(1, 4)))));//GT-cards_II_IT_0110.jpg
        mainDeck.add(new MeteorSwarm(this, 0, 0,2, 22,new ArrayList<>(List.of(new Pair(1, 2), new Pair(1, 2), new Pair(2, 3), new Pair(1, 3), new Pair(1, 3)))));//GT-cards_II_IT_0111.jpg

        mainDeck.add(new Planets(this, 0, 2,1, 23, new HashMap<>(Map.of(1, new ArrayList<>(List.of(4,2,1,1,1)), 2, new ArrayList<>(List.of(4,3,1)), 3, new ArrayList<>(List.of(4, 1,1,1)),4, new ArrayList<>(List.of(4, 2))))));//GT-cards_I_IT_0112.jpg
        mainDeck.add(new Planets(this, 0, 2,1, 24, new HashMap<>(Map.of(1, new ArrayList<>(List.of(4,4)), 2, new ArrayList<>(List.of(4,1,1)), 3, new ArrayList<>(List.of(3))))));//GT-cards_I_IT_0113.jpg
        mainDeck.add(new Planets(this, 0, 3,1,25, new HashMap<>(Map.of(1, new ArrayList<>(List.of(3,2,1,1)), 2, new ArrayList<>(List.of(3,3))))));//GT-cards_I_IT_0114.jpg
        mainDeck.add(new Planets(this, 0, 1,1,26, new HashMap<>(Map.of(1, new ArrayList<>(List.of(2,2)), 2, new ArrayList<>(List.of(3)), 3, new ArrayList<>(List.of(1,1,1))))));//GT-cards_I_IT_0115.jpg
        mainDeck.add(new Planets(this, 0, 4,2, 27, new HashMap<>(Map.of(1, new ArrayList<>(List.of(4,4,4,3)), 2, new ArrayList<>(List.of(4,4,2,2)), 3, new ArrayList<>(List.of(4,1,1,1,1))))));//GT-cards_II_IT_0112.jpg
        mainDeck.add(new Planets(this, 0, 3,2, 28, new HashMap<>(Map.of(1, new ArrayList<>(List.of(4,4)), 2, new ArrayList<>(List.of(2,2,2,2))))));//GT-cards_II_IT_0113.jpg
        mainDeck.add(new Planets(this, 0, 2,2, 29, new HashMap<>(Map.of(1, new ArrayList<>(List.of(4,3)), 2, new ArrayList<>(List.of(3,2,1)),3, new ArrayList<>(List.of(2,2)), 4, new ArrayList<>(List.of(3))))));//GT-cards_II_IT_0114.jpg
        mainDeck.add(new Planets(this, 0, 3,2, 30, new HashMap<>(Map.of(1, new ArrayList<>(List.of(2,2,2,2)), 2, new ArrayList<>(List.of(3,3)),3, new ArrayList<>(List.of(1,1,1,1))))));//GT-cards_II_IT_0115.jpg

        mainDeck.add(new CombatZone(this, 0, 0,1, 31, new ArrayList<>(List.of(new Action("passenger","days", 3,null), new Action("heater","passenger", 2, null), new Action("drill", null,0,List.of(new Pair(1,4), new Pair(2, 4)))))));//GT-cards_I_IT_0116.jpg
        mainDeck.add(new CombatZone(this, 0, 0,2, 32,new ArrayList<>(List.of(new Action("drill","days", 4,null), new Action("heater","cargo", 3, null), new Action("passenger", null,0,List.of(new Pair(1,2),new Pair(1,1),new Pair(1,3), new Pair(2, 4)))))));//GT-cards_II_IT_0116.jpg

        mainDeck.add(new AbandonedShip(this, 3, 1,1, 33, 2));//GT-cards_I_IT_0117.jpg
        mainDeck.add(new AbandonedShip(this, 4, 1,1, 34,3));//GT-cards_I_IT_0118.jpg
        mainDeck.add(new AbandonedShip(this, 6, 1,2, 35,4));//GT-cards_II_IT_0117.jpg
        mainDeck.add(new AbandonedShip(this, 8, 2,2, 36,5));//GT-cards_II_IT_0118.jpg

        mainDeck.add(new AbandonedStation(this, 0, 1,1, 37, 5, new ArrayList<>(List.of(3,2))));//GT-cards_I_IT_0119.jpg
        mainDeck.add(new AbandonedStation(this, 0, 1,1,38, 6, new ArrayList<>(List.of(4,4))));//GT-cards_I_IT_0120.jpg
        mainDeck.add(new AbandonedStation(this, 0, 1,2,39, 7, new ArrayList<>(List.of(4,3))));//GT-cards_II_IT_0119.jpg
        mainDeck.add(new AbandonedStation(this, 0, 2,2, 40,8, new ArrayList<>(List.of(3,3,2))));//GT-cards_II_IT_0120.jpg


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


        // Seleziona le carte dai primi 12
        for (Card c : mainDeck) {
            if (c.getLevel() == 1 && level1Cards.size() < 4) {
                level1Cards.add(c);
            } else if (c.getLevel() == 2 && level2Cards.size() < 8) {
                level2Cards.add(c);
            }
        }

        //Creo i 4 sottomazzi
        for (int i = 0; i < 4; i++) {
            List<Card> subdeck = new ArrayList<>();

            // Aggiungi 1 carta di livello 1 e 2 carte di livello 2 a ciascun subdeck
            subdeck.add(level1Cards.get(i));  // 1 carta di livello 1
            subdeck.add(level2Cards.get(i * 2));  // 1° carta di livello 2
            subdeck.add(level2Cards.get(i * 2 + 1));  // 2° carta di livello 2

            subDecks.add(subdeck);
        }

        // Imposta le carte del quarto subdeck come non accessibili
        for (Card card : subDecks.get(3)) {
            card.setAccessible(false);
        }

        // Unisce tutti i subdeck nel gameDeck
        for (List<Card> deck : subDecks) {
            this.gameDeck.addAll(deck);
        }
    }

    public List <Card> getGameDeck() {
        return this.gameDeck;
    }


    /**
     * Rende tutte le carte del gameDeck accessibili e lo mescola.
     */
    public void initializeGameDeck() {
        for (Card card : this.gameDeck) {
            card.setAccessible(true);
        }
        Collections.shuffle(gameDeck, random);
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

    /**
     * Pesca una carta dal sottomazzo indicato
     * @return la prima carta del subdeck indicato
     */
    public Card pickCardFrom(int index){
        Card card = null;
        if (index < 1 || index > 4) {
            System.out.println("Invalid subdeck index: " + index + ". Yu must choose between subdeck 1, 2 or 3.");
        }else{
            for (Card c : subDecks.get(index-1)) {
                if (c.isAccessible()) {
                    card = c;
                    c.setAccessible(false);
                    break;
                }
            }
            if (card == null) {
                System.out.println("No accessible cards left in deck " + index);
            }
        }
        return card;
    }

    //VOLO DI PROVA
    private void initializeLearningDeck() {
        gameDeck.add(new Smugglers(this, 0, 1,1, 3,1, new ArrayList<>(List.of(3,2,1)) , 2));// GT-cards_I_IT_012.jpg //

        gameDeck.add(new Stardust(this, 0, 0,1, 7));// GT-cards_I_IT_014.jpg //

        gameDeck.add(new OpenSpace(this, 0, 0,1, 10,null));//GT-cards_I_IT_015.jpg//

        gameDeck.add(new MeteorSwarm(this, 0, 0,1, 17,new ArrayList<>(List.of(new Pair(2, 2), new Pair(1, 1), new Pair(1, 3)))));//GT-cards_I_IT_019.jpg//

        gameDeck.add(new Planets(this, 0, 2,1, 24, new HashMap<>(Map.of(1, new ArrayList<>(List.of(4,4)), 2, new ArrayList<>(List.of(4,1,1)), 3, new ArrayList<>(List.of(3))))));//GT-cards_I_IT_0113.jpg//

        gameDeck.add(new CombatZone(this, 0, 0,1, 31, new ArrayList<>(List.of(new Action("passenger","days", 3,null), new Action("heater","passenger", 2, null), new Action("drill", null,0,List.of(new Pair(1,4), new Pair(2, 4)))))));//GT-cards_I_IT_0116.jpg //

        gameDeck.add(new AbandonedShip(this, 4, 1,1, 34, 3));//GT-cards_I_IT_0118.jpg//

        gameDeck.add(new AbandonedStation(this, 0, 1,1, 37,5, new ArrayList<>(List.of(3,2))));//GT-cards_I_IT_0119.jpg//
    }
}
