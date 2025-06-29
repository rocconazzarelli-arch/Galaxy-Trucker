package Model;

import Controller.*;
import Message.GenericConfirmationMessage;

import java.io.Serializable;
import java.util.List;

// Carta evento "Stardust" che premia i giocatori in base al numero di connettori aperti sulla loro nave.
// Ogni razzo avanza di tanti passi quanti sono i connettori aperti sulla plancia del giocatore.
public class Stardust extends Card implements Serializable {
    /**
     * Costruttore della carta Stardust.
     * @param deck Mazzo di provenienza
     * @param credit Crediti associati alla carta
     * @param steps Passi base (non utilizzati direttamente)
     * @param cardLevel Livello della carta
     */
    public Stardust(Deck deck, int credit, int steps, int cardLevel, int cardId) {
        super(deck, credit, steps, cardLevel, cardId); // Chiamata esplicita al costruttore di Card
    }

    /**
     * Applica l'effetto della carta Stardust:
     * ogni razzo avanza di un numero di passi pari al numero di connettori aperti sulla plancia del rispettivo giocatore.
     * Dopo aver mosso tutti i razzi, passa alla prossima carta avventura.
     * @param gameBoard La plancia di gioco
     * @param controller Il controller del gioco
     */
    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rocketsArray =gameBoard.getRocketArray();
        for (Rocket rocket : rocketsArray) {
            int steps= rocket.getRocketPlayer().getMyBoard().countOpenConnectors();
            System.out.println("Open connectors of "+ rocket.getRocketPlayer().getNickname() + " are: " + steps);
            controller.update(new GenericConfirmationMessage(rocket.getRocketPlayer().getNickname(), true,"Open connectors of "+ rocket.getRocketPlayer().getNickname() + " are: " + steps));
            gameBoard.movePlayer(rocket, -steps);
        }
        controller.startNextAdventureCard();
        return;
    }

    /**
     * Metodo del pattern Visitor per la carta Stardust.
     * @param visitor Visitor da applicare
     * @param gameboard La plancia di gioco
     * @param controller Il controller del gioco
     */
    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard, Controller controller) {
        visitor.visit(this, gameboard, controller);
    }



}
