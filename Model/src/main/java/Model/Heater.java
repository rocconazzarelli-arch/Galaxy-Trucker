package Model;
import Controller.*;
import Message.*;

import java.io.Serializable;
import java.util.function.Consumer;

// Tile speciale che rappresenta un propulsore (Heater) utilizzato per il movimento nel gioco.
// Può essere di tipo singolo (1) o doppio (2, richiede batteria per massima potenza).
public class Heater extends Tile implements Serializable {
    // Array di 4 elementi che indica la direzione attiva del propulsore (dove c'è 1)
    private int[] directions;
    // Tipo del propulsore: 1 = singolo, 2 = doppio (può usare batteria per più potenza)
    private int heaterType;

    /**
     * Costruisce una tile Heater specificando connettori, posizione, direzioni attive, plancia e tipo del propulsore.
     * @param connectors array dei connettori della tile
     * @param row riga sulla board
     * @param column colonna sulla board
     * @param directions array delle direzioni attive (dove è presente il motore)
     * @param playerBoard plancia del giocatore
     * @param heaterType tipo del propulsore: 1 (singolo), 2 (doppio, richiede batteria)
     */
    public Heater(int[] connectors, int row, int column, int[] directions, PlayerBoard playerBoard, int heaterType) {
        super(connectors, row, column, playerBoard);
        this.directions = directions;
        this.heaterType = heaterType;
    }

    // Imposta le direzioni attive del propulsore
    public void setDirections(int[] directions) {
        this.directions = directions;
    }

    /**
     * Calcola la potenza del propulsore:
     * - Se tipo 1: restituisce 1.0
     * - Se tipo 2: chiede al giocatore se usare una batteria. Se accetta, restituisce 2.0, altrimenti 0.0
     * @param controller il controller di gioco
     * @param callback callback per restituire la potenza risultante
     */
    public void getValue(Controller controller, Consumer<Double> callback) {
        if (heaterType == 1) {
            callback.accept(1.0);
            return;
        }
        if (heaterType == 2) {
            if (getPlayerBoard().getNumberBatteries() == 0) {
                callback.accept(0.0);
                return;
            }

            controller.askPlayer(
                    getPlayerBoard().getPlayer().getNickname(),
                    new AskUseBatteryHeaterMessage(getPlayerBoard().getPlayer().getNickname()),
                    useBattery -> {
                        if (useBattery) {
                            getPlayerBoard().removeBatteries(controller);
                            callback.accept(2.0);
                        } else {
                            callback.accept(0.0);
                        }
                    }
            );
        }
    }

    // Restituisce l'array delle direzioni attive del propulsore
    public int[] getDirections() {
        return directions;
    }
    // Restituisce il tipo del propulsore (1 o 2)
    public int getHeaterType() {
        return this.heaterType;
    }

    /**
     * Ruota la tile Heater aggiornando sia i connettori che le direzioni attive.
     * Le direzioni vengono ruotate verso destra.
     */
    @Override
    public void rotate() {
        super.rotate(); // ruota i connectors

        //rotates the direction of the heater
        int[] directions = getDirections();
        int last = directions[directions.length - 1];
        for (int i = directions.length - 1; i > 0; i--) {
            directions[i] = directions[i - 1];
        }
        directions[0] = last;
    }
}

