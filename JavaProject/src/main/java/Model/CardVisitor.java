package Model;
import Controller.*;

import java.io.Serializable;

// Interface of the Visitor pattern for the event cards.
// Each visit() method defines what happens when a given card is "visited".
// This keeps the game logic separate from the content of the cards.
public interface CardVisitor {
    void visit(AbandonedShip abandonedShip, Gameboard gameboard, Controller controller);
    void visit(AbandonedStation abandonedStation, Gameboard gameboard, Controller controller);
    void visit(CombatZone combatZone, Gameboard gameboard, Controller controller);
    void visit(Epidemic epidemic, Gameboard gameboard, Controller controller);
    void visit(MeteorSwarm meteorSwarm, Gameboard gameboard, Controller controller);
    void visit(OpenSpace openSpace, Gameboard gameboard,  Controller controller);
    void visit(Pirates pirates, Gameboard gameboard,  Controller controller);
    void visit(Planets planets, Gameboard gameboard,   Controller controller);
    void visit(Slavers slavers, Gameboard gameboard,  Controller controller);
    void visit(Smugglers smugglers, Gameboard gameboard,  Controller controller);
    void visit(Stardust stardust, Gameboard gameboard,  Controller controller);
}