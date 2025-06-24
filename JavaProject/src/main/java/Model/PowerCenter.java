package Model;

import java.io.Serializable;

// Tile speciale che rappresenta un modulo di alimentazione (PowerCenter).
// Contiene un numero massimo di batterie e consente l'utilizzo delle stesse per potenziare altre tile.
public class PowerCenter extends Tile implements Serializable {
    // Numero massimo di batterie che la tile può contenere
    public int capacityBattery; // how many batteries can be allocated into the tile
    // Numero di batterie attualmente disponibili per l'uso
    private int availableBattery; //how many batteries are available to use

    /**
     * Costruttore della tile PowerCenter.
     * Inizializza la tile con la capacità di batterie e imposta la disponibilità iniziale pari alla capacità.
     * @param connectors Array dei connettori della tile
     * @param row Riga della plancia
     * @param column Colonna della plancia
     * @param playerBoard Plancia del giocatore
     * @param capacityBattery Capacità massima di batterie della tile*/
    //Costruttore
    public PowerCenter(int[] connectors, int row, int column, PlayerBoard playerBoard, String id, int capacityBattery) {
        super(connectors, row, column, playerBoard, id);
        this.capacityBattery = capacityBattery;
        this.availableBattery = capacityBattery; //at the beginning the availability is equal to the capacity
    }

    // Restituisce il numero di batterie attualmente disponibili sulla tile
    //check the number of batteries available on the tile
    public int checkBattery(){
        return availableBattery;
    }

    /**
     * Rimuove una batteria dalla tile, se disponibile.
     * @return true se la batteria è stata rimossa, false altrimenti (in caso di esaurimento)
     */
    //removes battery
    public Boolean removeBattery(){
        if (availableBattery>0 ){
            availableBattery --;
            return true;
        }else {
            System.out.println("Not enough batteries in this tile");
            return false;
        }
    }

    public void addBattery(){
        availableBattery ++;
    }

    @Override
    public String getSymbol() {
        return "C";  // Symbol for Powercenter tile
    }

}
