package Model;

public class PowerCenter extends Tile {
    private int capacityBattery; // how many batteries can be allocated into the tile
    private int availableBattery; //how many batteries are available to use

    //Costruttore
    public PowerCenter(int[] connectors, int row, int column, PlayerBoard playerBoard, int capacityBattery, int availableBattery) {
        super(connectors, row, column, playerBoard);
        this.capacityBattery = capacityBattery;
        this.availableBattery = capacityBattery; //at the beginning the availability is equal to the capacity
    }

    //check the number of batteries available on the tile
    public int checkBattery(){
        return availableBattery;
    }

    //removes battery
    public Boolean removeBattery(){
        if (availableBattery>0 ){
            availableBattery --;
            return true;
        }else {
            System.out.println("Not enough batteries in this tile");
            return false;
        }
    }

}
