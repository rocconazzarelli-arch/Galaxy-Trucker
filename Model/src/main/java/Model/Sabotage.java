package Model;
import Controller.*;

import java.io.Serializable;
import java.util.List;
import java.util.Random;

// Carta evento "Sabotage" che colpisce il giocatore con la minore potenza passeggeri.
// Tenta di danneggiare la sua nave colpendo fino a 3 volte una tile in posizioni casuali.
public class Sabotage extends Card implements Serializable {
    /**
     * Costruttore della carta Sabotage.
     * @param deck Mazzo da cui proviene la carta
     * @param credit Crediti assegnati (non usati in questa carta)
     * @param steps Passi da compiere (non usati in questa carta)
     * @param cardLevel Livello della carta
     */
    public Sabotage(Deck deck, int credit, int steps, int cardLevel) {
        super(deck, credit, steps, cardLevel);
    }

    /**
     * Applica l'effetto della carta Sabotage:
     * seleziona il giocatore con la minore potenza passeggeri, poi prova 3 volte a colpire una tile a coordinate casuali.
     * Se una tile viene colpita, viene rimossa e si controllano le connessioni; altrimenti si prosegue fino a 3 tentativi.
     * Al termine, passa alla prossima carta avventura.
     * @param gameBoard La plancia di gioco
     * @param controller Il controller che gestisce la partita
     */
    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rocketsArray = gameBoard.getRocketArray();
        if (rocketsArray.size() == 1) { //if there's only one player, this card is skippable
            controller.startNextAdventureCard();
            return;
        }
        int min = 1000;
        Rocket loser=null;
        for (Rocket rocket : rocketsArray) {
            int current= rocket.getRocketPlayer().getMyBoard().checkPassengersPower();
            if (current<min) { //se uguali salvo quello più avanti
                min=current;
                loser= rocket;
            }
        } //in loser ho salvato il rocket del giocatore con minor equipaggio
        Tile[][] matrix = loser.getRocketPlayer().getMyBoard().getMatrixBoard(); // matrice del loser
        Random random = new Random();
        for (int attempt = 0; attempt < 3; attempt++) {
            // Tiro due dadi per la colonna
            int die1 = random.nextInt(6) + 1;
            int die2 = random.nextInt(6) + 1;
            int col = die1 + die2;

            // Tiro due dadi per la riga
            int die3 = random.nextInt(6) + 1;
            int die4 = random.nextInt(6) + 1;
            int row = die3 + die4;
            if (matrix[row][col] != null) {
                System.out.println("Sabotage: tile hit in (" + row + ", " + col + ")");
                loser.getRocketPlayer().getMyBoard().deleteTile(row, col);
                loser.getRocketPlayer().getMyBoard().checkBoardConnections();
                return;
            } else {
                System.out.println("No tile in (" + row + ", " + col + ")");
            }
        }
        controller.startNextAdventureCard();
        return;
    }

    /**
     * Metodo del pattern Visitor per la carta Sabotage.
     * @param visitor Visitor da applicare
     * @param gameboard La plancia di gioco
     * @param controller Il controller del gioco
     */
    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard, Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}