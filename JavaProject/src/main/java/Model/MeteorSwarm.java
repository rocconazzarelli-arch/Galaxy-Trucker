package Model;
import Controller.*;
import Message.GenericConfirmationMessage;
import Message.UpdateShipMessage;
import Network.ClientConnection;

import java.io.Serializable;
import java.util.List;
import java.util.Random;

// Carta evento "MeteorSwarm" che rappresenta una pioggia di meteoriti.
// Ogni meteorite colpisce le navi dei giocatori in base a dimensione, direzione e un lancio di dadi casuale.
public class MeteorSwarm extends Card implements Serializable {
    // Lista di meteoriti da generare, ciascuno rappresentato da una coppia (dimensione, direzione).
    // dimensione: 1 = piccolo, 2 = grande | direzione: 1 = sinistra, 2 = su, 3 = destra, 4 = giù
    private List<Pair> meteoriteMap; // size(1 small, 2 big), direction (1sx, 2up, 3dx, 4down)

    /**
     * Costruttore della carta MeteorSwarm.
     * @param deck Mazzo da cui la carta proviene
     * @param credit Crediti guadagnati dopo l'evento (non sempre usati)
     * @param steps Passi che il giocatore potrebbe fare dopo l'evento
     * @param cardLevel Livello della carta
     * @param meteoriteMap Lista di coppie (dimensione, direzione) dei meteoriti
     */
    // Costruttore vuoto (aggiungilo solo se necessario)
    public MeteorSwarm(Deck deck, int credit, int steps, int cardLevel, int cardId, List<Pair> meteoriteMap ) {
        super(deck, credit, steps, cardLevel, cardId);
        this.meteoriteMap = meteoriteMap;
    }

    /**
     * Applica l'effetto della carta MeteorSwarm: per ogni meteorite nella lista,
     * viene effettuato un lancio di dadi (2d6) per determinare la traiettoria,
     * e ogni giocatore subisce il colpo tramite il metodo `meteorShoot`.
     * Alla fine, si procede alla prossima carta evento.
     * @param gameBoard La plancia di gioco
     * @param controller Il controller che gestisce la partita
     */
    //
    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rocketsArray =gameBoard.getRocketArray();
        for (Pair pair : meteoriteMap) {
            int size = pair.first;
            int direction = pair.second;
            System.out.println("The meteorite has size: "+ size + " and direction: "+ direction);
            controller.broadcast(new GenericConfirmationMessage("all", false,"The meteorite has size: "+ size + " and direction: "+ direction));
            int dice1 = new Random().nextInt(6) + 1;
            int dice2 = new Random().nextInt(6) + 1;
            int dice = dice1 + dice2;
            System.out.println("The number rolled is: "+ dice);
            controller.broadcast(new GenericConfirmationMessage("all", false,"The number rolled is: "+ dice));

            for (Rocket rocket : rocketsArray) {
                rocket.getRocketPlayer().getMyBoard().meteorShoot(size, direction, dice, controller);
            }
        }
        controller.startNextAdventureCard();
        return;
    }

    /**
     * Implementazione del pattern Visitor per la carta MeteorSwarm.
     * @param visitor Visitor da applicare
     * @param gameboard La plancia di gioco
     * @param controller Il controller di gioco
     */
    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard,  Controller controller) {
        visitor.visit(this, gameboard,  controller);
    }

}
