package Model;

import Controller.Controller;

import java.io.Serializable;

/**
 * A Visitor implementation that executes the effect of each event card
 * by calling its {@code playCard()} method.
 * <p>
 * This visitor is used to apply the specific behavior of each card type
 * during the Flight Phase by invoking the appropriate method on the game logic.
 */
public class PlayCardVisitor implements CardVisitor, Serializable{
    @Override

    /**
     * Visits the AbandonedShip card and executes its effect.
     */
    public void visit(AbandonedShip card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, controller);
    }

    /**
     * Visits the AbandonedStation card and executes its effect.
     */
    public void visit(AbandonedStation card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, controller);
    }

    /**
     * Visits the CombatZone card and executes its effect.
     */
    public void visit(CombatZone card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, controller);
    }

    /**
     * Visits the Epidemic card and executes its effect.
     */
    public void visit(Epidemic card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, controller);
    }

    /**
     * Visits the MeteorSwarm card and executes its effect.
     */
    public void visit(MeteorSwarm card,  Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, controller);
    }

    /**
     * Visits the OpenSpace card and executes its effect.
     */
    public void visit(OpenSpace card,  Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, controller);
    }

    /**
     * Visits the Pirates card and executes its effect.
     */
    public void visit(Pirates card,  Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, controller);
    }

    /**
     * Visits the Planets card and executes its effect.
     */
    public void visit(Planets card,  Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, controller);
    }

    /**
     * Visits the Slavers card and executes its effect.
     */
    public void visit(Slavers card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, controller);
    }

    /**
     * Visits the Smugglers card and executes its effect.
     */
    public void visit(Smugglers card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, controller);
    }

    /**
     * Visits the Stardust card and executes its effect.
     */
    public void visit(Stardust card, Gameboard gameboard, Controller controller) {
        card.playCard(gameboard, controller);
    }
}
