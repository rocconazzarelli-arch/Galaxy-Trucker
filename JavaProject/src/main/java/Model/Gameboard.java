package Model;

import Controller.Controller;
import Message.*;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;
import java.util.ArrayList;
import java.util.Queue;


// Classe che rappresenta la plancia di gioco principale.
// Gestisce la posizione dei razzi, il percorso sulla board e la logica della clessidra.
public class Gameboard implements Serializable {
    // Array di 24 caselle che rappresentano il percorso sulla board
    private String[] pathArray;
    // Lista dei razzi dei giocatori e la loro posizione attuale
    private List<Rocket> rocketArray;
    // Mazzo di gioco associato alla partita
    private Deck deck;
    // Indica se il timer della clessidra è attivo
    private boolean timerRunning = false;
    // Numero di volte in cui la clessidra è stata girata
    private int hourglassFlip = 0;
    // Numero massimo di flip della clessidra prima dell'inizio automatico del gioco
    private int MAX_FLIPS = 3; //// dopo 3 flip il gioco inizia in automatico
    // Callback da eseguire quando la clessidra arriva al terzo flip
    private Runnable finalPhaseCallback;

    private transient Thread  hourglassThread;

    private final Queue<Runnable> pendingFlips = new LinkedList<>();

    // Controller del gioco collegato alla gameboard
    private Controller controller;


    // Costruttore (si può togliere)
    public Gameboard (List<Rocket> rocketArray) {
        this.pathArray = new String[24];
        this.rocketArray = rocketArray;
    }
    //Constructor for the Learning Flight
    public Gameboard (boolean isLearningDeck, List<Rocket> rocketArray, Controller controller) {
        this.controller = controller;
        if (isLearningDeck) {
            this.pathArray = new String[18];
        }else {
            this.pathArray = new String[24];
        }
        this.rocketArray = rocketArray;
    }

    public void setDeck(Deck deck) {
        this.deck = deck;
    }

    //OK per il test ma non va bene per il gioco
    // Posiziona inizialmente i giocatori sul percorso assegnando loro una posizione e aggiornando pathArray
    //Locate the player initially
    public void locatePlayersStart() {
        for (int i = 0; i < this.rocketArray.size(); i++) {
            this.rocketArray.get(i).setBoardLocation(i);
            this.pathArray[i] = this.rocketArray.get(i).getRocketPlayer().getColor();
        }
    }


    // Muove un razzo di un numero (anche frazionario) di passi sulla board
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

            if (direction > 0 && oldLocation >= location) {
                rocket.setNumRounds(rocket.getNumRounds() + 1);
            } else if (direction < 0 && oldLocation <= location) {
                rocket.setNumRounds(rocket.getNumRounds() + 1);
            }

            oldLocation = location;
        }

        rocket.setBoardLocation(location);
        this.pathArray[location] = rocket.getRocketPlayer().getColor();



        controller.broadcast(new GenericConfirmationMessage(rocket.getRocketPlayer().getNickname(), false,"Player " + rocket.getRocketPlayer().getNickname() + " moved by " + steps + " steps."));

        controller.broadcast(new UpdateRocketPositionsMessage(rocket.getRocketPlayer().getNickname(), pathArray));
    }


    // Ordina i razzi in base alla posizione sulla board (dal più avanti al più indietro)
    // Dopo aver effettuato un movimento di un rocket, si ordinano i giocatori
    //lo utilizzo ogni fine carta
    public void orderPlayer() {
        rocketArray.sort((r1, r2) -> {
            int rounds1 = r1.getNumRounds();
            int rounds2 = r2.getNumRounds();
            int loc1 = r1.getBoardLocation();
            int loc2 = r2.getBoardLocation();

            System.out.println(r1.getRocketPlayer().getNickname() + " => rounds: " + rounds1 + " loc: " + loc1);
            System.out.println(r2.getRocketPlayer().getNickname() + " => rounds: " + rounds2 + " loc: " + loc2);

            // Prima ordina per numRounds decrescente, poi per boardLocation decrescente
            if (rounds1 != rounds2) {
                return Integer.compare(rounds2, rounds1); // chi ha più giri prima
            }
            return Integer.compare(loc2, loc1); // altrimenti chi è più avanti nel giro
        });

        StringBuilder sb = new StringBuilder("Gameboard: [");
        System.out.print("Gameboard: [");
        for (int i = 0; i < pathArray.length; i++) {
            if (pathArray[i] != null) {
                sb.append(pathArray[i]);
                System.out.print(pathArray[i]);
            } else {
                sb.append(" ");
                System.out.print(" ");
            }

            if (i < pathArray.length - 1) {
                sb.append("|");
                System.out.print("|");
            }
        }
        sb.append("]");
        System.out.println("]");

        controller.broadcast(new GenericConfirmationMessage(null, false,sb.toString()));
    }


    // Verifica se una posizione sulla board è libera
    public boolean isFree(int i) {
        if (pathArray[i] != null) {
            return false;
        }
        return true;
    }


    // Restituisce il mazzo associato alla gameboard
    // Metodi getter per accedere ai dati
    public Deck getDeck() {
        return deck;
    }

    // Restituisce l'array delle caselle sulla board
    public String[] getPathArray() {
        return pathArray;
    }
    // Imposta il colore in una determinata posizione del percorso
    public void setPathArray(int position, String color){
        this.pathArray[position] = color;
    }
    
    public void printPathArray() {
        System.out.print("Gameboard: [");
        for (int i = 0; i < pathArray.length; i++) {
            if (pathArray[i] != null) {
                System.out.print(pathArray[i]);
            } else {
                System.out.print("_");
            }
        }
        System.out.print("]");
    }

    // Restituisce la lista dei razzi dei giocatori
    public List<Rocket> getRocketArray() {
        return rocketArray;
    }

    // Rimuove un giocatore dalla gameboard, eliminando il suo razzo e il colore associato alla posizione
    //Per eliminare il giocatore va messo a null il rocket associato nel rocketArray e il colore associato alla gameboard
    public void deletePlayer(Player player) {
        this.rocketArray.removeIf(r -> r != null && r.equals(player.getMyRocket()));

        for ( int i = 0; i < this.pathArray.length; i++) {
            if ( this.pathArray[i] != null && this.pathArray[i].equals(player.getColor())) {
                this.pathArray[i] = null;
            }
        }
    }

    // Fa partire automaticamente la clessidra alla prima fase (BUILDING)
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

    // Permette al giocatore di girare la clessidra se le condizioni lo permettono
    //method that allows the player to flip the hourglass optionally if allowed called by the controller
    public void optionalFlipByPlayer (Rocket rocket) {
        Player player = rocket.getRocketPlayer();

        if (controller.getGame().getGameState() != GameState.BUILDING) return;

        if(timerRunning == true) {
            System.out.println("Timer is already running");
            controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Timer is already running"));

            return;
        }

        if (hourglassFlip >= MAX_FLIPS) {
            System.out.println("The hourglass has been flipped too many times");
            return;
        }

        if (hourglassFlip == MAX_FLIPS - 1 && !player.hasCompletedAssembly()) {
            controller.update(new GenericConfirmationMessage(player.getNickname(), false,"Only who has finished the ship can flip the final hourglass!"));
            return;
        }
        hourglassFlip++;
        timerRunning = true;
        System.out.println("Hourglass flipped by " +player.getNickname());
        controller.broadcast(new GenericConfirmationMessage(player.getNickname(),  false,player.getNickname() + " is attempting to flip the hourglass. Current flips: " + hourglassFlip));

        startHourglass();
    }
    public void lastPlayerFlip(Rocket rocket) {
        Player player = rocket.getRocketPlayer();

        if (controller.getGame().getGameState() != GameState.BUILDING) return;

        Runnable flipTask = () -> {
            if (hourglassFlip >= MAX_FLIPS) {
                System.out.println("The hourglass has been flipped too many times");
                return;
            }

            hourglassFlip++;
            timerRunning = true;
            System.out.println("Hourglass flipped by " + player.getNickname());
            controller.broadcast(new GenericConfirmationMessage(player.getNickname(), false,player.getNickname() + " flipped the hourglass. Current flips: " + hourglassFlip));

            startHourglass();
        };

        if (timerRunning) {
            System.out.println("Timer is already running. Queuing flip for " + player.getNickname());
            pendingFlips.add(flipTask);
        } else {
            flipTask.run();
        }
    }


    // Fa partire il timer della clessidra (3 secondi)
    public void startHourglass() {
        timerRunning = true;

        if(hourglassFlip >1) {
            controller.broadcast(new FlipHourglassGuiMessage("all"));
        }

        Runnable timerTask = () -> {
            try {
                for (int i = 90; i > 0; i--) {
                    if (i % 10 == 0 || i <= 3) {
                        System.out.println("Seconds remaining: " + i);
                        controller.broadcast(new GenericConfirmationMessage("all", false,"Seconds remaining: " + i));
                    }
                    Thread.sleep(1000);
                }
            } catch (InterruptedException e) {
                System.out.println("Hourglass interrupted early.");
                return;
            }

            timerRunning = false;

            synchronized (pendingFlips) {
                if (!pendingFlips.isEmpty()) {
                    System.out.println("Executing queued hourglass flip...");
                    Runnable nextFlip = pendingFlips.poll();
                    if (nextFlip != null) {
                        nextFlip.run(); // Esegue subito il prossimo flip
                        return;
                    }
                }
            }

            if (hourglassFlip < MAX_FLIPS) {
                System.out.println("The hourglass can be flipped again");
            } else {
                System.out.println("Last flip done! The game starts!");
                controller.startFlightPhase(); // CHIAMO IL CONTROLLER
            }
        };

        hourglassThread = new Thread(timerTask);
        hourglassThread.start();
    }

    // Method that stops the hourglass if it's still running and everybody has completed the building phase
    public void stopHourglass() {
        if (hourglassThread != null && hourglassThread.isAlive()) {
            hourglassThread.interrupt();
            timerRunning = false;
        }
    }

    // Ritorna true se il timer della clessidra è attualmente attivo
    public boolean isTimerRunning() {
        return timerRunning;
    }

    // Ritorna il numero attuale di flip della clessidra effettuati
    public int getHourglassFlip() {
        return hourglassFlip;
    }
    // Imposta il controller della gameboard
    public void setController(Controller controller) {
        this.controller = controller;
    }



}
