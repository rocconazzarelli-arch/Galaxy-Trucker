package Model;

/**
 * Enum representing the various states the game can be in during its lifecycle.
 * <p>
 * These states help control the flow of execution from player login, to ship building,
 * flight phase, and eventual game completion.
 */
public enum GameState {
    LOGIN,
    BUILDING,
    FLIGHT,
    STARTING,
    PRE_GAME,
    END
}