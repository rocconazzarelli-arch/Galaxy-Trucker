package Network;


import Controller.*;
import Model.*;

import java.awt.*;
import java.io.Serializable;
import java.util.ArrayList;
//
/**
 * Represents a game room on the server that manages a single game session and its participants.
 * Each {@code GameRoom} holds:
 * - A unique room name
 * - A reference to the {@link Game} instance
 * - A {@link Controller} associated with the game logic
 * - A list of nicknames representing the players in the room
 */
//
public class GameRoom implements Serializable {

        private final String roomName;
        private final Game game;
        private final Controller controller;
        private  ArrayList<String> roomMembers;

    /**
     * Constructs a new GameRoom with the given name and initial list of members.
     * Also creates the associated {@link Game} and {@link Controller}, and sets the game state to LOGIN.
     *
     * @param roomName     the name of the room (used as identifier)
     * @param roomMembers  the initial list of player nicknames in the room
     */

    public GameRoom(String roomName, ArrayList<String> roomMembers) {
            this.roomName = roomName;
            this.roomMembers = roomMembers;
            this.game = new Game(0, null, null);
            this.controller = new Controller(game);
            this.game.setController(this.controller);
            this.game.setGameState(GameState.LOGIN);
        }


    /**
     * Returns the {@link Game} instance associated with this room.
     *
     * @return the Game object
     */
        public Game getGame() {
            return game;
        }

    /**
     * Adds a player to the room, if not already present.
     *
     * @param nickname the nickname of the player to add
     */
        public void addMember(String nickname)
        {
          if (!roomMembers.contains(nickname))
          {
            roomMembers.add(nickname);
          }
        }

        /**
     * Returns a copy of the current list of room members.
     *
     * @return a new {@code ArrayList} containing the nicknames of the players
     */
       public ArrayList<String> getRoomMembers()
       {
        return new ArrayList<>(roomMembers);
       }

       public boolean checkMember(String nickname)
       {
          return roomMembers.contains(nickname);
       }

    /**
     * Returns the {@link Controller} managing this room's game logic.
     *
     * @return the Controller instance
     */

        public Controller getController() {
            return controller;
        }
    /**
     * Returns the name of the room.
     *
     * @return the room name
     */

        public String getRoomName() {
            return roomName;
        }
}