package Model;

import Controller.Controller;
import Message.*;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;
import java.util.ArrayList;
import java.util.Queue;

/**
 * Represents the main shared board of the Galaxy Trucker game.
 * <p>
 * Manages rocket positions on the circular path, player movement,
 * and the hourglass timer logic used during the building phase.
 * </p>
 * <p>
 * Each cell of the path is identified by player color when occupied.
 * Also tracks the number of hourglass flips and can notify the controller when building time is over.
 * </p>
 */
public class Gameboard implements Serializable {
    /** Circular path representing the race track (18 or 24 cells based on game mode) */
    private String[] pathArray;
    /** List of rockets, each representing a player on the board */
    private List<Rocket> rocketArray;
    /** Reference to the deck of event cards used in the game */
    private Deck deck;
    /** True if the hourglass countdown is currently running */
    private boolean timerRunning = false;
    /** Number of times the hourglass has been flipped */
    private int hourglassFlip = 0;
    /** Maximum number of hourglass flips allowed before flight phase starts automatically */
    private int MAX_FLIPS = 3; //// after 3 flips the game starts automatically
    /** How long one run of the hourglass lasts */
    private int hourglassSeconds = 90;
    /** Callback executed after the last hourglass flip (usually to start flight phase) */
    private Runnable finalPhaseCallback;

    /** Internal thread that manages the hourglass countdown */
    private transient Thread  hourglassThread;

    /** Queue for hourglass flips requested while a flip is already in progress */
    private final Queue<Runnable> pendingFlips = new LinkedList<>();

    /** Reference to the main game controller */
    private Controller controller;


    /**
     * Constructor used for testing or manual setup.
     * Creates a board with default size (24 cells).
     *
     * @param rocketArray list of player rockets to initialize on the board
     */
    public Gameboard (List<Rocket> rocketArray) {
        this.pathArray = new String[24];
        this.rocketArray = rocketArray;
    }

    /**
     * Main constructor.
     * Initializes the board with either 18 or 24 cells depending on the game mode.
     *
     * @param isLearningDeck whether the game is a learning flight
     * @param rocketArray list of rockets to initialize
     * @param controller game controller to notify about state changes
     */
    public Gameboard (boolean isLearningDeck, List<Rocket> rocketArray, Controller controller) {
        this.controller = controller;
        if (isLearningDeck) {
            this.pathArray = new String[18];
        }else {
            this.pathArray = new String[24];
        }
        this.rocketArray = rocketArray;
    }

    /**
     * Sets the current game deck associated with this board.
     * @param deck the deck to assign
     */
    public void setDeck(Deck deck) {
        this.deck = deck;
    }

    /**
     * Places each rocket at its starting position on the board.
     * Each player is assigned a unique starting location and updates the visual path accordingly.
     */
    public void locatePlayersStart() {
        for (int i = 0; i < this.rocketArray.size(); i++) {
            this.rocketArray.get(i).setBoardLocation(i);
            this.pathArray[i] = this.rocketArray.get(i).getRocketPlayer().getColor();
        }
    }


    /**
     * Moves a player's rocket on the board by a given number of steps.
     * Handles collision avoidance, board wrapping, and round counting.
     *
     * @param rocket the rocket to move
     * @param steps  how many steps to move (can be negative or fractional)
     */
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

        System.out.println("Sending the message UpdateRocketPositionsMessage");
        controller.broadcast(new UpdateRocketPositionsMessage(rocket.getRocketPlayer().getNickname(), pathArray));
    }


    /**
     * Reorders the rockets based on their progress on the track.
     * <p>
     * First compares how many laps each player has completed (rounds), then their actual board position.
     * Useful after each card effect to determine player order.
     * </p>
     */
    public void orderPlayer() {
        rocketArray.sort((r1, r2) -> {
            int rounds1 = r1.getNumRounds();
            int rounds2 = r2.getNumRounds();
            int loc1 = r1.getBoardLocation();
            int loc2 = r2.getBoardLocation();

            System.out.println(r1.getRocketPlayer().getNickname() + " => rounds: " + rounds1 + " loc: " + loc1);
            System.out.println(r2.getRocketPlayer().getNickname() + " => rounds: " + rounds2 + " loc: " + loc2);

            // First sorts by numRounds, then by boardLocation, both decreasing
            if (rounds1 != rounds2) {
                return Integer.compare(rounds2, rounds1); // whoever has more rounds comes first
            }
            return Integer.compare(loc2, loc1); // otherwise whoever is further ahead in the round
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


    /**
     * Checks if a position on the board path is currently free.
     * @param i the position index
     * @return true if no rocket is occupying that spot
     */
    public boolean isFree(int i) {
        if (pathArray[i] != null) {
            return false;
        }
        return true;
    }


    /** @return the deck currently assigned to the gameboard */
    public Deck getDeck() {
        return deck;
    }

    /** @return array representing the board path, each cell is either null or a color */
    public String[] getPathArray() {
        return pathArray;
    }

    /**
     * Sets a specific position in the board path to a color (usually after movement).
     * @param position index on the board
     * @param color player color to assign to the cell
     */
    public void setPathArray(int position, String color){
        this.pathArray[position] = color;
    }

    /** Utility method for debugging the path visually in console */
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

    /** @return list of all active player rockets on the board */
    public List<Rocket> getRocketArray() {
        return rocketArray;
    }

    /**
     * Removes a player from the board: deletes their rocket and cleans up their color from the track.
     * @param player the player to remove from the board
     */
    public void deletePlayer(Player player) {
        this.rocketArray.removeIf(r -> r != null && r.equals(player.getMyRocket()));

        for ( int i = 0; i < this.pathArray.length; i++) {
            if ( this.pathArray[i] != null && this.pathArray[i].equals(player.getColor())) {
                this.pathArray[i] = null;
            }
        }
    }

    /**
     * Automatically flips the hourglass for the first time when the BUILDING phase starts.
     * Starts the countdown to force building time.
     */
    public void startFirstHourglass() {
        if(timerRunning) {
            System.out.println("Timer is already running");
            return;
        }
        // this.finalPhaseCallback = onFinalFLip; // saves the code to run at the third flip (to be connected to the controller)

        hourglassFlip = 1;
        timerRunning = true;
        System.out.println("First hourglass started ! ");
        startHourglass();
    }

    /**
     * Called when a player tries to manually flip the hourglass during the building phase.
     * Validates if flipping is allowed (e.g. player has finished building, not too many flips).
     * @param rocket the rocket of the player attempting to flip
     */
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

    /**
     * Called when the last player finishes building and flips the final hourglass.
     * If a flip is already running, it queues the new one to run right after.
     * @param rocket the rocket of the player flipping the last hourglass
     */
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


    /**
     * Starts the hourglass countdown (90 seconds, unless a test shortens it).
     * Broadcasts remaining time updates and triggers the next phase after the final flip.
     */
    public void startHourglass() {
        timerRunning = true;

        if(hourglassFlip >1) {
            controller.broadcast(new FlipHourglassGuiMessage("all"));
        }

        Runnable timerTask = () -> {
            try {
                for (int i = hourglassSeconds; i > 0; i--) {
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
                        nextFlip.run(); // Runs the next flip at once
                        return;
                    }
                }
            }

            if (hourglassFlip < MAX_FLIPS) {
                System.out.println("The hourglass can be flipped again");
            } else {
                System.out.println("Last flip done! The game starts!");
                controller.startFlightPhase(); // CALLS THE CONTROLLER
            }
        };

        hourglassThread = new Thread(timerTask);
        hourglassThread.start();
    }

    /**
     * Stops the hourglass early (used when all players finish before time).
     * Interrupts the running countdown thread.
     */
    public void stopHourglass() {
        if (hourglassThread != null && hourglassThread.isAlive()) {
            hourglassThread.interrupt();
            timerRunning = false;
        }
    }

    /**
     * Changes how long one run of the hourglass lasts, so that tests do not wait for minutes.
     * @param seconds the new duration
     */
    void setHourglassSeconds(int seconds) {
        this.hourglassSeconds = seconds;
    }

    /**
     * @return true if the countdown is currently running
     */
    public boolean isTimerRunning() {
        return timerRunning;
    }

    /**
     * @return number of times the hourglass has been flipped so far
     */
    public int getHourglassFlip() {
        return hourglassFlip;
    }

    /**
     * Sets the game controller that communicates with the gameboard.
     * @param controller the main game controller
     */
    public void setController(Controller controller) {
        this.controller = controller;
    }



}
