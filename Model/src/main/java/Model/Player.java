package Model;

import java.io.Serializable;

// Classe che rappresenta un giocatore nella partita.
// Contiene nickname, colore, punteggio, plancia personale, razzo, tile in mano e altre informazioni sullo stato di gioco.
public class Player implements Serializable {

    // Nome identificativo del giocatore
    private String nickname;

    // Punteggio accumulato dal giocatore
    private double score;

    // Colore associato al giocatore (es. rosso, blu, verde, giallo)
    private String color;

    // Plancia personale del giocatore, dove costruisce la nave
    private PlayerBoard myBoard;

    // Razzo associato al giocatore (usato nella fase di volo)
    private Rocket myRocket;

    // Tile attualmente tenuta in mano dal giocatore durante la costruzione
    private Tile tileInHand;

    // Carta pescata dal mazzo eventi
    private Card pickedCard;

    // Indica se il giocatore ha completato la fase di costruzione
    private boolean hasCompletedAssembly;


    // Costruttore del giocatore: inizializza nickname, colore, plancia e razzo
    public Player(String nickname, Double score, String color, PlayerBoard myBoard, Rocket myRocket) {
        this.nickname = nickname;
        this.score = 0;
        this.color = color;
        this.myBoard = myBoard;
        this.myRocket = myRocket;
        this.hasCompletedAssembly = false;
        this.pickedCard = null;

    }

    // Restituisce il nickname del giocatore
    public String getNickname() {
        return nickname;
    }

    // Restituisce il punteggio corrente del giocatore
    public double getScore() {
        return score;
    }

    // Aggiunge un punteggio al totale del giocatore
    public void addScore(int score) {
        this.score += score;
        System.out.println("Punteggio aggiornato per "+ getNickname() +": " + this.score);
    }

    // Restituisce il colore del giocatore
    public String getColor() {
        return color;
    }

    // Restituisce la plancia personale del giocatore
    public PlayerBoard getMyBoard() {
        return myBoard;
    }

    // Restituisce il razzo associato al giocatore
    public Rocket getMyRocket() {
        return myRocket;
    }

    // Imposta la plancia personale del giocatore
    public void setMyBoard(PlayerBoard myBoard) {
        this.myBoard = myBoard;
    }

    // Restituisce la tile attualmente in mano al giocatore
    public Tile getTileInHand() {
        return tileInHand;
    }
    // Imposta la tile che il giocatore tiene in mano
    public void setTileInHand(Tile tile) {
        this.tileInHand = tile;
    }


    // Indica se il giocatore ha completato la costruzione della nave
    public boolean hasCompletedAssembly() {
        return hasCompletedAssembly;
    }



    // Imposta se il giocatore ha completato la costruzione della nave
    public void setHasCompletedAssembly(boolean hasCompletedAssembly) {
        this.hasCompletedAssembly = hasCompletedAssembly;
    }

    // Restituisce la carta evento pescata dal giocatore
    public Card getPickedCard() {
        return pickedCard;
    }

    // Imposta la carta evento pescata dal giocatore
    public void setPickedCard(Card pickedCard) {
        this.pickedCard = pickedCard;
    }

}
