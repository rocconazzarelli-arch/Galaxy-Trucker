package Model;

import java.io.Serializable;

// Classe che rappresenta il razzo di un giocatore.
// Tiene traccia del giocatore associato, della posizione sulla board e del numero di round completati.
public class Rocket implements Serializable {

    // Giocatore associato a questo razzo
    private Player rocketPlayer;

    // Numero di round completati dal razzo
    private int numRounds;

    // Posizione attuale del razzo sulla board
    private int boardLocation;

    /**
     * Costruttore del razzo.
     * @param rocketPlayer Giocatore associato al razzo
     * @param boardLocation Posizione iniziale del razzo sulla board
     * @param numRounds Numero di round iniziali completati
     */
    public Rocket(Player rocketPlayer, int boardLocation, int numRounds) {
        this.boardLocation = boardLocation;
        this.rocketPlayer = rocketPlayer;
        this.numRounds = numRounds;
    }

    // Restituisce il giocatore associato al razzo
    public Player getRocketPlayer() {
        return rocketPlayer;
    }

    // Imposta il giocatore associato al razzo
    public void setRocketPlayer(Player rocketPlayer) {
        this.rocketPlayer = rocketPlayer;
    }

    // Restituisce il numero di round completati
    public int getNumRounds() {
        return numRounds;
    }

    // Imposta il numero di round completati
    public void setNumRounds(int numRounds) {
        this.numRounds = numRounds;
    }

    // Restituisce la posizione attuale del razzo sulla board
    public int getBoardLocation() {
        return boardLocation;
    }

    // Imposta la posizione del razzo sulla board
    public void setBoardLocation(int boardLocation) {
        this.boardLocation = boardLocation;
    }

    // Metodo placeholder per resettare lo stato del razzo (attualmente vuoto)
    public void resetState() {
    }
}
