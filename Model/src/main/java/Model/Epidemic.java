package Model;

import java.util.List;

public class Epidemic extends Card {
    // Costruttore che chiama il costruttore di Card
    public Epidemic(Deck deck, int credit, int steps, int cardLevel) {
        super(deck, credit, steps, cardLevel); // Chiamata esplicita al costruttore di Card
    }

    public void playCard(Gameboard gameBoard) {
        Rocket[] rocketsArray =gameBoard.getRocketArray();
        for (Rocket rocket : rocketsArray) {
            List<Tile> connectedCabins = rocket.getRocketPlayer().getMyBoard().checkCabinConnection();
            for (int i = 0; i < 10; i++) {
                for (int j = 0; j < 10; j++) {
                    Tile[][] matrixBoard = rocket.getRocketPlayer().getMyBoard().getMatrixBoard();
                    for (Tile cabin : connectedCabins) {
                        if (matrixBoard[i][j].equals(cabin)){
                            if(cabin instanceof HousingUnit) {
                                ((HousingUnit)matrixBoard[i][j]).epidemicAstronauts();
                            }
                            else if (cabin instanceof CentralHousingUnit) {
                                ((CentralHousingUnit)matrixBoard[i][j]).epidemicAstronauts();
                            }
                        }
                    }
                }
            }
            rocket.getRocketPlayer().getMyBoard().setPassengerPower(); // resets the attribute in PlayerBoard
        }
    }

    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard) {
        visitor.visit(this, gameboard);
    }
}
