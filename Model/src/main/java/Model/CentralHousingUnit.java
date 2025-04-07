package Model;

public class CentralHousingUnit extends Tile {
    private int numAstronauts;

    //costruttore
    public CentralHousingUnit(int[] connectors, int row, int column, PlayerBoard playerBoard, int numAstronauts) {
        super(connectors, row, column, playerBoard);
        this.numAstronauts = 2;
    }

    //metodo per contare gli astronauti a bordo
    public int countPassengers() {
        return numAstronauts;
    }

    //metodo per aggiungere astronauti
    public void setAstronauts(){
        numAstronauts+= 2;
    }

    // Removes 1 astronaut
    public boolean removeAstronauts(){
        if (numAstronauts>0) {
            numAstronauts -= 1;
            return true;
        } else {
            System.out.println("Not enough astronauts");
            return false;
        }
    }
    public void epidemicAstronauts() {
        if (numAstronauts>0) {
            numAstronauts -= 1;
            System.out.println("1 astronaut eliminated from "+ row + " " + column);
        } else{
            System.out.println("No passengers in this housing unit");
        }
    }
}
