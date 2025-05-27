package Model;

import java.io.Serializable;
import java.util.List;

public class Action implements Serializable {
    // Condizione da verificare per applicare la penalità (es. "passenger", "heater", "drill")
    private String targetCondition; //condition to lose: "passenger", "heater", "drill"
    // Tipo di penalità da infliggere (es. "days", "passenger", "cargo"); può essere null se viene usata shootsMap
    private String penaltyType; // "days", "passenger", "cargo"
    // Valore della penalità (numero di giorni, passeggeri, o carichi persi); 0 se viene usata shootsMap
    private int penaltyValue; // num of object to lose
    // Lista di coordinate per rappresentare i colpi da sparare (formato: dimensione, direzione);
    // può essere null se viene usata penaltyType/penaltyValue
    private List<Pair> shootsMap; //size(1 small, 2 big), direction (1sx, 2up, 3dx, 4down)

    /**
     * Costruttore dell'oggetto Action.
     * Definisce una penalità o una sequenza di colpi da applicare in base a una condizione specifica.
     * Se penaltyType e penaltyValue sono definiti, shootsMap sarà null.
     * Viceversa, se si usa shootsMap, penaltyType sarà null e penaltyValue sarà 0.
     */
    public Action(String targetCondition, String penaltyType, int penaltyValue, List<Pair> shootsMap) {
        this.targetCondition = targetCondition;
        this.penaltyType = penaltyType; //null se serve la mappa
        this.penaltyValue = penaltyValue; //0 se serve la mappa
        this.shootsMap = shootsMap; // null quando vengono utilizzate penaltyType e Value
    }

    // Restituisce la condizione che attiva l'azione (es. "passenger", "heater", ecc.)
    public String getTargetCondition() {
        return targetCondition;
    }

    // Restituisce il tipo di penalità da applicare (es. "days", "passenger", "cargo")
    public String getPenaltyType() {
        return penaltyType;
    }

    // Restituisce il valore numerico associato alla penalità (es. numero di giorni, passeggeri o carichi persi)
    public int getPenaltyValue() {
        return penaltyValue;
    }

    // Restituisce la lista di colpi da sparare (size e direzione), se definita
    public List<Pair> getShootsMap() {
        return shootsMap;
    }
}
