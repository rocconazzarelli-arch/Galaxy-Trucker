package Model;

import java.util.List;
import java.util.ArrayList;


public class Gameboard {
    private String[] pathArray; // 40 caselle sulla board
    private List<Rocket> rocketArray; // Posizione dei 4 giocatori (inizialmente a 0), Il primo si troverà in posizione 4
    private Deck deck;
    private boolean timerRunning = false;
    private int hourglassFlip = 0;
    private int MAX_FLIPS = 3; //// dopo 3 flip il gioco inizia in automatico
    private Runnable finalPhaseCallback;


    //Costruttore
    public Gameboard (List<Rocket> rocketArray,  Deck deck) {
        this.pathArray = new String[40];
        this.rocketArray = rocketArray;
        this.deck = deck;
    }


    //Locate the player initially
    public void locatePlayersStart() {
        for (int i = 0; i < this.rocketArray.size(); i++) {
            this.rocketArray.get(i).setBoardLocation(i);
            this.pathArray[i] = this.rocketArray.get(i).getRocketPlayer().getColor();
        }
    }


    //Metodo per muovere un giocatore
    public void movePlayer(Rocket rocket, double steps) {
        int step= (int) Math.floor(steps);
        int location = rocket.getBoardLocation();
        this.pathArray[location] = null;

        int direction = steps > 0 ? 1 : -1;
        int remainingSteps = Math.abs(step);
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



        System.out.println("Player " + rocket.getRocketPlayer().getNickname() + " moved by " + steps + " steps.");
        System.out.print("Gameboard: [");
        for (int i = 0; i < pathArray.length; i++) {
            if (pathArray[i] != null) {
                System.out.print(pathArray[i]);
            } else {
                System.out.print(" ");
            }

            if (i < pathArray.length - 1) {
                System.out.print("|");
            }
        }
        System.out.println("]");
    }


   // Dopo aver effettuato un movimento di un rocket, si ordinano i giocatori ed eventualmente elimina un giocatore che viene doppiato da un altro
    public void orderPlayer() {

        List<Integer> numRounds = new ArrayList<>();
        List<Rocket> rockets = new ArrayList<>();


        for (String s : this.pathArray) {

            if (s != null) { // Evita il blocco vuoto

                for (Rocket r : this.rocketArray) {
                    if (s.equals(r.getRocketPlayer().getColor())) {
                        rockets.add(r);
                    }
                }
            }
        }

        this.rocketArray = List.of(rockets.toArray(new Rocket[0]));

        for (Rocket rocket : this.rocketArray) {
            numRounds.add(rocket.getNumRounds());
        }

        List<Rocket> toEliminate = new ArrayList<>();

        for (int i = 0; i < this.rocketArray.size(); i++) {
            Rocket current = this.rocketArray.get(i);

            for (int j = 0; j < this.rocketArray.size(); j++) {
                if (i != j && this.rocketArray.get(j) != null && this.rocketArray.get(j).getNumRounds() > current.getNumRounds()) {
                    toEliminate.add(current);
                    break;
                }
            }
        }

        for (Rocket r : toEliminate) {
            if (r != null) {
                deletePlayer(r.getRocketPlayer());
                System.out.println("The Player " + r.getRocketPlayer() + " is eliminated!!!");

            } else {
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

    public List<Rocket> getRocketArray() {
        return rocketArray;
    }

    //Per eliminare il giocatore va messo a null il rocket associato nel rocketArray e il colore associato alla gameboard
    public void deletePlayer(Player player) {

        this.rocketArray = new ArrayList<>(this.rocketArray); // Make it mutable
        this.rocketArray.removeIf(r -> r != null && r.equals(player.getMyRocket()));

        for ( int i = 0; i < this.pathArray.length; i++) {
            if ( this.pathArray[i] != null && this.pathArray[i].equals(player.getColor())) {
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
       // this.finalPhaseCallback = onFinalFLip; //salva il codice da eseguire al terzo flip (da capire come collegare a controller)

        hourglassFlip = 1;
        timerRunning = true;
        System.out.println("First hourglass started ! ");
        startHourglass();
    }

    //method that allows the player to flip the hourglass optionally if allowed called by the controller
    public void optionalFlipByPlayer (Rocket rocket) {
        if(timerRunning == true) {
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
        System.out.println("Hourglass flipped by " +player.getNickname());
        startHourglass();
    }

    public void startHourglass() {
        timerRunning = true;
        Runnable timerTask = new Runnable() {
            public void run() {
                try {
                    for (int i = 3; i > 0; i--) {
                        System.out.println("Second: " + i);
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
                    if(finalPhaseCallback != null) {
                        finalPhaseCallback.run();
                    }; // passaggio alla fase FLIGHT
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
