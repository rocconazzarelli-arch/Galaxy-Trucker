package Model;

public interface CardVisitor {
    void visit(AbandonedShip abandonedShip, Gameboard gameboard);
    void visit(AbandonedStation abandonedStation, Gameboard gameboard);
    void visit(CombatZone combatZone, Gameboard gameboard);
    void visit(Epidemic epidemic, Gameboard gameboard);
    void visit(MeteorSwarm meteorSwarm, Gameboard gameboard);
    void visit(OpenSpace openSpace, Gameboard gameboard);
    void visit(Pirates pirates, Gameboard gameboard);
    void visit(Planets planets, Gameboard gameboard);
    void visit(Slavers slavers, Gameboard gameboard);
    void visit(Smugglers smugglers, Gameboard gameboard);
    void visit(Sabotage sabotage, Gameboard gameboard);
    void visit(Stardust stardust, Gameboard gameboard);
}