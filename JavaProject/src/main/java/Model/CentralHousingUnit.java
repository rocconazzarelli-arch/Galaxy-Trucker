package Model;

import Controller.Controller;
import Message.GenericConfirmationMessage;

import java.io.Serializable;

// Tile centrale abitativa che ospita astronauti.
// Ogni unità centrale inizia con 2 astronauti e può aggiungerne o rimuoverne in base agli eventi di gioco.
public class CentralHousingUnit extends Tile implements Serializable {
    // Numero di astronauti attualmente presenti nella tile
    private int numAstronauts;

    /**
     * Costruisce una CentralHousingUnit inizializzando connettori, posizione, plancia del giocatore e astronauti iniziali.
     * Nota: la tile parte sempre con 2 astronauti indipendentemente dal parametro passato.
     * @param connectors Array dei connettori della tile
     * @param row Riga sulla board
     * @param column Colonna sulla board
     * @param playerBoard La plancia del giocatore proprietario
     */
    //costruttore
    public CentralHousingUnit(int[] connectors, int row, int column, PlayerBoard playerBoard, String id) {
        super(connectors, row, column, playerBoard, id);
        this.numAstronauts = 2;
    }

    // Restituisce il numero attuale di astronauti presenti nella tile
    //metodo per contare gli astronauti a bordo
    public int countPassengers() {
        return numAstronauts;
    }

    // Aggiunge 2 astronauti all'unità abitativa
    //metodo per aggiungere astronauti
    public void setAstronauts(){
        numAstronauts+= 2;
    }

    /**
     * Rimuove 1 astronauta dalla tile, se disponibile.
     * @return true se la rimozione è avvenuta, false altrimenti
     */
    // Removes 1 astronaut
    public boolean removeAstronauts(){
        if (numAstronauts>0) {
            numAstronauts -= 1;
            return true;
        } else {
            System.out.println("Not enough astronauts");
            return false;
        }
    }

    /**
     * Simula la perdita di 1 astronauta a causa di un'epidemia.
     * Stampa un messaggio di conferma o avviso se non ci sono astronauti.
     */
    public void epidemicAstronauts( Controller controller) {
        if (numAstronauts>0) {
            numAstronauts -= 1;
            controller.update(new GenericConfirmationMessage(this.getPlayerBoard().getPlayer().getNickname(),true,"1 astronaut eliminated from "+ row + " " + column) );
            System.out.println("1 astronaut eliminated from "+ row + " " + column);
        } else{
            System.out.println("No passengers in this housing unit");
        }
    }

    @Override
    public String getSymbol() {
        return "O";  // Symbol for Central Housing Unit
    }
}
