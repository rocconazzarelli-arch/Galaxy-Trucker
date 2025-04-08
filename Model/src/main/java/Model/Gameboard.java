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
    private boolean timerRunning = false;
    private int hourglassFlip = 0;
    private final int MAX_FLIPS = 2; // dopo 2 flip il gioco inizia in automatico




    //Costruttore
    public Gameboard (Rocket[] rocketArray, int hourglassClock, int hourglassRound, Deck deck) {
        this.pathArray = new String[40];
        this.rocketArray = rocketArray;
        this.hourglassClock = hourglassClock;
        this.hourglassRound = hourglassRound;
        this.deck = deck;
        this.start_path = 0;
        this.end_path = 39;
    }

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

    //method that flips the hourglass automatically for the first time when the first fase of the game starts (rocket building)
    public void startFirstHourglass() {
        if(timerRunning) {
            System.out.println("Timer is already running");
            return;
        }

        hourglassFlip = 1;
        timerRunning = true;
        System.out.println("First hourglass started ! ");
        startHourglass();
    }

    //method that allows the player to flip the hourglass optionally if allowed
    public void optionalFlipByPlayer (Rocket rocket) {
        if(timerRunning) {
            System.out.println("Timer is already running");
            return;

        }

        if (hourglassFlip >= MAX_FLIPS) {
            System.out.println("THe hourglass has been flipped too many times");
            return;
        }
        Player player = rocket.getRocketPlayer();

        if (hourglassFlip == MAX_FLIPS - 1 && !player.hasCompletedAssembly()) {
            System.out.println("Only who has finished the spacecraft can flip the final hourglass !");
            return;
        }

        hourglassFlip++;
        timerRunning = true;
        System.out.println("Hourglass flipped by " +player.getNickname() + "Flip number " + hourglassFlip);
        startHourglass();
    }

    public void startHourglass() {
        Runnable timerTask = new Runnable() {
            public void run() {
                try {
                    for (int i = 90; i > 0; i--) {
                        Thread.sleep(1000); // 1 sec
                    }
                } catch (InterruptedException e) {
                    System.out.println("The hourglass has been interrupted");
                    return;
                }

                timerRunning = false;
                if (hourglassFlip < MAX_FLIPS) {
                    System.out.println("The hourglass can be flipped again");

                } else {
                    System.out.println("Last flip done ! The game starts !");
                }
            }

        };

        Thread t = new Thread(timerTask);
        t.start();


    }
    public boolean isTimerRunning() {
        return timerRunning;
    }

    public int getHourglassFlip() {
        return hourglassFlip;
}


}
