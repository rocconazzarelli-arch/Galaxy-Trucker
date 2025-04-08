package Model;

import java.util.List;
import java.util.ArrayList;


public class Gameboard {
    private String[] pathArray; // 40 caselle sulla board
    private Rocket[] rocketArray; // Posizione dei 4 giocatori (inizialmente a 0),    Il primo si troverà in posizione 4
    private int hourglassClock;
    private int hourglassRound;
    private Deck deck;
    private int start_path;
    private int end_path;
    //volte clessidra girata
    private boolean timerRunning = false;


    //Builder
    public Gameboard (Rocket[] rocketArray, int hourglassClock, int hourglassRound, Deck deck) {
        this.pathArray = new String[40];
        this.rocketArray = rocketArray;
        this.hourglassClock = hourglassClock;
        this.hourglassRound = hourglassRound;
        this.deck = deck;
        this.start_path = 0;
        this.end_path = 39;
    }

    // Locate the players at the beginning
    public void locatePlayersStart()
    {

        for (int i = 0; i < this.rocketArray.length; i++)
        {
            this.rocketArray[i].setBoardLocation(i);
            this.pathArray[i] = this.rocketArray[i].getRocketPlayer().getColor();
        }


    }

    //Metodo per muovere un giocatore
    public void movePlayer(Rocket rocket, int steps) {
        int location = rocket.getBoardLocation();
        this.pathArray[location] = null;

        int direction = steps > 0 ? 1 : -1;
        int remainingSteps = Math.abs(steps);
        int oldLocation = location;

        while (remainingSteps > 0) {

            location = (location + direction + pathArray.length) % pathArray.length;

            while (!isFree(location)) {
                location = (location + direction + pathArray.length) % pathArray.length;
            }

            remainingSteps--;

            if (direction > 0 && oldLocation > location) {
                rocket.setNumRounds(rocket.getNumRounds() + 1);
            } else if (direction < 0 && oldLocation < location) {
                rocket.setNumRounds(rocket.getNumRounds() + 1);
            }

            oldLocation = location;
        }

        rocket.setBoardLocation(location);
        this.pathArray[location] = rocket.getRocketPlayer().getColor();
    }

   // Dopo aver effettuato un movimento di un rocket, si ordinano i giocatori ed eventualmente elimina un giocatore che viene doppiato da un altro
    public void orderPlayer() {

        List<Integer> numRounds = new ArrayList<>();
        List<Rocket> rockets = new ArrayList<>();


        for (String s : this.pathArray) {

            if (s != null) { // Evita il blocco vuoto

                for (Rocket r : this.rocketArray) {

                    if (s.equals(r.getRocketPlayer().getColor()))
                    {
                        rockets.add(r);
                    }
                }
            }
        }

        this.rocketArray = rockets.toArray(new Rocket[0]);

        for (Rocket rocket : this.rocketArray) {
            numRounds.add(rocket.getNumRounds());
        }

        List<Rocket> toEliminate = new ArrayList<>();

        for (int i = 0; i < this.rocketArray.length; i++) {
            Rocket current = this.rocketArray[i];

            for (int j = 0; j < this.rocketArray.length; j++) {
                if (i != j && this.rocketArray[j] != null && this.rocketArray[j].getNumRounds() > current.getNumRounds()) {
                    toEliminate.add(current);
                    break;
                }
            }
        }

        for (Rocket r : toEliminate) {
            if (r != null)
            {
                deletePlayer(r.getRocketPlayer());
                System.out.println("The Player " + r.getRocketPlayer() + " is eliminated!!!");

            }
            else {
                System.out.println("The Player is eliminated!!!");
            }
        }

        for (Rocket ro : this.rocketArray) {
            System.out.println(ro);
        }
    }


    public boolean isFree(int i) {
        if (pathArray[i] != null) {
            return false;
        }
        return true;
    }


    // Metodi getter per accedere ai dati
    public Deck getDeck() {
        return deck;
    }

    public String[] getPathArray() {
        return pathArray;
    }

    public Rocket[] getRocketArray() {
        return rocketArray;
    }

    //Per eliminare il giocatore va messo a null il rocket associato nel rocketArray e il colore associato alla gameboard
    public void deletePlayer(Player player) {

        for (int i = 0; i < this.rocketArray.length; i++)
        {

            if (this.rocketArray[i]!= null && this.rocketArray[i].equals(player.getMyRocket()))
            {
                this.rocketArray[i] = null;
            }
        }

        for ( int i = 0; i < this.pathArray.length; i++)
        {
            if ( this.pathArray[i] != null && this.pathArray[i].equals(player.getColor()))
            {
                this.pathArray[i] = null;
            }
        }
    }

    public void startHourglass() {
        int Iteration = 0;
        if (Iteration >= 2) {
            System.out.println("Game Starts!");
            return;
            //connessione con controller per iniziare il gioco (CONTROLLER)
        }
        if (timerRunning) {
            System.out.println("Timer already running.");
            return;
        }
        System.out.println("Hourglass flipped, 90 seconds ");
        timerRunning = true;
        Iteration++;

        Runnable timerTask = new Runnable() {
            @Override
            public void run() {
                for (int i = 90; i > 0; i--) {
                    System.out.println("Secondo: " + i);
                    try {
                        Thread.sleep(1000); // Aspetta 1 secondo
                    } catch (InterruptedException e) {
                        System.out.println("Il timer è stato interrotto.");
                        return;
                    }
                }
                timerRunning = false;
                System.out.println("La clessidra è finita. Si gira automaticamente di nuovo.");
            }
        };
    }
}
