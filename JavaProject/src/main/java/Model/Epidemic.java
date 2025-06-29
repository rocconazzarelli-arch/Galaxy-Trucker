package Model;
import Controller.*;
import Message.*;

import java.io.Serializable;
import java.util.List;

public class Epidemic extends Card implements Serializable {
    // Costruttore che chiama il costruttore di Card
    public Epidemic(Deck deck, int credit, int steps, int cardLevel, int cardId) {
        super(deck, credit, steps, cardLevel, cardId); // Chiamata esplicita al costruttore di Card
    }


    public void playCard(Gameboard gameBoard,  Controller controller) {
        List<Rocket> rocketsArray =gameBoard.getRocketArray();
        for (Rocket rocket : rocketsArray) {
            List<Tile> connectedCabins = rocket.getRocketPlayer().getMyBoard().checkCabinConnection();
            for (int i = 3; i < 10; i++) {
                for (int j = 3; j < 11; j++) {
                    Tile[][] matrixBoard = rocket.getRocketPlayer().getMyBoard().getMatrixBoard();
                    if (matrixBoard[i][j] != null) {
                        for (Tile cabin : connectedCabins) {
                            if (matrixBoard[i][j].equals(cabin)){
                                if(cabin instanceof HousingUnit) {
                                    ((HousingUnit)matrixBoard[i][j]).epidemicAstronauts(controller);
                                }
                                else if (cabin instanceof CentralHousingUnit) {
                                    ((CentralHousingUnit)matrixBoard[i][j]).epidemicAstronauts(controller);
                                }
                            }
                        }
                    }
                }
            }
            rocket.getRocketPlayer().getMyBoard().resetPassengers();// resets the attribute in PlayerBoard
        }
        controller.startNextAdventureCard();
        return;
    }

    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard,  Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}