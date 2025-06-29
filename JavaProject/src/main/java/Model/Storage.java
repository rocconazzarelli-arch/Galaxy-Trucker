package Model;

import Controller.Controller;
import Message.GenericConfirmationMessage;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
// Tile speciale che rappresenta un modulo di stoccaggio per carichi.
// Ogni Storage ha una capacità massima, può contenere o meno carichi rossi, e conserva un elenco di carichi presenti.
public class Storage extends Tile implements Serializable {
    // Capacità massima dello storage (numero massimo di cargo che può contenere)
    private int capacity;

    // Flag che indica se il modulo può contenere cargo di tipo rosso (valore 4)
    private boolean canRed;

    // Lista dei valori dei cargo attualmente contenuti nello storage
    // 4 = rosso, 3 = giallo, 2 = verde, 1 = blu
    private List<Integer> cargoValues;

    /**
     * Costruttore della tile Storage.
     * @param connectors Array dei connettori della tile
     * @param row Riga della plancia
     * @param column Colonna della plancia
     * @param playerBoard Plancia del giocatore
     * @param capacity Capacità massima dello storage
     * @param canRed True se può contenere cargo rosso
     */
    public Storage(int[] connectors, int row, int column, PlayerBoard playerBoard,String id, int capacity, boolean canRed) {
        super(connectors, row, column, playerBoard, id);
        this.capacity = capacity;
        this.canRed = canRed;
        this.cargoValues = new ArrayList<>();
    }

    // Restituisce lo spazio disponibile nello storage (capacità - numero cargo presenti)
    public int checkCapacity() {
        int numCargo= cargoValues.size();
        return capacity - numCargo;
    }

    // Restituisce true se lo storage può contenere cargo rossi
    public boolean checkRed() {
        return canRed;
    }

    // Calcola e restituisce la somma dei valori dei cargo presenti nello storage
    public int checkTotalValue() {
        int total = 0;
        for (int value : cargoValues) { // Itera direttamente sugli elementi della lista
            total += value;
        }
        return total;
    }

    /**
     * Tenta di aggiungere un cargo allo storage.
     * Verifica se è rosso (e se è permesso), e se c'è spazio disponibile.
     * @param type Tipo di cargo (valore da 1 a 4)
     * @return true se l'aggiunta ha avuto successo, false altrimenti
     */
    public boolean addCargo(int type){
        // Controllo per il cargo rosso
        if (type == 4 && !this.canRed) {
            System.out.println("Error: This storage (row "+ this.row + ", column " + column + ") can't contain a red cargo.");
            return false;
        }

        // Controllo se c'è spazio disponibile
        if (checkCapacity() > 0) {
            cargoValues.add(type); //aggiungo alla lista
            System.out.println("Cargo " + type + " added to storage in row " + row + " column " + column + ".");
            return true;
        } else {
            System.out.println("Error: Not enough space to add cargo in row " + row + " column " + column + ".");
            return false;
        }
    }
    /**
     * Rimuove il primo cargo dello specifico tipo dallo storage, se presente.
     * @param type Tipo di cargo da rimuovere
     * @return true se il cargo è stato rimosso, false se non trovato
     */
    public boolean removeCargo(int type){
        if (cargoValues.contains(type)) {
            cargoValues.remove((Integer) type); // Rimuove il primo valore uguale a type
            return true;
        } else {
            System.out.println("Error: No " + type + " cargo found.");
            return false;
        }
    }

    // Restituisce la lista dei cargo attualmente contenuti nello storage
    public List<Integer> getCargoValues() {
        return cargoValues;
    }

    @Override
    public String getSymbol() {
        return "C";  // Symbol for Storage tile
    }
}
