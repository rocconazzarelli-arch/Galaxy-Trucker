package Exceptions.Game;

import Exceptions.player.GalaxytruckersRuntimeExceptions;

public class TooManyPlayersException extends GalaxytruckersRuntimeExceptions {
    public TooManyPlayersException() {
        super("Too many players for this game!");
    }
}
