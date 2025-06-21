package Model;
import Controller.*;
import Message.*;

import java.io.Serializable;
import java.util.concurrent.CompletableFuture;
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
    public Drill(int[] connectors, int row, int column, PlayerBoard playerBoard,String id, int drillType) {
        super(connectors, row, column, playerBoard,id);
        this.directions = new int[]{0, 1, 0, 0};
        this.drillType = drillType;
    }

    public int getDrillType() {
        return drillType;
    }

    /**
     * Calcola la potenza del trapano in base alla sua direzione e al tipo.
     * Se il trapano è di tipo 2 e punta verso l'alto o in altre direzioni, può richiedere una batteria per funzionare.
     * Richiede l'interazione del giocatore tramite il controller per decidere se usare una batteria.
     * Il risultato viene restituito tramite callback: 2.0 (piena potenza), 1.0, 0.5 (potenza base), oppure 0.0 (senza potenza).
     */
    public CompletableFuture<Double> getPowerAsync(Controller controller) {
        CompletableFuture<Double> future = new CompletableFuture<>();

        if (drillType == 1) {
            // If the direction is UP, it's full power (1.0), otherwise it's half power (0.5)
            if (directions[1] == 1) {
                future.complete(1.0); // Full power
            } else {
                future.complete(0.5); // Half power
            }
            return future;
        }else if (directions[1] == 1 && drillType == 2) {
            if (getPlayerBoard().getNumberBatteries() == 0) {
                future.complete(0.0);
                return future;
            }

            controller.askPlayerAsync(
                    getPlayerBoard().getPlayer().getNickname(),
                    new AskUseBatteryDrillMessage(getPlayerBoard().getPlayer().getNickname())
            ).thenAccept(useBattery -> {
                if (useBattery) {
                    getPlayerBoard().removeBatteries(controller);
                    future.complete(2.0);
                } else {
                    future.complete(0.0);
                }
            });
            return future;
        } else if ((directions[0] == 1 || directions[2] == 1 || directions[3] == 1) && drillType == 2) {
            if (getPlayerBoard().getNumberBatteries() == 0) {
                future.complete(0.0);
                return future;
            }

            controller.askPlayerAsync(
                    getPlayerBoard().getPlayer().getNickname(),
                    new AskUseBatteryDrillMessage(getPlayerBoard().getPlayer().getNickname())
            ).thenAccept(useBattery -> {
                if (useBattery) {
                    getPlayerBoard().removeBatteries(controller);
                    future.complete(1.0); // drillType = 2 / 2 = 1
                } else {
                    future.complete(0.0);
                }
            });
            return future;
        }
        return future;
    }
    /**Method used when the player is offline, so the dill of type 2 is automatically 0*/
    public double getPower() {
        if (drillType == 1) {
            // If the direction is UP, it's full power (1.0), otherwise it's half power (0.5)
            if (directions[1] == 1) {
                return 1;
            } else {
                return 0.5;
            }
        }else{
            return 0;
        }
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

    @Override
    public String getSymbol() {
        return "D";  // Symbol for Drill tile
    }
}
