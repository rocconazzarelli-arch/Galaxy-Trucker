package Model;

import Controller.Controller;
import Message.GenericConfirmationMessage;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Carta evento "Pirates" che rappresenta un incontro con pirati spaziali.
// I giocatori devono confrontare la loro potenza di fuoco con quella dei pirati:
// se superiore, avanzano e guadagnano crediti; se inferiore, subiscono colpi.
public class Pirates extends Enemies implements Serializable {
    // Lista di colpi che i pirati sparano (dimensione e direzione), usata in caso di potenza inferiore
    private List<Pair> shootsMap; //size(1 small, 2 big), direction (1sx, 2up, 3dx, 4down)

    /**
     * Costruttore della carta Pirates.
     * @param deck Mazzo da cui proviene la carta
     * @param credit Crediti ottenibili vincendo il confronto
     * @param steps Numero di passi da compiere in caso di vittoria
     * @param cardLevel Livello della carta
     * @param firePower Potenza di fuoco dei pirati
     * @param shootsMap Lista dei colpi sparati dai pirati (usata in caso di sconfitta)
     */
    //costruttore
    public Pirates(Deck deck, int credit, int steps, int cardLevel, int cardId, int firePower, List<Pair>  shootsMap){
        super(deck, credit, steps, cardLevel, firePower, cardId);
        this.shootsMap = shootsMap;
    }

    /**
     * Avvia il confronto tra i razzi dei giocatori e i pirati.
     * Ogni giocatore verifica la propria potenza di fuoco:
     * - Se superiore ai pirati: guadagna crediti e avanza.
     * - Se inferiore: subisce i colpi definiti in shootsMap.
     */
    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rockets =gameBoard.getRocketArray();
        processRocketFirepower(rockets, 0, gameBoard, controller);
    }
    /**
     * Elabora ricorsivamente ogni razzo: confronta la potenza di fuoco con quella dei pirati.
     * Se superiore: guadagna e avanza. Se inferiore: subisce danni.
     * Al primo che sconfigge i pirati, o dopo aver colpito tutti i giocatori, passa alla prossima carta evento.
     * @param rockets Lista dei razzi
     * @param index Indice del razzo corrente
     * @param gameBoard La plancia di gioco
     * @param controller Il controller del gioco
     */
    private void processRocketFirepower(List<Rocket> rockets, int index, Gameboard gameBoard, Controller controller) {
        List<Player> defeatedPlayers = new ArrayList<>();
        if (index >= rockets.size()) {
            if (defeatedPlayers.size()>0) { //gestisco defeatedPlayers
                System.out.println("Defeated players will now be shot");
                for (Pair pair : shootsMap) {
                    int dice = new Random().nextInt(12) + 1;
                    for(Player p : defeatedPlayers){
                        p.getMyBoard().shoot(pair, dice, controller);
                    }
                }
            }
            controller.startNextAdventureCard(); // tutti i giocatori processati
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
                if (defeatedPlayers.size()>0) { //gestisco defeatedPlayers
                    System.out.println("Defeated players will now be shot");
                    for (Pair pair : shootsMap) {
                        int dice = new Random().nextInt(12) + 1;
                        for(Player p : defeatedPlayers){
                            p.getMyBoard().shoot(pair, dice, controller);
                        }
                    }
                }
                controller.startNextAdventureCard(); // appena vengono sconfitti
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
                            if (defeatedPlayers.size()>0) { //gestisco defeatedPlayers
                                System.out.println("Defeated players will now be shot");
                                for (Pair pair : shootsMap) {
                                    int dice = new Random().nextInt(12) + 1;
                                    for(Player p : defeatedPlayers){
                                        p.getMyBoard().shoot(pair, dice, controller);
                                    }
                                }
                            }
                            controller.startNextAdventureCard(); // appena vengono sconfitti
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
     * Metodo del pattern Visitor per la carta Pirates.
     * @param visitor Visitor da applicare
     * @param gameboard La plancia di gioco
     * @param controller Il controller del gioco
     */
    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard,  Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}