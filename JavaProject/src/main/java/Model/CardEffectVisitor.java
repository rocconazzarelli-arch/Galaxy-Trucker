package Model;

import Controller.Controller;
import Message.*;

/**
 * A visitor that triggers the right behavior when a specific card is played
 * during the flight phase of Galaxy Trucker.
 * <p>
 * For each card type, it calls that card’s {@code playCard()} method to apply its effect
 * to the current gameboard and update the game state accordingly.
 * </p>
 */
public class CardEffectVisitor implements CardVisitor {

    /**
     * Handles the {@link AbandonedShip} card by triggering its effect.
     *
     * @param abandonedShip the card being played
     * @param gameboard     the current game state
     * @param controller    the game controller managing logic and flow
     */
    @Override
    public void visit(AbandonedShip abandonedShip, Gameboard gameboard, Controller controller) {
        System.out.println("Applying AbandonedShip effect...");
        abandonedShip.playCard(gameboard, controller);
    }

    /**
     * Handles the {@link Pirates} card by triggering its effect.
     *
     * @param pirates    the card being played
     * @param gameboard  the current game state
     * @param controller the game controller
     */
    @Override
    public void visit(Pirates pirates, Gameboard gameboard, Controller controller) {
        System.out.println("Applying Pirates effect...");
        pirates.playCard(gameboard, controller);
    }

    /**
     * Handles the {@link Planets} card by triggering its effect.
     *
     * @param planets    the card being played
     * @param gameboard  the current game state
     * @param controller the game controller
     */
    @Override
    public void visit(Planets planets, Gameboard gameboard, Controller controller) {
        System.out.println("Applying Planets effect...");
        planets.playCard(gameboard, controller);
    }

    /**
     * Triggers the effect of the {@link AbandonedStation} card.
     *
     * @param abandonedStation the card being played
     * @param gameboard        the current game state
     * @param controller       the game controller
     */
    @Override
    public void visit(AbandonedStation abandonedStation, Gameboard gameboard, Controller controller) {
        System.out.println("Applying AbandonedStation effect...");
        abandonedStation.playCard(gameboard, controller);
    }

    /**
     * Triggers the effect of the {@link CombatZone} card.
     *
     * @param combatZone the card being played
     * @param gameboard  the current game state
     * @param controller the game controller
     */
    @Override
    public void visit(CombatZone combatZone, Gameboard gameboard, Controller controller) {
        System.out.println("Applying CombatZone effect...");
        combatZone.playCard(gameboard, controller);
    }

    /**
     * Triggers the effect of the {@link Epidemic} card.
     *
     * @param epidemic   the card being played
     * @param gameboard  the current game state
     * @param controller the game controller
     */
    @Override
    public void visit(Epidemic epidemic, Gameboard gameboard, Controller controller) {
        System.out.println("Applying Epidemic effect...");
        epidemic.playCard(gameboard, controller);
    }

    /**
     * Triggers the effect of the {@link MeteorSwarm} card.
     *
     * @param meteorSwarm the card being played
     * @param gameboard   the current game state
     * @param controller  the game controller
     */
    @Override
    public void visit(MeteorSwarm meteorSwarm, Gameboard gameboard, Controller controller) {
        System.out.println("Applying MeteorSwarm effect...");
        meteorSwarm.playCard(gameboard, controller);
    }

    /**
     * Triggers the effect of the {@link OpenSpace} card.
     *
     * @param openSpace  the card being played
     * @param gameboard  the current game state
     * @param controller the game controller
     */
    @Override
    public void visit(OpenSpace openSpace, Gameboard gameboard, Controller controller) {
        System.out.println("Applying OpenSpace effect...");
        openSpace.playCard(gameboard, controller);
    }

    /**
     * Triggers the effect of the {@link Slavers} card.
     *
     * @param slavers    the card being played
     * @param gameboard  the current game state
     * @param controller the game controller
     */
    @Override
    public void visit(Slavers slavers, Gameboard gameboard, Controller controller) {
        System.out.println("Applying Slavers effect...");
        slavers.playCard(gameboard, controller);
    }

    /**
     * Triggers the effect of the {@link Smugglers} card.
     *
     * @param smugglers  the card being played
     * @param gameboard  the current game state
     * @param controller the game controller
     */
    @Override
    public void visit(Smugglers smugglers, Gameboard gameboard, Controller controller) {
        System.out.println("Applying Smugglers effect...");
        smugglers.playCard(gameboard, controller);
    }

    /**
     * Triggers the effect of the {@link Stardust} card.
     *
     * @param stardust   the card being played
     * @param gameboard  the current game state
     * @param controller the game controller
     */
    @Override
    public void visit(Stardust stardust, Gameboard gameboard, Controller controller) {
        System.out.println("Applying Stardust effect...");
        stardust.playCard(gameboard, controller);
    }
}

