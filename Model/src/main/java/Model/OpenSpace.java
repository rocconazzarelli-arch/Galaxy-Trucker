package Model;

public class OpenSpace extends Card {
    // Costruttore che chiama il costruttore di Card
    public OpenSpace(Deck deck, int credit, int steps, int cardLevel) {
        super(deck, credit, steps, cardLevel); // Chiamata esplicita al costruttore di Card
    }

    public void playCard(Gameboard gameBoard) {
        Rocket[] rocketsArray =gameBoard.getRocketArray();
        for (Rocket rocket : rocketsArray) {
            int steps = rocket.getRocketPlayer().getMyBoard().checkHeaterPower(); // Calcola gli step da fare
            gameBoard.movePlayer(rocket, steps); //controllare che il metodo richieda questo
        }
    }

    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard) {
        visitor.visit(this, gameboard);
    }
}
