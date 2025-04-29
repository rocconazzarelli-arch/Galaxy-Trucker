package RMI;

import Controller.Controller;
import Model.Deck;
import Model.Game;
import Model.Gameboard;
import RMI.GameServerImpl;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;

public class ServerMain {
    public static void main(String[] args) {
        try {
            //i client cercano li i server registrati
            LocateRegistry.createRegistry(1099); // crea registry sulla porta 1099

            Deck deck = new Deck();
            Gameboard board = new Gameboard(new ArrayList<>(), deck);
            Game game = new Game(4, deck, board);
           //classe che contiene i metodi che il client puo chiamare da remoto
            Controller controller = new Controller(game);
            GameServerImpl server = new GameServerImpl(game, controller);


            Registry registry = LocateRegistry.getRegistry();
            //registra il server nella registry con quel nome
            registry.rebind("GameServer", server);
            //debug
            System.out.println("[SERVER] RMI server ready.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
