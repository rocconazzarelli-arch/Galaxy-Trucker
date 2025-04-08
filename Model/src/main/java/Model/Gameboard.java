package Model;

import java.util.List;
import java.util.ArrayList;


public class Gameboard {
    private String[] pathArray; // 40 caselle sulla board
    private Rocket[] rocketArray; // Posizione dei 4 giocatori (inizialmente a 0)
    private int hourglassClock;
    private int hourglassRound;
    private Deck deck;
    private int start_path;
    private int end_path;
     //volte clessidra girata
    private boolean timerRunning = false;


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
        Rocket [] vector = this.reverseArray(this.rocketArray).clone();

        for (int i = 0; i< vector.length; i++)
        {
            this.pathArray[i] = this.rocketArray[i].getRocketPlayer().getColor();
        }
    }

    //Metodo per muovere un giocatore

    public void movePlayer(Rocket rocket, int steps) {
        int location = rocket.getBoardLocation();
        this.pathArray[location] = null;

        int direction = steps > 0 ? 1 : -1;
        int remainingSteps = Math.abs(steps);

        while (remainingSteps > 0) {
            location = (location + direction + pathArray.length) % pathArray.length;

            while (!isFree(location)) {
                location = (location + direction + pathArray.length) % pathArray.length;
                if (checkNumRounds(direction > 0 ? (location - 1 + pathArray.length) % pathArray.length
                                                  : (location + 1) % pathArray.length)) {
                    deletePlayer();
                }
            }

            remainingSteps--;
        }

        rocket.setBoardLocation(location);
        this.pathArray[location] = rocket.getRocketPlayer().getColor();
    }


    public Rocket[] reverseArray(Rocket[] ar) {

        int left = 0, right = ar.length - 1;

        Rocket[] array = ar.clone();

        while (left < right) {
            // Scambio
            Rocket temp = array[left];
            array[left] = array[right];
            array[right] = temp;

            left++;
            right--;
        }

        return array;
    }


    public Rocket[] orderPlayer() {

        List<Rocket> list = new ArrayList<>();

        for (String s : this.pathArray) {

            if (s != null) { // Evita il blocco vuoto
                for (Rocket r : this.rocketArray) {
                    if (s.equals(r.getRocketPlayer().getColor())) {
                        list.add(r);
                    }
                }
            }
        }

        Rocket[] arrayRockets = list.toArray(new Rocket[0]); // Use correct array type
        Rocket[] rockets = reverseArray(arrayRockets);

        for (Rocket ro : rockets) {
            System.out.println(ro);
        }

        return rockets;
    }


    public boolean isFree(int i) {
        if (pathArray[i] != null) {
            return false;
        }
        return true;
    }

    public boolean checkNumRounds(int index) {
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

    public void deletePlayer() {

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
