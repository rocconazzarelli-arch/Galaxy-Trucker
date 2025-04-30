package Model;

import Controller.Controller;
import Message.*;

public class CardEffectVisitor implements CardVisitor,  Serializable {

    @Override
    public void visit(AbandonedShip abandonedShip, Gameboard gameboard, Controller controller) {
        System.out.println("Applying AbandonedShip effect...");
        abandonedShip.playCard(gameboard, controller);
    }

    @Override
    public void visit(Pirates pirates, Gameboard gameboard, Controller controller) {
        System.out.println("Applying Pirates effect...");
        pirates.playCard(gameboard, controller);
    }

    @Override
    public void visit(Planets planets, Gameboard gameboard, Controller controller) {
        System.out.println("Applying Planets effect...");
        planets.playCard(gameboard, controller);
    }

    // Repeat for other card types with appropriate logic
    @Override
    public void visit(AbandonedStation abandonedStation, Gameboard gameboard, Controller controller) {
        System.out.println("Applying AbandonedStation effect...");
        abandonedStation.playCard(gameboard, controller);
    }

    @Override
    public void visit(CombatZone combatZone, Gameboard gameboard, Controller controller) {
        System.out.println("Applying CombatZone effect...");
        combatZone.playCard(gameboard, controller);
    }

    @Override
    public void visit(Epidemic epidemic, Gameboard gameboard, Controller controller) {
        System.out.println("Applying Epidemic effect...");
        epidemic.playCard(gameboard, controller);
    }

    @Override
    public void visit(MeteorSwarm meteorSwarm, Gameboard gameboard, Controller controller) {
        System.out.println("Applying MeteorSwarm effect...");
        meteorSwarm.playCard(gameboard, controller);
    }

    @Override
    public void visit(OpenSpace openSpace, Gameboard gameboard, Controller controller) {
        System.out.println("Applying OpenSpace effect...");
        openSpace.playCard(gameboard, controller);
    }

    @Override
    public void visit(Slavers slavers, Gameboard gameboard, Controller controller) {
        System.out.println("Applying Slavers effect...");
        slavers.playCard(gameboard, controller);
    }

    @Override
    public void visit(Smugglers smugglers, Gameboard gameboard, Controller controller) {
        System.out.println("Applying Smugglers effect...");
        smugglers.playCard(gameboard, controller);
    }

    @Override
    public void visit(Sabotage sabotage, Gameboard gameboard, Controller controller) {
        System.out.println("Applying Sabotage effect...");
        sabotage.playCard(gameboard, controller);
    }

    @Override
    public void visit(Stardust stardust, Gameboard gameboard, Controller controller) {
        System.out.println("Applying Stardust effect...");
        stardust.playCard(gameboard, controller);
    }
}

