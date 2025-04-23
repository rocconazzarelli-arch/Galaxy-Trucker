package Model;

import Controller.Controller;
import Message.*;

import java.util.ArrayList;
import java.util.List;

public class HousingUnit extends Tile {
    private int numAstronauts;
    private boolean alienAddOn;
    private Alien alien; // L'alieno associato (se presente)

    // Costruttore
    public HousingUnit(int[] connectors, int row, int column, PlayerBoard playerBoard, Alien alien, int numAstronauts, boolean alienAddOn, int numAlien) {
        super(connectors,row, column, playerBoard);
        this.numAstronauts = 0;
        this.alienAddOn = false;
        this.alien = null;
    }

    // Conta i passeggeri (astronauti o alieni)
    public int countPassengers() {
        if(alien!=null){
            return 2;
        }
        return numAstronauts;
    }

    public boolean hasAlien() {
        if(alien!=null){
            return true;
        }
        return false;
    }

    // Restituisce il colore dell'alieno se presente
    public AlienColor getAlienColor() {
        return (alien != null) ? alien.getColor() : null;
    }
    public Alien getAlien() {
        return alien;
    }

    //checks if this HousingUnit has an AlienAddOn near , if it does it return the color
    public List<AlienColor> checkAlienAddOn() {
        List<AlienColor> color= new ArrayList<>(); //creo una lista perchè magari c'è più di un AddOn attaccato
        Tile[][] matrix = getPlayerBoard().getMatrixBoard(); //this player PlayerBoard
        int row = getRow(); //row and col of this housing unit
        int col = getCol();

        //Sx
        if (matrix[row][col - 1] != null) { //controllo se c'è una tile
            Tile nextTile= matrix[row][col - 1];
            if (nextTile instanceof AlienAddOn) { //se è un add on aggiungo il colore alla lista
                color.add(((AlienAddOn) nextTile).getColor());
            }
        }
        //Dx
        if (matrix[row][col + 1] != null) {
            Tile nextTile= matrix[row][col + 1];
            if (nextTile instanceof AlienAddOn) { //se è un add on aggiungo il colore alla lista
                color.add(((AlienAddOn) nextTile).getColor());
            }
        }
        //Up
        if (matrix[row - 1][col] != null) {
            Tile nextTile= matrix[row - 1][col];
            if (nextTile instanceof AlienAddOn) { //se è un add on aggiungo il colore alla lista
                color.add(((AlienAddOn) nextTile).getColor());
            }
        }
        //Down
        if (matrix[row + 1][col] != null) {
            Tile nextTile= matrix[row + 1][col];
            if (nextTile instanceof AlienAddOn) { //se è un add on aggiungo il colore alla lista
                color.add(((AlienAddOn) nextTile).getColor());
            }
        }
        if(!color.isEmpty()){
            this.alienAddOn=true;
        }
        return color;
    }

    // Aggiunge astronauti (a inizio gioco)
    public void addAstronauts() {
        this.numAstronauts = 2;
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
    // Rimuove l'alieno
    public boolean removeAliens() {
        if (this.alien != null) { // Controlla se c'è un alieno prima di rimuoverlo
            this.alien = null;
            return true;
        } else {
            System.out.println("No alien to remove");
            return false;
        }
    }

    public void epidemicAstronauts() {
        if (numAstronauts>0) {
            numAstronauts -= 1;
            System.out.println("1 astronaut eliminated from "+ row + " " + column);
        } else if(alien!=null) {
            alien=null;
            System.out.println("1 alien eliminated from "+ row + " " + column);
        } else{
            System.out.println("No passengers in this housing unit");
        }
    }

    // Aggiunge un alieno se c'è un Add-On
    public void addAlien() {
        List<AlienColor> color = checkAlienAddOn(); // Trova il colore dell'Add-On adiacente
        if (color.size() == 1) { //se esiste e se è solo uno
            AlienColor col= color.get(0);
            this.alien = new Alien(this, col); //Crea un nuovo alieno
        }else if (color.size() > 1) { //se esiste ed è maggiore di uno
            AlienColor col= askColor(); //sceglie quale mettere
            this.alien = new Alien(this, col);
        }
        else {
            System.out.println("No alien add on");
        }
    }
    public AlienColor askColor() { //finto
        return null;
    }

    public boolean addAlien(AlienColor color) {
        List<AlienColor> colors = checkAlienAddOn(); // Trova il colore dell'Add-On adiacente

        for (AlienColor col: colors) {
            if (col.equals(color)) {
                this.alien = new Alien(this, color); //Crea un nuovo alieno
                return true;
            }
        }
        System.out.println("No " + color + " alien add on");
        return false;
    }
    public void setPassengers(Controller controller) {
        Tile [][] matrixBoard = getPlayerBoard().getMatrixBoard();
        Tile tile = matrixBoard[row][column];
        controller.askPlayer(
                getPlayerBoard().getPlayer().getNickname(),
                new AskPassengerTypeMessage(getPlayerBoard().getPlayer().getNickname(), row, column),
                choice -> {
                    boolean added = false;

                    if (choice.equals("BROWN")) {
                        added = ((HousingUnit) tile).addAlien(AlienColor.BROWN);
                    } else if (choice.equals("PURPLE")) {
                        added = ((HousingUnit) tile).addAlien(AlienColor.PURPLE);
                    } else {
                        ((HousingUnit) tile).addAstronauts();
                        added = true;
                    }

                    if (!added) {
                        setPassengers(controller); //asking again
                    }
                }
        );
    }

}
