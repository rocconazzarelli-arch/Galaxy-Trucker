package Model;

import java.io.Serializable;

// Classe base per rappresentare una tile generica nella nave del giocatore.
// Ogni tile ha una posizione (riga, colonna), un riferimento alla plancia del giocatore e connettori per i collegamenti.
public class Tile implements Serializable {
    // Riga della plancia in cui si trova la tile
    public int row;

    // Colonna della plancia in cui si trova la tile
    public int column;

    // Plancia del giocatore a cui appartiene la tile
    private PlayerBoard playerBoard;

    // Array di connettori nei quattro lati: [sinistra, alto, destra, basso]
    public int[] connectors; //[sx, up, dx, down]

    //Name of the tile
    public String id;

    // Costruttore della tile: inizializza connettori, posizione e plancia associata
    public Tile(int[] connectors, int row, int column, PlayerBoard playerBoard, String id) {
        this.connectors = connectors;
        this.row = row;
        this.column = column;
        this.playerBoard = playerBoard;
        this.id= id;
    }

    // Restituisce l'array dei connettori della tile
    public int[] getConnectors() {
        return this.connectors;
    }

    public String getImageId(){
        return id;
    }

    /**
     * Riserva la tile per il giocatore specificato.
     * La tile viene inserita nello stock iniziale della plancia del giocatore se c'è spazio.
     * @param player Giocatore che desidera riservare la tile
     */
    public void reserveTile(Player player) {
        PlayerBoard board = player.getMyBoard();
        this.playerBoard = board; //I'm assigning this tile to the player board since the player needs to use it if he wants to reserve it
        Tile[] stock = board.getStockInitialArray();
        for (int i = 0; i < stock.length; i++) {
            if (stock[i] == null) {
                stock[i] = this; // Inserisce la Tile nello stock
                return;
            }
        }
        //If the array is full
        System.out.println("Error: the stock is full");
    }

    /**
     * Ruota la tile verso destra, aggiornando l'array dei connettori.
     * [sx, up, dx, down] → [down, sx, up, dx]
     */
    public void rotate() {
        int[] connectors = getConnectors();
        int last = connectors[connectors.length - 1];
        for (int i = connectors.length - 1; i > 0; i--) {
            connectors[i] = connectors[i - 1];
        }
        connectors[0] = last;
    }


    // Restituisce la plancia a cui appartiene la tile
    public PlayerBoard getPlayerBoard() {
        return playerBoard;
    }

    // Imposta la plancia a cui appartiene la tile
    public void setPlayerBoard(PlayerBoard playerBoard) {
        this.playerBoard = playerBoard;
    }

    // Restituisce la riga della tile
    public int getRow() {
        return row;
    }

    // Imposta la riga della tile
    public void setRow(int roww) {
        this.row = roww;
    }

    // Restituisce la colonna della tile
    public int getCol() {
        return column;
    }

    // Imposta la colonna della tile
    public void setCol(int column) {
        this.column = column;
    }

    // Default getSymbol implementation for generic tiles
    public String getSymbol() {
        return " "; // Empty tile symbol, to be overridden by subclasses
    }


}
