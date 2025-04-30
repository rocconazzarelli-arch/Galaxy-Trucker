package Model;
import Controller.*;
import Message.*;

import java.io.Serializable;
import java.util.function.Consumer;

// Rappresenta una tile di tipo trapano (Drill), utilizzata per scavare durante le fasi di esplorazione.
// Ogni trapano ha una direzione e un tipo (1 o 2) che ne determina la potenza.
public class Drill extends Tile implements Serializable {
    // Array di 4 elementi che rappresenta le direzioni della punta del trapano.
    // L'indice in cui c'è 1 indica la direzione attiva (0: sinistra, 1: su, 2: destra, 3: giù).
    private int[] directions;//array di 4 elementi che ha la punta dove c'è 1
    // Tipo del trapano: 1 per trapano base, 2 per trapano avanzato (richiede batteria per piena potenza)
    private int drillType; // 1 o 2

    // Costruttore
    public Drill(int[] connectors, int row, int column, PlayerBoard playerBoard, int drillType, int[] directions) {
        super(connectors, row, column, playerBoard);
        this.directions = directions;
        this.drillType = drillType;
    }

    /**
     * Calcola la potenza del trapano in base alla sua direzione e al tipo.
     * Se il trapano è di tipo 2 e punta verso l'alto o in altre direzioni, può richiedere una batteria per funzionare.
     * Richiede l'interazione del giocatore tramite il controller per decidere se usare una batteria.
     * Il risultato viene restituito tramite callback: 2.0 (piena potenza), 1.0, 0.5 (potenza base), oppure 0.0 (senza potenza).
     */
    public void getPower(Controller controller, Consumer<Double> callback) {
        if (directions[1] == 1 && drillType == 2) {
            if (getPlayerBoard().getNumberBatteries() == 0) {
                callback.accept(0.0);
                return;
            }

            controller.askPlayer(
                    getPlayerBoard().getPlayer().getNickname(),
                    new AskUseBatteryDrillMessage(getPlayerBoard().getPlayer().getNickname()),
                    useBattery -> {
                        if (useBattery) {
                            getPlayerBoard().removeBatteries(controller);
                            callback.accept(2.0);
                        } else {
                            callback.accept(0.0);
                        }
                    }
            );
            return;
        }

        if ((directions[0] == 1 || directions[2] == 1 || directions[3] == 1) && drillType == 2) {
            if (getPlayerBoard().getNumberBatteries() == 0) {
                callback.accept(0.0);
                return;
            }

            controller.askPlayer(
                    getPlayerBoard().getPlayer().getNickname(),
                    new AskUseBatteryDrillMessage(getPlayerBoard().getPlayer().getNickname()),
                    useBattery -> {
                        if (useBattery) {
                            getPlayerBoard().removeBatteries(controller);
                            callback.accept(1.0); // drillType = 2 / 2 = 1
                        } else {
                            callback.accept(0.0);
                        }
                    }
            );
            return;
        } else if ((directions[0] == 1 || directions[2] == 1 || directions[3] == 1) && drillType == 1) {
            callback.accept(0.5);
            return;
        } else{
            callback.accept(1.0);
        }

        callback.accept((double) drillType);
    }

    // Restituisce l'array delle direzioni attive del trapano
    public int[] getDirections(){
        return this.directions;
    }
    // Imposta l'array delle direzioni attive del trapano
    public void setDirections(int[] directions) {
        this.directions = directions;
    }

    /**
     * Ruota la tile e aggiorna anche l'orientamento della direzione del trapano.
     * La rotazione è effettuata ruotando gli elementi dell'array `directions` verso destra.
     */
    @Override
    public void rotate() {
        super.rotate(); // ruota i connectors

        //rotates the direction of the drill
        int[] directions = getDirections();
        int last = directions[directions.length - 1];
        for (int i = directions.length - 1; i > 0; i--) {
            directions[i] = directions[i - 1];
        }
        directions[0] = last;
    }
}
