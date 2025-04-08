package Model;

import Controller.Controller;

public class PlayCardVisitor implements CardVisitor {
    @Override

    public void visit(AbandonedShip card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }

    public void visit(AbandonedStation card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
    public void visit(CombatZone card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
    public void visit(Epidemic card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
    public void visit(MeteorSwarm card,  Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
    public void visit(OpenSpace card,  Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
    public void visit(Pirates card,  Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
    public void visit(Planets card,  Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
    public void visit(Sabotage card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
    public void visit(Slavers card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
    public void visit(Smugglers card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
    public void visit(Stardust card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
}
