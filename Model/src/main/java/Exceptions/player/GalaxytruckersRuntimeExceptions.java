package Exceptions.player;

/**
 * Abstract class representing custom exceptions of the game.
 */
public abstract class GalaxytruckersRuntimeExceptions extends RuntimeException{
  public GalaxytruckersRuntimeExceptions(String exceptionMessage){
    super(exceptionMessage);
  }
}