package Model;

public class PlayCardVisitor implements CardVisitor {
    @Override
    public void visit(AbandonedShip card, Gameboard gameboard) {
        card.playCard(gameboard);
    }
    public void visit(AbandonedStation card, Gameboard gameboard) {
        card.playCard(gameboard);
    }
    public void visit(CombatZone card, Gameboard gameboard) {
        card.playCard(gameboard);
    }
    public void visit(Epidemic card, Gameboard gameboard) {
        card.playCard(gameboard);
    }
    public void visit(MeteorSwarm card,  Gameboard gameboard) {
        card.playCard(gameboard);
    }
    public void visit(OpenSpace card,  Gameboard gameboard) {
        card.playCard(gameboard);
    }
    public void visit(Pirates card,  Gameboard gameboard) {
        card.playCard(gameboard);
    }
    public void visit(Planets card,  Gameboard gameboard) {
        card.playCard(gameboard);
    }
    public void visit(Sabotage card, Gameboard gameboard) {
        card.playCard(gameboard);
    }
    public void visit(Slavers card, Gameboard gameboard) {
        card.playCard(gameboard);
    }
    public void visit(Smugglers card, Gameboard gameboard) {
        card.playCard(gameboard);
    }
    public void visit(Stardust card, Gameboard gameboard) {
        card.playCard(gameboard);
    }
}
