package Model;

import Controller.Controller;
import Message.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

// Tile abitativa standard che può contenere fino a 2 astronauti o un alieno.
// Supporta l'interazione con moduli AlienAddOn adiacenti per ospitare alieni.
public class HousingUnit extends Tile implements Serializable {
    // Numero di astronauti attualmente presenti nella tile (massimo 2)
    private int numAstronauts;

    // Flag che indica se è presente un modulo AlienAddOn adiacente
    private boolean alienAddOn;

    // Oggetto Alien ospitato, se presente
    private Alien alien; // L'alieno associato (se presente)

    // Costruttore della tile abitativa, inizializza senza astronauti né alieni
    public HousingUnit(int[] connectors, int row, int column, PlayerBoard playerBoard) {
        super(connectors,row, column, playerBoard);
        this.numAstronauts = 0;
        this.alienAddOn = false;
        this.alien = null;
    }

    // Conta i passeggeri: restituisce 2 se c'è un alieno, altrimenti il numero di astronauti
    public int countPassengers() {
        if(alien!=null){
            return 2;
        }
        return numAstronauts;
    }

    // Restituisce true se è presente un alieno
    public boolean hasAlien() {
        if(alien!=null){
            return true;
        }
        return false;
    }

    // Restituisce il colore dell'alieno, se presente
    public AlienColor getAlienColor() {
        return (alien != null) ? alien.getColor() : null;
    }
    // Restituisce l'oggetto Alien associato
    public Alien getAlien() {
        return alien;
    }

    public void setAlienAddOnTrue(){
        this.alienAddOn=true;
    }
    // Verifica la presenza di moduli AlienAddOn adiacenti e restituisce i loro colori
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

    // Aggiunge 2 astronauti alla tile (tipicamente a inizio gioco)
    public void addAstronauts() {
        this.numAstronauts = 2;
    }

    // Rimuove un astronauta, se presente; restituisce true se l'operazione ha successo
    public boolean removeAstronauts(){
        if (numAstronauts>0) {
            numAstronauts -= 1;
            return true;
        } else {
            System.out.println("Not enough astronauts");
            return false;
        }
    }
    // Rimuove l'alieno dalla tile; restituisce true se presente e rimosso
    public boolean removeAliens() {
        if (this.alien != null) { // Controlla se c'è un alieno prima di rimuoverlo
            this.alien = null;
            return true;
        } else {
            System.out.println("No alien to remove");
            return false;
        }
    }

    // Rimuove un astronauta se presente, altrimenti un alieno, in caso di epidemia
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

    // Aggiunge un alieno se è presente un AlienAddOn adiacente; gestisce la scelta se ce ne sono più di uno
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
    // Metodo finto per la scelta del colore in presenza di più AlienAddOn (da sovrascrivere)
    public AlienColor askColor() { //finto
        return null;
    }

    // Aggiunge un alieno di un colore specifico se è presente un modulo compatibile; restituisce true se l'operazione riesce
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
    // Chiede al giocatore che tipo di passeggero aggiungere (alieno o astronauti) in questa tile
//    public void setPassengers(Controller controller) {
//        Tile [][] matrixBoard = getPlayerBoard().getMatrixBoard();
//        Tile tile = matrixBoard[row][column];
//        controller.askPassengerTypeAsync(
//                getPlayerBoard().getPlayer().getNickname(),
//                new AskPassengerTypeMessage(getPlayerBoard().getPlayer().getNickname(), row, column)
//        ).thenAccept(choice -> {
//            boolean added = false;
//
//            if (choice.equalsIgnoreCase("BROWN")) {
//                added = ((HousingUnit) tile).addAlien(AlienColor.BROWN);
//            } else if (choice.equalsIgnoreCase("PURPLE")) {
//                added = ((HousingUnit) tile).addAlien(AlienColor.PURPLE);
//            } else {
//                ((HousingUnit) tile).addAstronauts();
//                added = true;
//            }
//
//            if (!added) { // Se non è riuscito → richiedi di nuovo
//                setPassengers(controller);
//            }
//        });
//    }
    public void setPassengers(Controller controller) {
        Tile [][] matrixBoard = getPlayerBoard().getMatrixBoard();
        Tile tile = matrixBoard[row][column];
        try {
            String choice = controller.askPassengerTypeAsync(
                    getPlayerBoard().getPlayer().getNickname(),
                    new AskPassengerTypeMessage(getPlayerBoard().getPlayer().getNickname(), row, column)
            ).get();  // BLOCCA finché la risposta arriva

            boolean added = false;

            if (choice.equalsIgnoreCase("BROWN")) {
                added = ((HousingUnit) tile).addAlien(AlienColor.BROWN);
            } else if (choice.equalsIgnoreCase("PURPLE")) {
                added = ((HousingUnit) tile).addAlien(AlienColor.PURPLE);
            } else {
                ((HousingUnit) tile).addAstronauts();
                added = true;
            }

            if (!added) { // Se non è riuscito → richiedi di nuovo
                setPassengers(controller);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public String getSymbol() {
        return "U";  // Symbol for Housing Unit tile
    }

}
