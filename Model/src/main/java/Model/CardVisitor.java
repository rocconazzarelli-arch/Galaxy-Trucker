package Model;
import Controller.*;

import java.io.Serializable;

// Interfaccia del pattern Visitor per le carte evento.
// Ogni metodo visit() definisce il comportamento da applicare quando una determinata carta viene "visitata".
// Questo permette di separare la logica di gioco dal contenuto delle carte.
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
    void visit(Sabotage sabotage, Gameboard gameboard,  Controller controller);
    void visit(Stardust stardust, Gameboard gameboard,  Controller controller);
}