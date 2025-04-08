package Model;
import Controller.*;

public class Drill extends Tile {
    private int[] directions;//array di 4 elementi che ha la punta dove c'è 1
    private int drillType; // 1 o 2
    private double value; //0,5 o 1 o 2

    // Costruttore
    public Drill(int[] connectors, int row, int column, PlayerBoard playerBoard, int drillType, int value, int[] directions) {
        super(connectors, row, column, playerBoard);
        this.directions = directions;
        this.drillType = drillType;
        this.value = value;
    }

    public void setValue(){
        if (directions[1] == 1) { // if the drill points up
            this.value = drillType;
        } else {
            this.value = drillType / 2.0;
        }
    }

    //returns the power of the Drill
    public double getPower(Controller controller){
        if (directions[1] == 1 && value == 2) {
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
        if ((directions[0] == 1 || directions[2] == 1 || directions[3]==1) && value == 2) {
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
        return value;
    }

    public int[] getDirections(){
        return this.directions;
    }
    public void setDirections(int[] directions) {
        this.directions = directions;
    }


    public boolean ask(){
        return true;
        //chiede se vuole usare la batteria per questa tile
    } //finto

}
