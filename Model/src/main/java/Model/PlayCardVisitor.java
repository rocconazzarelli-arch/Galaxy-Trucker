package Model;

import Controller.Controller;

import java.io.Serializable;

// Implementazione del pattern Visitor per eseguire il metodo playCard() su ogni tipo di carta evento.
// Ogni metodo visit chiama playCard sulla specifica sottoclasse di Card, permettendo di applicare l'effetto della carta.
public class PlayCardVisitor implements CardVisitor, Serializable{
    @Override

    // Visita la carta AbandonedShip ed esegue il suo effetto chiamando playCard
    public void visit(AbandonedShip card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }

    // Visita la carta AbandonedStation ed esegue il suo effetto chiamando playCard
    public void visit(AbandonedStation card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
    // Visita la carta CombatZone ed esegue il suo effetto chiamando playCard
    public void visit(CombatZone card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
    // Visita la carta Epidemic ed esegue il suo effetto chiamando playCard
    public void visit(Epidemic card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
    // Visita la carta MeteorSwarm ed esegue il suo effetto chiamando playCard
    public void visit(MeteorSwarm card,  Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
    // Visita la carta OpenSpace ed esegue il suo effetto chiamando playCard
    public void visit(OpenSpace card,  Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
    // Visita la carta Pirates ed esegue il suo effetto chiamando playCard
    public void visit(Pirates card,  Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
    // Visita la carta Planets ed esegue il suo effetto chiamando playCard
    public void visit(Planets card,  Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
    // Visita la carta Sabotage ed esegue il suo effetto chiamando playCard
    public void visit(Sabotage card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
    // Visita la carta Slavers ed esegue il suo effetto chiamando playCard
    public void visit(Slavers card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
    // Visita la carta Smugglers ed esegue il suo effetto chiamando playCard
    public void visit(Smugglers card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
    // Visita la carta Stardust ed esegue il suo effetto chiamando playCard
    public void visit(Stardust card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, new Controller());
    }
}
