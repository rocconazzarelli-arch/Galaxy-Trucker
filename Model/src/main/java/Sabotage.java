public class Sabotage extends Card{
    // Constructor
    public Sabotage(Deck deck, int credit, int steps, int cardLevel) {
        super(deck, credit, steps); // Chiamata esplicita al costruttore di Card
    }
    public void playCard(Gameboard gameBoard) {
        Rocket rocketsArray[] = gameBoard.getRocketArray();
        int min = 0;
        Rocket loser=null;
        for (Rocket rocket : rocketsArray) {
            int current= rocket.getRocketPlayer().getMyBoard().checkPassengersPower();
            if (current<min) {
                min=current;
                loser= rocket;
            }
        } //in loser ho salvato il rocket del giocatore con minor equipaggio
        //tiro dei dadi e distruzione nave ecc
    }

    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard) {
        visitor.visit(this, gameboard);
    }
}