package Model;

import Controller.Controller;
import Message.GenericConfirmationMessage;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Event card representing a pirate encounter in space.
 * <p>
 * Each player must compare their ship's firepower with that of the pirates:
 * - If the player has equal or greater firepower, they move forward and earn credits.
 * - If not, the player is defeated and gets hit by the pirates.
 */
public class Pirates extends Enemies implements Serializable {

    /**
     * List of attacks from the pirates.
     * Each pair indicates the meteorite's size and direction.
     */
    private List<Pair> shootsMap; //size(1 small, 2 big), direction (1sx, 2up, 3dx, 4down)

    /**
     * Creates a new Pirates card with the specified properties.
     *
     * @param deck        the deck the card belongs to
     * @param credit      number of credits awarded if the pirates are defeated
     * @param steps       steps the player moves back if victorious
     * @param cardLevel   level of the card (I, II)
     * @param cardId      unique ID of the card
     * @param firePower   pirates' firepower threshold
     * @param shootsMap   list of attacks to apply if players lose
     */
    public Pirates(Deck deck, int credit, int steps, int cardLevel, int cardId, int firePower, List<Pair>  shootsMap){
        super(deck, credit, steps, cardLevel, firePower, cardId);
        this.shootsMap = shootsMap;
    }

    /**
     * Begins the pirate encounter.
     * <p>
     * Each player's firepower is evaluated asynchronously.
     * If it's enough, they earn points and move forward.
     * If not, they are added to a list of defeated players to be shot later.
     *
     * @param gameBoard  the current gameboard
     * @param controller the controller managing the game state
     */
    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rockets =gameBoard.getRocketArray();
        processRocketFirepower(rockets, 0, gameBoard, controller);
    }

    /**
     * Recursively processes each rocket's firepower, comparing it with the pirates'.
     * Players who succeed earn credits and move forward.
     * Defeated players are hit by meteorites defined in {@code shootsMap}.
     *
     * @param rockets    list of all rockets in play
     * @param index      current index being processed
     * @param gameBoard  the gameboard
     * @param controller the controller
     */
    private void processRocketFirepower(List<Rocket> rockets, int index, Gameboard gameBoard, Controller controller) {
        List<Player> defeatedPlayers = new ArrayList<>();
        if (index >= rockets.size()) {
            if (defeatedPlayers.size()>0) {
                System.out.println("Defeated players will now be shot");
                for (Pair pair : shootsMap) {
                    int dice = new Random().nextInt(12) + 1;
                    for(Player p : defeatedPlayers){
                        p.getMyBoard().shoot(pair, dice, controller);
                    }
                }
            }
            controller.startNextAdventureCard();
            return;
        }

        Rocket rocket = rockets.get(index);
        Player player = rocket.getRocketPlayer();
        if(controller.getOfflinePlayers().contains(player)){
            double firePowerResult= 0;
            for (int i = 0; i < 10; i++) {
                for (int j = 0; j < 11; j++) {
                    Tile[][] matrixBoard=player.getMyBoard().getMatrixBoard();
                    Tile tile = matrixBoard[i][j];
                    if (tile instanceof Drill) {
                        Drill drill = (Drill) matrixBoard[i][j];
                        firePowerResult += drill.getPower();

                    } else if (tile instanceof HousingUnit && ((HousingUnit) tile).getAlien() != null && ((HousingUnit) tile).getAlienColor() == AlienColor.PURPLE) {
                        firePowerResult += 2;
                    }
                }
            }
            if (firePowerResult >= firePower) {
                player.addScore(credit);
                gameBoard.movePlayer(rocket, -steps);
                if (defeatedPlayers.size()>0) {
                    System.out.println("Defeated players will now be shot");
                    for (Pair pair : shootsMap) {
                        int dice = new Random().nextInt(12) + 1;
                        for(Player p : defeatedPlayers){
                            p.getMyBoard().shoot(pair, dice, controller);
                        }
                    }
                }
                controller.startNextAdventureCard();
                return;
            } else if (firePowerResult < firePower) {
                System.out.println("Player " + player.getNickname() + " has been defeated by the pirates!");
                controller.update(new GenericConfirmationMessage(player.getNickname(), true,"You have been defeated by the pirates!"));
                defeatedPlayers.add(player);
            }
            processRocketFirepower(rockets, index + 1, gameBoard, controller);

        }else{
            player.getMyBoard().checkFirePowerAsync(controller)
                    .thenAccept(firePowerResult -> {
                        if (firePowerResult >= firePower) {
                            player.addScore(credit);
                            gameBoard.movePlayer(rocket, -steps);
                            if (defeatedPlayers.size()>0) {
                                System.out.println("Defeated players will now be shot");
                                for (Pair pair : shootsMap) {
                                    int dice = new Random().nextInt(12) + 1;
                                    for(Player p : defeatedPlayers){
                                        p.getMyBoard().shoot(pair, dice, controller);
                                    }
                                }
                            }
                            controller.startNextAdventureCard();
                            return;
                        } else if (firePowerResult < firePower) {
                            System.out.println("Player " + player.getNickname() + " has been defeated by the pirates!");
                            controller.update(new GenericConfirmationMessage(player.getNickname(), true,"You have been defeated by the pirates!"));
                            defeatedPlayers.add(player);
                        }
                        processRocketFirepower(rockets, index + 1, gameBoard, controller);
                    });
        }
    }

    /**
     * Visitor pattern method to allow external logic to process this card.
     *
     * @param visitor    the visitor object
     * @param gameboard  the current gameboard
     * @param controller the controller handling the game state
     */
    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard,  Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}