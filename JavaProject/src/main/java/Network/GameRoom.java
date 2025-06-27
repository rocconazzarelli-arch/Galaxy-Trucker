package Network;


import Controller.*;
import Model.*;

import java.awt.*;
import java.io.Serializable;
import java.util.ArrayList;


public class GameRoom implements Serializable {

        private final String roomName;
        private final Game game;
        private final Controller controller;
        private  ArrayList<String> roomMembers;



        public GameRoom(String roomName, ArrayList<String> roomMembers) {
            this.roomName = roomName;
            this.roomMembers = roomMembers;
            this.game = new Game(0, null, null);
            this.controller = new Controller(game);
            this.game.setController(this.controller);
            this.game.setGameState(GameState.LOGIN);
        }


        public Game getGame() {
            return game;
        }

        public void addMember(String nickname)
        {
          if (!roomMembers.contains(nickname))
          {
            roomMembers.add(nickname);
          }
        }

       public ArrayList<String> getRoomMembers()
       {
        return new ArrayList<>(roomMembers); // restituisce una copia della lista
       }

       public boolean checkMember(String nickname)
       {
          return roomMembers.contains(nickname);
       }

        public Controller getController() {
            return controller;
        }

        public String getRoomName() {
            return roomName;
        }
}