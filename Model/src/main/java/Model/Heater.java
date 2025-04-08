package Model;
import Controller.*;

public class Heater extends Tile {
    private int[] directions;//il motore punta dove c'è 1
    private int heaterType; //1 se singolo, 2 se doppio (e a batteria)
    private int value; // 1 se singolo, 2 se doppio (se si usa la batteria)

    // Costruttore
    public Heater(int[] connectors, int row, int column, PlayerBoard playerBoard, int heaterType, int value) {
        super(connectors, row, column, playerBoard);
        this.directions = directions;
        this.heaterType = heaterType;
        this.value = value;
    }

    public void setDirections(int[] directions) {
        this.directions = directions;
    }

    //sempre 1 se singolo, 2 solo se doppio e si usa la batteria
    public int getValue(Controller controller) {
        if (heaterType == 1) {
            return value;
        }
        if (heaterType == 2) {
            if(ask()){ //se vuole usare la batteria
                int batteries= getPlayerBoard().getNumberBatteries();
                if(batteries == 0){
                    System.out.println("you don't have enough batteries");
                    return 0;
                }
                else{
                    getPlayerBoard().removeBatteries(controller); //removes 1 battery
                    return value;
                }
            }else {
                return 0;
            }
        }
        return 0;
    }

    public int[] getDirections() {
        return directions;
    }
    public int getHeaterType() {
        return this.heaterType;
    }

    public boolean ask(){
        return true;
        //chiede se vuole usare la batteria per questa tile
    } //finto
}

