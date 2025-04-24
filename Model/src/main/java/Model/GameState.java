package Model;

// Enumerazione che rappresenta tutti i possibili stati in cui può trovarsi il gioco durante il suo ciclo di vita.
// Utilizzata per controllare il flusso di esecuzione tra login, costruzione, volo, e fasi intermedie.
public enum GameState {
    LOGIN,
    BUILDING, //costruendo la nave
    FLIGHT,
    STARTING,
    PRE_GAME,
    END
}